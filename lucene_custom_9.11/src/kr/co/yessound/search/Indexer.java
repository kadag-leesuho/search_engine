package kr.co.yessound.search;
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
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.core.WhitespaceAnalyzer;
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
import org.apache. lucene.store.FSDirectory;

import kr.co.yessound.search.analyzer.CustomKoreanMorphAnalyzer;
import kr.co.yessound.search.analyzer.CustomKoreanPlainAnalyzer;

/** Index all text files under a directory.
 * <p>
 * This is a command-line application demonstrating simple Lucene indexing.
 * Run it with no command-line arguments for usage information.
 */
public class Indexer {
	boolean debug = false;
//	String SEARCH_INDEX_DIR = "index";
	String SEARCH_INDEX_DIR = "D:\\resources\\data\\index";
	IndexWriter writer = null;
	
	public Indexer() {

	}

	public Indexer(String index_path) {
		SEARCH_INDEX_DIR = index_path; 
	}
	


	public static void main(String[] args) {
		String contents = ".bda73095dbf14b7ebd89f265ff92726d_3, 228c6e43cd5f456d942f5c9b90e73adf_3, 1e95fe0ddbb547229de1992306116745_3, 8ff65a420445430eb43b995f71489e27_3, - .75, 70, 58, 59,(X).b5b33727961143e093f8c9dd6a14bda1_0, 4a1a7ccd59554198a2a99694d948d833_0, 48167d69d52c4512bcb144a862e5f2e7_0, 7e1ba3cc5b6940d297976e416ac21dbb_0, c462f158e54e41f9a51c5ba80076c76c_0, 923d241e054643339dbb05534217cc17_0, 20cd2e28458349418e4fc39b6eca3625_1, 08465e1576ab4489bfe72b2528d95c98_1, ed7500c0735940918385bc82901c0b7a_1, 1bb0a396a8014b5fa7252de34d9aa2e3_1, d94734834f7645f3838c5438aaa0acf7_1, 95f4715424e34c98822d3344bc83c3dd_1, 001104d3c6dc4ee6b930c4143863b89e_1, 08465e1576ab4489bfe72b2528d95c98_1, 5a400963d88548f49e949effbc32c872_1, c9cb6ae9e27c4e9e8036bcf17d8a9a98_1, da337dac6de242859f5955b524115747_1, ed7500c0735940918385bc82901c0b7a_1, da337dac6de242859f5955b524115747_1, 923d241e054643339dbb05534217cc17_1, 001104d3c6dc4ee6b930c4143863b89e_1, 08465e1576ab4489bfe72b2528d95c98_1, d087a59c70854d69957baa779aefb474_1, 8831ab29198b406db6bd39c64ab029c2_1, 99f755e1ef5144869d1af1f9ca14258e_1, 1bb0a396a8014b5fa7252de34d9aa2e3_1, 62cebf3da26442918898ec6a765760a2_1, 23da3cd5db954301a7d4a1deda674c90_1, cf8732f065354a72ac43565b18818c12_1, 99f755e1ef5144869d1af1f9ca14258e_1, fe00fc60e9714e519d6963bf26c40754_1, 923d241e054643339dbb05534217cc17_1, 001104d3c6dc4ee6b930c4143863b89e_1, 4c0b198032df4bfdae63dac6ae314abc_1, 4d136c8afa54448790c19bb6dec51de3_1, 394ba1f0b4cd45e1a4bfadd86bd27656_1, 60840172d7ea4791b8e0491874277bb0_1, fe00fc60e9714e519d6963bf26c40754_1, a79e1c26ad754ad1ac7d0ab990f9513e_1, daa7eb161d174d5297f1e925e3a11a32_1, 60840172d7ea4791b8e0491874277bb0_1, ed7500c0735940918385bc82901c0b7a_1, ee7cbb6ee8ed403e8c9a77e9083a9c30_1, 0d9dd4358c4f4ed893963c8873d20f33_1, 72ef216d9a8f45dab9cc44ce7944aa34_1, 503198d097084a0f917de90b4fde2015_2, e3fe5d1e53444b2e93ca876568412236_2, d7c8998c3da8404ba022960f34d70987_2, 001104d3c6dc4ee6b930c4143863b89e_2, 86893ac0bf4247729ebda4ae2895878d_2, da337dac6de242859f5955b524115747_2, 4a29f59665fb464c8cd5f1d3b8d97f5b_2, 89db91793f624895bfa530d725284578_2, 77356aeea9564c4b9da021f24fbb36a7_2, f48e6cc8212c4ca2a76187204cce08fc_2, d826c35ad42f4b079d03c39b67ef4b3a_2, f6e883c6aa284ef88f0122fd5bd17ae7_2, 117659c4ae764ba6a483c0672618e92d_2, 8c344f8b107643c58c117784e6ae569d_2, bdf4535730784fdfafa1a5bf33c1d926_2, 7ac37d1294824a86a605dacfcbb872c8_2, 62cebf3da26442918898ec6a765760a2_2, 8831ab29198b406db6bd39c64ab029c2_2, 228c6e43cd5f456d942f5c9b90e73adf_2, 23da3cd5db954301a7d4a1deda674c90_2, bda73095dbf14b7ebd89f265ff92726d_2, 3d3902ecab6343e086dbe1d58c9fc374_2, 503198d097084a0f917de90b4fde2015_2, 0fec70be07c046fc8da27a0d2b6fee98_2, 84f3b233a56443b0bf18a8992eb9edf0_2, 8d002a2a755c4990ab7c2c412e2a128b_2, 56b9753582de4812ab58d5d8a686dffd_2, 2e3096b4a50e4d8282d36036c8137b24_2, 018946d969764cfdaeed4018f5ad379e_2, c27567a58c514f4c821f61ea7847c82d_2, 32ec9512bf7947d78ac50051e9143394_2, bd73f898cc27427c909e412cae0fe4f8_2, da87a58cb15a48d68953a1e9b395e704_2, 64e16602bb854dd4809764f1c7e50f7d_2, 5e3dbb0452814d268bdebdd6d1dd2eb2_2, 47647587367848b3adba7071dd7e4a87_2, 5e3dbb0452814d268bdebdd6d1dd2eb2_2, 47647587367848b3adba7071dd7e4a87_2, 8831ab29198b406db6bd39c64ab029c2_2, 23da3cd5db954301a7d4a1deda674c90_2, 62cebf3da26442918898ec6a765760a2_2, ba10399432264f99a0aa977aef56e439_2, 99f755e1ef5144869d1af1f9ca14258e_2, 38f289ecf09c4e6a9bf6bcd90c1218c0_2, 867584a75bcd4b338b33174e043a0654_2, 47647587367848b3adba7071dd7e4a87_2, 100b062bb71c4252b76454c869a32915_2, 6ea6ae5628ec4dd2a783c2094fe02b36_2, 809a1801869947d2ad15df3ff17abe46_2, 8391426da8e043a28f53901358ce9857_2, 228c6e43cd5f456d942f5c9b90e73adf_2, ba10399432264f99a0aa977aef56e439_2, a7524030bb694581ad93225585da186a_2, 23da3cd5db954301a7d4a1deda674c90_2, 8831ab29198b406db6bd39c64ab029c2_2, 3f9093b18bf0434aa4a5f6ae22924715_2, 1682dd4a81284cbe8b794be1123c4b57_2, 13a6118252fb4654beb5b0ae00a2889a_2, 148778c50cf64dfe85f8eba1f533f7c3_2, 3f9093b18bf0434aa4a5f6ae22924715_2, 618973ae164548f49cbdc99859b9b476_2, 2177bb1b97a34fd2b6b4ae6633106265_2, ba10399432264f99a0aa977aef56e439_2, 580b080d5e7145668c97e62c11aa253e_2, 91eaef00c9c84980af0474d37db71904_2, 618973ae164548f49cbdc99859b9b476_2, 3f9093b18bf0434aa4a5f6ae22924715_2, ba10399432264f99a0aa977aef56e439_2, 015694889b2945daa8fe3c191730efac_2, c8d6b4219f2d4759a00fde55e1f6d5bf_2, 266c12c4f8a74075b08bddf0c465d61a_2, 98eb5d1a29274678a314a473189d5c1f_1, 2beea39ebf424309a2a091e2fc280ac3_1, 99f755e1ef5144869d1af1f9ca14258e_1, 823e4e0d50d64531b2d6ad595e7565b3_1, cf8732f065354a72ac43565b18818c12_1, 2beea39ebf424309a2a091e2fc280ac3_1, 98eb5d1a29274678a314a473189d5c1f_1, eb754840fdc946818090ba4f8c2a310d_1, 447f5a82319c43098af1202968196a39_1, 25061c988fa04930a41ec7b24dfeaa3b_1, 57c6cbc6f2b8409d9f511dd0eebb7612_1, 823e4e0d50d64531b2d6ad595e7565b3_2, 62e176a65be246b38c5b651c0db00c3c_2, 6f3f39cfa21344c8831563af5144d900_2, 98eb5d1a29274678a314a473189d5c1f_2, 67ba9c45db844dc0a99da1cc2dd4658a_2, 1a83bd5a083841ab81d5916d92710533_2, 238f34491c6b46e98efbe2a4da4c9ad2_2, 261193a3ce1c480ebdbf0e76c38fb6ff_2, dec35fd03b8543c686fc85ae7ad2474d_2, 56b9753582de4812ab58d5d8a686dffd_2, 1a83bd5a083841ab81d5916d92710533_2, 2e3096b4a50e4d8282d36036c8137b24_2, 11054b481ed54396873eafa83ac9d1a7_2, 44d820f8fd3c4be29c24a9a9958b76c1_2, 82b183a8927146c7952a07e1e0f0dee0_2, 5ffbd735b4b5415396e330dcc002ec89_2, 9033f25186624f9b91fcf9206ec3c57e_2, 77c3ebe009de436b9597e2993cd32264_2, 4d136c8afa54448790c19bb6dec51de3_2, b305a92df3804472b7569bb961b748eb_2, 60840172d7ea4791b8e0491874277bb0_2, 47647587367848b3adba7071dd7e4a87_2, 5e3dbb0452814d268bdebdd6d1dd2eb2_2, 95585c4e642c4e26820978a77cf62f80_2, 38f289ecf09c4e6a9bf6bcd90c1218c0_2, 3e950867203a40d1bf6b740a477090df_2, 997576a695cc4868b54dd5cc7ea82432_2, 32ec9512bf7947d78ac50051e9143394_2, 61398487cd884033b63f231c04cba966_2, 18da6a628b954052a0adae4e8088addb_2, 81002ba54419464093f3b68feea01078_2, 388e9ec2dbf34490b79931cf962b6255_2, 03d163112f0e49088ad38c70bd498086_2, fc33fa5f699049fc90d705989303ac89_2, 31d45cc979124e51951783fc570358f9_2, fc33fa5f699049fc90d705989303ac89_2, 54382310ec5b49cbaf3a2f1e461c420c_2, 918138ce98c74a13b83c78f23b46f46a_2, b47bdb30d88b46f19cbdec43ed831397_2, 05c9effb287a4d90bd2dd23995c28ba7_2, fa33e3ff3ecd4551b30dde1063801dd1_2, 07e66c74b9ab4e21bdad26bdc6017f18_2, af9f16d828ee4cc1a15891376313a4d9_2, 3def7fe4ec0b4f978dcb3d5f8f4494a0_2, d633eee7d3894d6385b433d353358a13_2, f6e883c6aa284ef88f0122fd5bd17ae7_2, 62cebf3da26442918898ec6a765760a2_3, 1bb0a396a8014b5fa7252de34d9aa2e3_3, 01134321bfff4482bf5758a43e8fc17a_3, 787c72283e2e4366a5644b7ff5f3b6be_3, 73d85e55fa764e9f816c70439afe1789_3, 95585c4e642c4e26820978a77cf62f80_3, 47647587367848b3adba7071dd7e4a87_3, f0cfac9142344532bb599308581efaac_3, 5d26cf30a97f4ed69cce7fafed96e739_3, 0c21530ed2bb4d7698ff844c0e7c9b87_1, 867584a75bcd4b338b33174e043a0654_1, 38f289ecf09c4e6a9bf6bcd90c1218c0_1, b305a92df3804472b7569bb961b748eb_1, 9033f25186624f9b91fcf9206ec3c57e_1, 96ae397305c44f9c8db4c2e8c4d4e248_1, 60840172d7ea4791b8e0491874277bb0_1, 8831ab29198b406db6bd39c64ab029c2_1, 302bbef9af414784aa553929dbda24f9_1, 1030939c623c411ba288a8c35d918f9d_1, d9c377c926054fbb9da7cd80aaa12e54_3, 4c5852d55e1141f6be3fde37a330f3aa_3, bb5a3b0f811844ddb67cdd2abca175b1_3,";

		Indexer indexer = new Indexer();
		HashMap<String, Object> properties = new HashMap<>();
		properties.put("doc_id", "100");
		properties.put("doc_format", "text");
		properties.put("doc_form_type", "free");
		indexer.indexEmbedDocuments(contents, properties);
//		indexer.remove(properties);
	}
	
	
	public boolean index(String contents) {
		return index(contents, null);
	}

	public boolean indexEmbedDocuments(String contents, HashMap<String, Object> properties) {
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
//					String contents_plain = WhitespaceAnalyzer.getPlainText(text);
					addEmbedText(writer, l+1, text.trim(), properties, Contances.SEARCH_CONTENTS_EMBED_DOCUMENT_FIELD);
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
	
	
	
	
	
	
	
	
	
	

	void indexDocs(final IndexWriter writer, Path path) throws IOException {
		if (Files.isDirectory(path)) {
			Files.walkFileTree(path, new SimpleFileVisitor<Path>() {
				@Override
				public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
					try {
						indexLine(writer, file, attrs.lastModifiedTime().toMillis());
					} catch (IOException ignore) {
					}
					return FileVisitResult.CONTINUE;
				}
			});
		} else {
			indexLine(writer, path, Files.getLastModifiedTime(path).toMillis());
		}
	}

	String removeEnds(String in_str, List<String> sp_list) {
		for(String sp: sp_list) {
			if(in_str.endsWith(sp))
				return in_str.substring(0, in_str.indexOf(sp));
		}
		return in_str;
	}
	boolean endsWidth(String in_str, List<String> sp_list) {
		for(String sp: sp_list) {
			if(in_str.endsWith(sp))
				return true;
		}
		return false;
	}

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
	/** Indexes a single document */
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


	/** Indexes a single document */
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
