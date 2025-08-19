package kr.co.yessound.search.index;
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



import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
import org.apache.lucene.document.IntPoint;
import org.apache.lucene.document.LongPoint;
import org.apache.lucene.document.StringField;
import org.apache.lucene.document.TextField;
import org.apache.lucene.index.IndexOptions;
import org.apache.lucene.index.IndexWriter;
import org.apache.lucene.index.IndexWriterConfig;
import org.apache.lucene.index.IndexWriterConfig.OpenMode;
import org.apache.lucene.index.Term;
import org.apache.lucene.search.BooleanClause.Occur;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.BooleanQuery.Builder;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.store.Directory;
import org.apache.lucene.store.FSDirectory;

import kr.co.yessound.search.Contances;
import kr.co.yessound.search.analyzer.CustomKoreanMorphAnalyzer;

/** Index all text files under a directory.
 * <p>
 * This is a command-line application demonstrating simple Lucene indexing.
 * Run it with no command-line arguments for usage information.
 */
public class Indexer {
	boolean debug = false;
//	String SEARCH_INDEX_DIR = "index";
	String SEARCH_INDEX_DIR = null;
	IndexWriter writer = null;

	
	public Indexer(String index_path, boolean debug) {
		SEARCH_INDEX_DIR = index_path; 
		this.debug = debug;
	}
	


	/**
	 * 
	 * @param contents
	 * @return
	 */
	public boolean index(String contents) {
		return index(contents, null);
	}
	

	/**
	 * 
	 * @param contents
	 * @param properties
	 * @return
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
	void addText(IndexWriter writer, int line, String text,  HashMap<String, Object> properties,  String field) throws IOException {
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
	 * Indexes a single document
	 * @param writer
	 * @param path
	 * @param lastModified
	 * @throws IOException
	 */
	static void indexLine(IndexWriter writer, Path path, long lastModified) throws IOException {
		BufferedReader br = null;
		InputStream is = null;
		System.out.println(" > indexing " + path);
		try {
			is = Files.newInputStream(path);
			br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
			int idx = 1;
			while(true) {
				String line = br.readLine();
				if(line == null) break;
				if(line.length() == 0) continue;

				String file_name = new File(path.toString()).getName();
				Document doc = new Document();
				doc.add(new StringField("path", path.toString(), Field.Store.YES));
				doc.add(new LongPoint("modified", lastModified));
				doc.add(new TextField("contents", line, Field.Store.YES));
				doc.add(new IntPoint("line_number", ++idx));
				doc.add(new StringField("file_name", file_name.substring(0, file_name.indexOf(".")), Field.Store.YES));

				if (writer.getConfig().getOpenMode() == OpenMode.CREATE) {
					writer.addDocument(doc);
				} else {
					writer.updateDocument(new Term("path", path.toString()), doc);
				}
			}
		}catch (Exception e) {
			e.printStackTrace();
		}finally {
			try { br.close(); is.close(); }catch (Exception e) {}
		}

	}


	/**
	 * Indexes a single document
	 * @param writer
	 * @param file
	 * @param lastModified
	 * @throws IOException
	 */
	void indexDoc(IndexWriter writer, Path file, long lastModified) throws IOException {
		try (InputStream stream = Files.newInputStream(file)) {
			Document doc = new Document();

			Field pathField = new StringField("path", file.toString(), Field.Store.YES);
			doc.add(pathField);

			doc.add(new LongPoint("modified", lastModified));

			doc.add(new TextField(Contances.SEARCH_CONTENTS_FIELD, new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))));

			if (writer.getConfig().getOpenMode() == OpenMode.CREATE) {
				System.out.println("adding " + file);
				writer.addDocument(doc);
			} else {
				System.out.println("updating " + file);
				writer.updateDocument(new Term("path", file.toString()), doc);
			}
		}
	}

	
	
	
	
	
	
	
	/**
	 * 
	 * @param properties
	 */
	public void remove(HashMap<String, String> properties) {
		try {
			Query query = null;
			if(properties != null) {
				Builder builder = new BooleanQuery.Builder();
				for(Object key : properties.keySet().toArray()) {
					builder.add(new TermQuery(new Term(key.toString(), properties.get(key))), Occur.MUST);
				}

				query = builder.build();
			}
			
			openWriter(OpenMode.CREATE_OR_APPEND);
			
			if(query == null)
				writer.deleteAll();
			else
				writer.deleteDocuments(query);

			writer.commit();
		} catch (Exception e) {
			e.printStackTrace();

		} finally {
			closeWriter();
		}

	}
	
	
	
	


	/**
	 * 
	 * @param mode
	 */
	void openWriter(OpenMode mode) {
		try {
			if(debug) System.out.println("Indexing to directory '" + SEARCH_INDEX_DIR + "'...");

			Directory dir = FSDirectory.open(Paths.get(SEARCH_INDEX_DIR));
			Map<String, Analyzer> analyzerMap = new HashMap<String, Analyzer>();
			analyzerMap.put(Contances.SEARCH_CONTENTS_FIELD, new CustomKoreanMorphAnalyzer());
			analyzerMap.put(Contances.SEARCH_CONTENTS_PLAIN_FIELD, new StandardAnalyzer());
			PerFieldAnalyzerWrapper analyzer = new PerFieldAnalyzerWrapper(new CustomKoreanMorphAnalyzer(), analyzerMap);

			IndexWriterConfig iwc = new IndexWriterConfig(analyzer);

			iwc.setOpenMode(mode);
			writer = new IndexWriter(dir, iwc);
		}catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 
	 */
	void closeWriter() {
		try {
			try {
				if(writer != null) {
					writer.commit();
					writer.close();
				}
			} catch (IOException e) {}
		}catch (Exception e) {
		}
	}
}
