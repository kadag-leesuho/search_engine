package kr.co.yessound.search.index;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.miscellaneous.PerFieldAnalyzerWrapper;
import org.apache.lucene.analysis.standard.StandardAnalyzer;
import org.apache.lucene.document.Document;
import org.apache.lucene.document.Field;
import org.apache.lucene.document.FieldType;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.IndexOptions;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.index.IndexWriterConfig.OpenMode;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import kr.co.yessound.search.Contances;
import kr.co.yessound.search.analyzer.CustomKoreanMorphAnalyzer;
import kr.co.yessound.search.analyzer.CustomKoreanPlainAnalyzer;

import org.apache.lucene.index.Term;

public class EmbedingIndexer extends Indexer {

	public EmbedingIndexer(String index_path, boolean debug) {
		super(index_path, debug);
	}


	/**
	 * 
	 */
	public boolean index(String contents, HashMap<String, Object> properties) {
		Date start = new Date();
		try {

			OpenMode mode = OpenMode.CREATE_OR_APPEND;
//			if (create) 
//				mode = OpenMode.CREATE;
			
			openWriter(mode);
			
			String[] contents_list = contents.split("\n");
			for(int l=0 ; l < contents_list.length ; l++ ) {
				String text = contents_list[l];
				if(text.trim().length() > 0) {
					addText(writer, l+1, text.trim(), properties, Contances.SEARCH_CONTENTS_FIELD);

					String contents_plain = CustomKoreanPlainAnalyzer.getPlainText(text);
					addText(writer, l+1, contents_plain.trim(), properties, Contances.SEARCH_CONTENTS_EMBED_DOCUMENT_FIELD);
				}
			}
			Date end = new Date();
			if(debug) System.out.println(end.getTime() - start.getTime() + " total milliseconds");

		} catch (IOException e) {
			System.out.println(" caught a " + e.getClass() +
					"\n with message: " + e.getMessage());
		}finally {
			closeWriter();
		}
		return true;
	}

	
	/**
	 * 
	 * @param writer
	 * @param line
	 * @param text
	 * @param properties
	 * @param field
	 * @throws IOException
	 */
	void addEmbedText(IndexWriter writer, int line, String text,  HashMap<String, Object> properties,  String field) throws IOException {
		Document doc = null;
		try {

			doc = new Document();
			if(properties != null)
				for(Object key : properties.keySet().toArray()) {
					try {
						doc.add(new StringField(key.toString(), properties.get(key)+"", Field.Store.YES));
					}catch (Exception e) {
						System.err.println(">>>> error:"+key+">"+properties);
					}
				}
			doc.add(new StringField("line", line+"", Field.Store.YES));
			//			doc.add(new IntPoint("line", line));

			FieldType myFieldType = new FieldType(TextField.TYPE_STORED);
			myFieldType.setOmitNorms(true);
			myFieldType.setIndexOptions(IndexOptions.DOCS_AND_FREQS);
			myFieldType.setStored(true);
			myFieldType.setTokenized(true);
			myFieldType.setStoreTermVectors(true);  
			myFieldType.setStoreTermVectorPositions(true);
			myFieldType.freeze();
			Field myField = new Field(field, text, myFieldType);
			doc.add(myField); 


			if (writer.getConfig().getOpenMode() == OpenMode.CREATE) {
				writer.addDocument(doc);
			} else {
				writer.updateDocument(new Term("id", text.trim().split(" ")[0]), doc);
			}
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
		}
	}
	

	/**
	 * 
	 */
	void openWriter(OpenMode mode) {
		try {
			if(debug) System.out.println("Indexing to directory '" + SEARCH_INDEX_DIR + "'...");

			Directory dir = FSDirectory.open(Paths.get(SEARCH_INDEX_DIR));
			Map<String, Analyzer> analyzerMap = new HashMap<String, Analyzer>();
			analyzerMap.put(Contances.SEARCH_CONTENTS_FIELD, new CustomKoreanMorphAnalyzer());
			analyzerMap.put(Contances.SEARCH_CONTENTS_PLAIN_FIELD, new StandardAnalyzer());
			analyzerMap.put(Contances.SEARCH_CONTENTS_EMBED_DOCUMENT_FIELD, new StandardAnalyzer());
			PerFieldAnalyzerWrapper analyzer = new PerFieldAnalyzerWrapper(new CustomKoreanMorphAnalyzer(), analyzerMap);

			IndexWriterConfig iwc = new IndexWriterConfig(analyzer);

			iwc.setOpenMode(mode);
			writer = new IndexWriter(dir, iwc);
		}catch (Exception e) {
			e.printStackTrace();
		}
	}
	

}
