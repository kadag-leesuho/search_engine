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
package kr.co.yessound.search.analyzer;

import static org.apache.lucene.analysis.TokenStream.DEFAULT_TOKEN_ATTRIBUTE_FACTORY;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Set;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.LowerCaseFilter;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.Tokenizer;
import org.apache.lucene.analysis.ko.KoreanTokenizer;
import org.apache.lucene.analysis.ko.KoreanTokenizer.DecompoundMode;
import org.apache.lucene.analysis.ko.POS;
import org.apache.lucene.analysis.ko.dict.UserDictionary;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.analysis.tokenattributes.PackedTokenAttributeImpl;

/**
 * Analyzer for Korean that uses morphological analysis.
 * @see KoreanTokenizer
 * @lucene.experimental
 *
 * @since 7.4.0
 */
public class CustomKoreanPlainAnalyzer extends Analyzer {
  private final UserDictionary userDict;
  private final KoreanTokenizer.DecompoundMode mode;
  private final Set<POS.Tag> stopTags;

  /**
   * Creates a new KoreanAnalyzer.
   */
  public CustomKoreanPlainAnalyzer() {
//	  this(null, KoreanTokenizer.DEFAULT_DECOMPOUND, KoreanPartOfSpeechStopFilter.DEFAULT_STOP_TAGS, false);
    this(null, DecompoundMode.NONE, CustomKoreanParticleStopFilter.DEFAULT_STOP_TAGS);
  }

  /**
   * Creates a new KoreanAnalyzer.
   *
   * @param userDict Optional: if non-null, user dictionary.
   * @param mode Decompound mode.
   * @param stopTags The set of part of speech that should be filtered.
   * @param outputUnknownUnigrams If true outputs unigrams for unknown words.
   */
  public CustomKoreanPlainAnalyzer(UserDictionary userDict, DecompoundMode mode, Set<POS.Tag> stopTags) {
    super();
    this.userDict = userDict;
    this.mode = mode;
    this.stopTags = stopTags;
  }

  @Override
  protected TokenStreamComponents createComponents(String fieldName) {
    Tokenizer tokenizer = new KoreanTokenizer(DEFAULT_TOKEN_ATTRIBUTE_FACTORY, userDict, mode, false);
    TokenStream stream = null;
	stream = new CustomKoreanParticleStopFilter(tokenizer, stopTags);
    stream = new LowerCaseFilter(stream);

    return new TokenStreamComponents(tokenizer, stream);
  }

  @Override
  protected TokenStream normalize(String fieldName, TokenStream in) {
    TokenStream result = new LowerCaseFilter(in);
    return result;
  }

  public static ArrayList<String> getPlainTermList(String text) {
	  ArrayList<String> terms_list = new ArrayList<>();
	  TokenStream tokenStream = null;
	  Analyzer analyzer = null;
	  try {
		  // KoreanAnalyzer를 생성합니다.
		  analyzer = new CustomKoreanPlainAnalyzer();

		  // 형태소 분석을 수행하기 위해 TokenStream을 가져옵니다.
		  tokenStream = analyzer.tokenStream("", new StringReader(text));

		  tokenStream.reset();
		  while (tokenStream.incrementToken()) {
			  CharTermAttribute char_att = tokenStream.getAttribute(CharTermAttribute.class);
			  terms_list.add(char_att.toString());
		  }

	  } catch (IOException e) {
		  e.printStackTrace();
	  }finally {
		  if(tokenStream != null) {
			  try {
				  tokenStream.end();
				  tokenStream.close();
				  analyzer.close();
			  }catch (Exception e) {}
		  }
	  }
	  return terms_list;

  }

  public static String getPlainText(String text) {
  	String plain_text = text;
      TokenStream tokenStream = null;
      Analyzer analyzer = null;
      try {
          // KoreanAnalyzer를 생성합니다.
          analyzer = new CustomKoreanPlainAnalyzer();

          // 형태소 분석을 수행하기 위해 TokenStream을 가져옵니다.
          tokenStream = analyzer.tokenStream("", new StringReader(plain_text));

          tokenStream.reset();
          while (tokenStream.incrementToken()) {
        	  CharTermAttribute char_att = tokenStream.getAttribute(CharTermAttribute.class);
        	  int sp = ((PackedTokenAttributeImpl)char_att).startOffset();
        	  String term = char_att.toString();
        	  if(plain_text.length() >= sp + term.length()) {
        		  plain_text = plain_text.substring(0, sp) + makesBlanks(term) + text.substring(sp + term.length());
        	  }
          }

      } catch (IOException e) {
          e.printStackTrace();
      }finally {
			if(tokenStream != null) {
              try {
		            tokenStream.end();
		            tokenStream.close();
		            analyzer.close();
              }catch (Exception e) {}
			}
		}
      return plain_text;
  }
  
  static String makesBlanks(String str) {
  	String b ="";
  	for(int i=0 ; i < str.length() ; i++)
  		b += " ";
  	return b;
  }
  
}
