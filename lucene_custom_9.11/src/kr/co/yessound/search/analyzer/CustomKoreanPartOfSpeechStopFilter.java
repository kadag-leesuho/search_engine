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


import java.util.Arrays;

import java.util.Set;
import java.util.stream.Collectors;

import org.apache.lucene.analysis.FilteringTokenFilter;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.ko.POS;
import org.apache.lucene.analysis.ko.tokenattributes.PartOfSpeechAttribute;

/**
 * Removes tokens that match a set of part-of-speech tags.
 * @lucene.experimental
 */
public final class CustomKoreanPartOfSpeechStopFilter extends FilteringTokenFilter {
  private final Set<POS.Tag> stopTags;
  private final PartOfSpeechAttribute posAtt = addAttribute(PartOfSpeechAttribute.class);

  /**
   * Default list of tags to filter.
   */
  public static final Set<POS.Tag> DEFAULT_STOP_TAGS = Arrays.asList(
//	      POS.Tag.EC, //Connective ending (접속어미)
//	      POS.Tag.EF,  // Sentence closing ending (종결 어미)
//	      POS.Tag.EP,  // Pre-final ending (선어말 어미)
//	      POS.Tag.ETM, // Modifier transform endings (전성 어미)
//	      POS.Tag.ETN, // Noun transform endings
	      POS.Tag.IC, // Interjection (감탄사)
//
//	      /**
//	       * Ending Particle (조사)
//	       */
////	      POS.Tag.NNG,
//	      POS.Tag.JC,     // 120, Conjunctive postpositional particle
//	      POS.Tag.JKB,    // 121, Advebial postpositional particle
//	      POS.Tag.JKC,    // 122, Complement postpositional particle
//	      POS.Tag.JKG,    // 123, Adnominal postpositional particle
//	      POS.Tag.JKO,    // 124, Objective postpositional particle
//	      POS.Tag.JKQ,    // 125, Quotation postpositional particle
//	      POS.Tag.JKS,    // 126, Subjective postpositional particle
//	      POS.Tag.JKV,    // 127, Vocative postpositional particle
//	      POS.Tag.JX,     // 128, Auxiliary postpositional particle

	      POS.Tag.MAG,   // 130, General Adverb (일반부사)
	      POS.Tag.MAJ,   // 131, Conjunctive adverb (접속부사)
	      
	      POS.Tag.MM,    // 140, Modifier (수식어/한정어) - [총] 3개, 7일 [내]
//	      POS.Tag.NNB,   //(추가) 152, Dependent noun
	      
	      POS.Tag.SP,    // 164, Space
	      POS.Tag.SSC,   // 165, Closing brackets
	      POS.Tag.SSO,   // 166, Opening brackets
	      POS.Tag.SC,    // 167, Separator
	      POS.Tag.SE,    // 169, Ellipsis (생략 부호(…))
//	      POS.Tag.XPN,   // 181, Prefix (접두사) - [재]출고, [시]아버지
	      POS.Tag.XSA,   // 183, Adjective Suffix (형용사 접미사) = 죄송합니다 → 죄송[하]ㅂ니다
//	      POS.Tag.XSN,   // 184, Noun Suffix (명사 접미사) - 고객[님], 기사[분]
	      POS.Tag.XSV,   // 185, Verb Suffix (동사 접미사) - 관련[하]여, 확인[되]어
	      POS.Tag.UNA,   // -1,  Unknown
	      POS.Tag.NA,    // -1,  Unknown
	      POS.Tag.VCP,   // 172, Positive designator
	      POS.Tag.VSV,    // -1,  Unknown
	      
	      
	      
	      
	      
	      
	      
	      
	      // 9.11 변경
	      POS.Tag.E, // (100, "Verbal endings"),
	      POS.Tag.J  // (120, "Ending Particle"),
	  ).stream().collect(Collectors.toSet());


  /**
   * Create a new {@link CustomKoreanPartOfSpeechStopFilter} with the default
   * list of stop tags {@link #DEFAULT_STOP_TAGS}.
   *
   * @param input    the {@link TokenStream} to consume
   */
  public CustomKoreanPartOfSpeechStopFilter(TokenStream input) {
    this(input, DEFAULT_STOP_TAGS);
  }

  /**
   * Create a new {@link CustomKoreanPartOfSpeechStopFilter}.
   * @param input    the {@link TokenStream} to consume
   * @param stopTags the part-of-speech tags that should be removed
   */
  public CustomKoreanPartOfSpeechStopFilter(TokenStream input, Set<POS.Tag> stopTags) {
    super(input);
    this.stopTags = stopTags;
  }

  @Override
  protected boolean accept() {
    final POS.Tag leftPOS = posAtt.getLeftPOS();
//    return true;
    return leftPOS == null || !stopTags.contains(leftPOS);
  }
}
