package kr.co.yessound.search.retrieve;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.similarities.BooleanSimilarity;
import org.apache.lucene.search.similarities.Similarity;
import org.apache.lucene.store.FSDirectory;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import kr.co.yessound.search.Contances;
import kr.co.yessound.search.SearchFilter;
import kr.co.yessound.search.score.CustomQuery;

public class EmbedingSearcher extends Searcher{

	public EmbedingSearcher(boolean debug) {
		super(debug);
		// TODO Auto-generated constructor stub
	}

	public String searchSimularDocuments(String keyword) {
		return searchEmbedDocuments(keyword, null, null);
	}
	public String searchEmbedDocuments(String keyword, HashMap<String, Object> filters, HashMap<String, Object> options) {
		ArrayList<HashMap<String, String>> result_map =  searchDocuments(new BooleanSimilarity(), keyword, filters, options);
		 // Map -> JSON        
		
//		System.out.println(" > map size:: "+result_map.size());
		JSONArray result_list = new JSONArray();
		for(HashMap<String, String> map : result_map) {
			JSONObject json = new JSONObject(map);
			result_list.add(json);
		}
//		System.out.println(" > result_list size:: "+result_list.size());
		return result_list.toString();
	}
	
	

	ArrayList<HashMap<String, String>> searchDocuments(Similarity sim, String p_search_text, HashMap<String, Object> p_filters, HashMap<String, Object> p_options) {
		IndexReader reader = null;
		SearchFilter filter = new SearchFilter();
		try {

			reader = DirectoryReader.open(FSDirectory.open(Paths.get(SEARCH_INDEX_DIR)));
			IndexSearcher searcher = new IndexSearcher(reader);

			searcher.setSimilarity(sim);


			BooleanQuery.Builder search_builder = new BooleanQuery.Builder();
			
			Analyzer analyzer_plain = new StandardAnalyzer();
			QueryParser query_parser = new QueryParser(Contances.SEARCH_CONTENTS_EMBED_DOCUMENT_FIELD, analyzer_plain);
			query_parser.setAllowLeadingWildcard(true);
			
	        Query originalQuery = query_parser.parse(p_search_text);
			Query query_custom = new CustomQuery(originalQuery, analyzer_plain, analyzer_plain, Contances.SEARCH_CONTENTS_FIELD, Contances.SEARCH_CONTENTS_EMBED_DOCUMENT_FIELD, p_search_text, p_options, debug);
			search_builder.add(query_custom, BooleanClause.Occur.MUST);
			
			if(p_filters != null && p_filters.size() > 0) {
				BooleanQuery.Builder filters_map = filter.setFilter(p_filters);
				search_builder.add(filters_map.build() , BooleanClause.Occur.MUST);
			}
			
			return doPagingSearch(searcher, search_builder.build(), p_options);

			//	      }
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
			try{if(reader != null)reader.close();}catch (Exception e) {}
		}
		return null;
		
	}
	
}
