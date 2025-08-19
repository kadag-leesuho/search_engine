package kr.co.yessound.search.retrieve;
/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */



import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.DirectoryReader;
import org.apache.lucene.index.FieldInvertState;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.IndexableField;
import org.apache.lucene.queryparser.classic.QueryParser;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.CollectionStatistics;
import org.apache.lucene.search.Explanation;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreDoc;
import org.apache.lucene.search.TermStatistics;
import org.apache.lucene.search.TopDocs;
import org.apache.lucene.search.similarities.Axiomatic;
import org.apache.lucene.search.similarities.BM25Similarity;
import org.apache.lucene.search.similarities.BasicStats;
import org.apache.lucene.search.similarities.BooleanSimilarity;
import org.apache.lucene.search.similarities.MultiSimilarity;
import org.apache.lucene.search.similarities.Similarity;
import org.apache.lucene.search.similarities.Similarity.SimScorer;
import org.apache.lucene.search.similarities.SimilarityBase;
import org.apache.lucene.search.similarities.TFIDFSimilarity;
import org.apache.lucene.store.FSDirectory;

import kr.co.yessound.search.Contances;
import kr.co.yessound.search.SearchFilter;
import kr.co.yessound.search.analyzer.CustomKoreanMorphAnalyzer;
import kr.co.yessound.search.score.CustomQuery;
import kr.co.yessound.utils.StringUtils;

public class Searcher {
	String SEARCH_INDEX_DIR = "D:\\resources\\data\\index";
	boolean debug = false;

	public Searcher(boolean debug) {
		this.debug = debug;
	}

	public Searcher(String index_path, boolean debug) {
		this.SEARCH_INDEX_DIR = index_path; 
		this.debug = debug;
	}


	public ArrayList<HashMap<String, String>> search(String keyword) {
		return search(keyword, null, null);
	}
	
	public ArrayList<HashMap<String, String>> search(String keyword, HashMap<String, Object> filters, HashMap<String, Object> options) {
		try {

			ArrayList<HashMap<String, String>> result_list = search(new BooleanSimilarity(), keyword, filters, options);

			return result_list;
		}catch (Exception e) {
			e.printStackTrace();
		}
		return null;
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
			QueryParser query_parser = new QueryParser(Contances.SEARCH_CONTENTS_FIELD, analyzer_plain);
			query_parser.setAllowLeadingWildcard(true);
			
	        Query originalQuery = query_parser.parse(p_search_text);
			Query query_custom = new CustomQuery(originalQuery, analyzer_plain, analyzer_plain, Contances.SEARCH_CONTENTS_FIELD, Contances.SEARCH_CONTENTS_PLAIN_FIELD, p_search_text, p_options, debug);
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
	
	
	ArrayList<HashMap<String, String>> search(Similarity sim, String p_search_text, HashMap<String, Object> p_filters, HashMap<String, Object> p_options) {
		IndexReader reader = null;
		SearchFilter filter = new SearchFilter();
		try {

			reader = DirectoryReader.open(FSDirectory.open(Paths.get(SEARCH_INDEX_DIR)));
			IndexSearcher searcher = new IndexSearcher(reader);

			searcher.setSimilarity(sim);


			BooleanQuery.Builder search_builder = new BooleanQuery.Builder();
			
			Analyzer analyzer = new CustomKoreanMorphAnalyzer();
			Analyzer analyzer_plain = new StandardAnalyzer();
			QueryParser query_parser = new QueryParser(Contances.SEARCH_CONTENTS_FIELD, analyzer);
			query_parser.setAllowLeadingWildcard(true);
			
	        Query originalQuery = query_parser.parse(p_search_text);
			Query query_custom = new CustomQuery(originalQuery, analyzer, analyzer_plain, Contances.SEARCH_CONTENTS_FIELD, Contances.SEARCH_CONTENTS_PLAIN_FIELD, p_search_text, p_options, debug);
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

	
	

	static String removeEnds(String in_str, List<String> sp_list) {
		for(String sp: sp_list) {
			if(in_str.endsWith(sp))
				return in_str.substring(0, in_str.indexOf(sp));
		}
		return in_str;
	}
	static boolean endsWidth(String in_str, List<String> sp_list) {
		for(String sp: sp_list) {
			if(in_str.endsWith(sp))
				return true;
		}
		return false;
	}
	/**
	 * This demonstrates a typical paging search scenario, where the search engine presents 
	 * pages of size n to the user. The user can then go to the next page if interested in
	 * the next hits.
	 * 
	 * When the query is executed for the first time, then only enough results are collected
	 * to fill 5 result pages. If the user wants to page beyond this limit, then the query
	 * is executed another time and all hits are collected.
	 * 
	 */
	ArrayList<HashMap<String, String>> doPagingSearch( IndexSearcher searcher, Query query, HashMap<String, Object> p_options) throws IOException {

//		System.out.println(query);
		// Collect enough docs to show 5 pages
		TopDocs results = searcher.search(query, 5 * 100);
		ScoreDoc[] hits = results.scoreDocs;

		int numTotalHits = Math.toIntExact(results.totalHits.value);
		if(debug) System.out.println(" "+numTotalHits + "/ "+results.totalHits.value+"/"+hits.length+" total matching documents");
		
		int start = 0;
		ArrayList<HashMap<String, String>> result_list = new ArrayList<>();
		
		
//		options.put("similarity", "60");
		
		for (int i = start; i < hits.length; i++) {
			HashMap<String, String> result_obj = new HashMap<String, String>();
			Document doc = searcher.doc(hits[i].doc);
			if(p_options != null && p_options.containsKey("similarity") ) {

				if(debug) System.out.println(" > similarity: "+hits[i].score + "(hits) / "+p_options.get("similarity")+"(request)");
				String similarity = p_options.get("similarity").toString();
				
				if(StringUtils.isDigitPoint(similarity)
						&& StringUtils.parseInt(similarity) > hits[i].score)
				continue;
			}
			
			float score = hits[i].score;
			if(score > 100) score = 100;
			
			result_obj.put("similarity", score + "");
//			result_obj.put(Contances.SEARCH_CONTENTS_FIELD, doc.get(Contances.SEARCH_CONTENTS_FIELD) + "");
			for(IndexableField field: doc.getFields()) {
				result_obj.put(field.name(), doc.get(field.name()));
			}
			result_list.add(result_obj);

		}
//		System.out.println(">>> result: "+result_list.size());
		
		return result_list;

	}





















	public static class AxiomaticSimilarity extends Axiomatic {

		@Override
		public String toString() {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		protected double tf(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return 0;
		}

		@Override
		protected double ln(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return 0;
		}

		@Override
		protected double tfln(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return 0;
		}

		@Override
		protected double idf(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return 0;
		}

		@Override
		protected double gamma(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return 0;
		}

		@Override
		protected Explanation tfExplain(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		protected Explanation lnExplain(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		protected Explanation tflnExplain(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return null;
		}

		@Override
		protected Explanation idfExplain(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return null;
		}
	}

	public static class TFIDFSampleSimilarity extends TFIDFSimilarity {
		@Override public float lengthNorm(int length) { return 1; }
		@Override public float tf(float freq) { return freq; }
		@Override public float idf(long docFreq, long docCount) { return 1.0f; }
		@Override public Explanation idfExplain(CollectionStatistics collectionStats, TermStatistics[] termStats) {
			return Explanation.match(1.0f, "Inexplicable");
		}
	}


	public static class BM25SampleSimilarity extends BM25Similarity {
	}
	public static class SimilaritySampleBase extends SimilarityBase {

		@Override
		protected double score(BasicStats stats, double freq, double docLen) {
			// TODO Auto-generated method stub
			return 0;
		}

		@Override
		public String toString() {
			// TODO Auto-generated method stub
			return null;
		}
	}


	public static class MultiSampleSimilarity extends MultiSimilarity {

		public MultiSampleSimilarity(Similarity[] sims) {
			super(sims);
			// TODO Auto-generated constructor stub
		}

	}

	public static class MySimilarity extends SimilarityBase {

		@Override
		protected double score(BasicStats stats, double freq, double docLen) {
			double tf = 1 + (Math.log(freq) / Math.log(2));
			double idf = Math.log((stats.getNumberOfDocuments() + 1) / stats.getDocFreq()) / Math.log(2);
			float dotProduct = (float) (tf * idf);
			return dotProduct;
		}

		@Override
		public String toString() {
			// TODO Auto-generated method stub
			return null;
		}

	}


	public static class BooleanCustomSimilarity extends Similarity {

		private Similarity BM25_SIM = new BM25Similarity();

		/** Sole constructor */
		public BooleanCustomSimilarity() {}

		@Override
		public long computeNorm(FieldInvertState state) {
			return BM25_SIM.computeNorm(state);
		}

		@Override
		public SimScorer scorer(float boost, CollectionStatistics collectionStats, TermStatistics... termStats) {
			return new BooleanWeight(boost);
		}

	}

	private static class BooleanWeight extends SimScorer {
		final float boost;

		BooleanWeight(float boost) {
			this.boost = boost;
		}

		@Override
		public float score(float freq, long norm) {
			return boost;
		}

		@Override
		public Explanation explain(Explanation freq, long norm) {
			Explanation queryBoostExpl = Explanation.match(boost, "boost, query boost");
			return Explanation.match(
					queryBoostExpl.getValue(),
					"score(" + getClass().getSimpleName() + "), computed from:",
					queryBoostExpl);
		}
	}

}
