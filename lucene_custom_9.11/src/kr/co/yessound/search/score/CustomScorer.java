package kr.co.yessound.search.score;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.analysis.tokenattributes.OffsetAttribute;
import org.apache.lucene.document.Document;
import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.Term;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.DocIdSetIterator;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Scorer;
import org.apache.lucene.search.TermQuery;
import org.apache.lucene.search.Weight;

import kr.co.yessound.search.Contances;
import kr.co.yessound.utils.StringUtils;

public class CustomScorer extends Scorer {
	IndexSearcher searcher;
    private final Scorer scorer;
    private final Analyzer analyzer;
    private final Analyzer analyzerPlain;
    private final Weight weight;
    private final LeafReaderContext leafContext;
    private String field = "contents";
    private String field_custom = "contents_plain";
    private String search_text = "";
    boolean debug = false;
    HashMap<String, Object> options = null;
    public CustomScorer(IndexSearcher searcher, Weight weight, Scorer scorer, Analyzer analyzer, Analyzer analyzerPlain, String field, String field_custom, LeafReaderContext leafContext, String search_text, HashMap<String, Object> options, boolean debug) {
//        super(CustomQuery.this);
    	super(weight);
    	this.searcher = searcher;
        this.scorer = scorer;
        this.analyzer = analyzer;
        this.analyzerPlain = analyzerPlain;
        this.weight = weight; 
        this.field = field; 
        this.field_custom = field_custom; 
        this.debug = debug; 
        this.leafContext = leafContext;
        this.search_text = search_text;
        this.options = options;

    }
    

    @Override
    public float score() throws IOException {
        // Implement custom scoring logic here
    	float score = 0;
    	if(scorer != null && scorer.docID() >= 0) {
    		int doc_id = scorer.docID();
    		if(leafContext != null && leafContext.docBase > 0)
    			doc_id += leafContext.docBase;
    		score = calcScore(doc_id);
    	}
    	return score;
    }
    

    
    float calcScore(int docId) {
    	
    	float score = 0;
        try {
        	Document document_ori = searcher.doc(docId);
        	// 검색어 Term
    		ArrayList<String> search_terms = new ArrayList<>();
    		
    		if(field_custom.equals(Contances.SEARCH_CONTENTS_EMBED_DOCUMENT_FIELD)) {

                String content = null;
                if(document_ori != null) 
                	content = document_ori.get(field_custom);
                int depth = -1;
                if(options.containsKey("depth"))
                	depth = StringUtils.parseInt(options.get("depth").toString());
                
                if(document_ori != null && content != null && content.length() > 0) {
        			for(String text : search_text.split(",")) {
        				text = text.trim().toLowerCase();
        				if(depth > 0 && text.indexOf("_") > 0) {
        					try {
        						if(StringUtils.parseInt(text.substring(text.lastIndexOf("_") + 1))  > depth)
        							continue;
        					}catch (Exception e) {}
        				}
        					
        				search_terms.add(text);
  	           			 if(search_terms.size() > 1000)
   	           				 break;
        			}
                }else {
                	if(weight.getQuery() instanceof BooleanQuery) {
   	           		 List<BooleanClause> clauses = ((BooleanQuery)weight.getQuery()).clauses();
	   	           		 for(BooleanClause clause : clauses) {
	   	           			 search_terms.add(((TermQuery)clause.getQuery()).getTerm().text());
	   	           			 if(search_terms.size() > 1000)
	   	           				 break;
	   	           		 }
	   	           	}else if(weight.getQuery() instanceof TermQuery) {
	   	   	       		 Term term = ((TermQuery)weight.getQuery()).getTerm();
	   	   	   			 search_terms.add(term.text());
	   	   	       	}
                }
    		}else {
            	if(weight.getQuery() instanceof BooleanQuery) {
	           		 List<BooleanClause> clauses = ((BooleanQuery)weight.getQuery()).clauses();
	           		 for(BooleanClause clause : clauses) {
	           			 search_terms.add(((TermQuery)clause.getQuery()).getTerm().text());
   	           			 if(search_terms.size() > 1000)
   	           				 break;
	           		 }
	           	}else if(weight.getQuery() instanceof TermQuery) {
	   	       		 Term term = ((TermQuery)weight.getQuery()).getTerm();
	   	   			 search_terms.add(term.text());
	   	       	}
    		}
        	
        	int search_term_count = search_terms.size();
        	

            ArrayList<String> original_terms = new ArrayList<>();
        	ArrayList<Integer> positions = new ArrayList<>();

        	
        	if(document_ori.get(field) != null) 
            	getTokenList(docId, field, analyzer, original_terms, positions);

    		if(field_custom.equals(Contances.SEARCH_CONTENTS_EMBED_DOCUMENT_FIELD)) {
    			for(String text : document_ori.get(field_custom).split(","))
    				original_terms.add(text.trim().toLowerCase());
    		}else if(document_ori.get(field_custom) != null) {
    			for(String text : document_ori.get(field_custom).split(" "))
    				original_terms.add(text.trim().toLowerCase());
    		}


            ArrayList<String> not_matched_terms = new ArrayList<>();
            ArrayList<String> matched_terms = new ArrayList<>();
            ArrayList<Integer> matched_indies = new ArrayList<>();
            for(String term_srch : search_terms) {

        		if(field_custom.equals(Contances.SEARCH_CONTENTS_EMBED_DOCUMENT_FIELD)) {
                	int index = -1;
        			for(int i=0 ; i < original_terms.size() ; i++) {
        				if(StringUtils.hasCommonWord(term_srch, original_terms.get(i))) {
        					index = i;
        					break;
        				}
        			}
                	if(index >= 0) {
                		original_terms.set(index, "#");
                		matched_terms.add(term_srch);
                		matched_indies.add(index);
  	           			if(matched_terms.size() > 1000)
   	           				 break;
                	}else {
                		not_matched_terms.add(term_srch);
                	}
        			
        		}else {
                	int index = original_terms.indexOf(term_srch);
                	if(index >= 0) {
                		original_terms.set(index, "#");
                		matched_terms.add(term_srch);
                		matched_indies.add(index);
  	           			if(matched_terms.size() > 1000)
  	           				 break;
                	}else {
                		not_matched_terms.add(term_srch);
                	}
        		}
            }
            if(debug) System.out.println("match:"+matched_terms+" - "+matched_indies + "(X)"+not_matched_terms);

            score = calcSimilarity(matched_indies, search_term_count, original_terms.size());
            
            ArrayList<Integer> matched_indies_cp = (ArrayList<Integer>)matched_indies.clone();
            for(int i=0 ; i < matched_indies_cp.size() ; i ++) {
            	List<Integer> indices = indexOfList(original_terms, matched_terms.get(i));
            	if(indices.size() > 1) {
            		for(int idx=1 ; idx < indices.size() ; idx++) {
            			matched_indies_cp.set(i, indices.get(idx));
            			float i_score = calcSimilarity(matched_indies_cp, search_term_count, original_terms.size(), true, false);
            			if(i_score > score) {
            				score  = i_score;
                			matched_indies.set(i, idx);
            			}
            		}
            	}
            }
            
            
        }catch (Exception e) {
			e.printStackTrace();
		}
        return score;
    }
    
    void getTokenList( int docId, String field, Analyzer analyzer, ArrayList<String> original_terms, ArrayList<Integer> positions) {
    	String textFieldContent = "";
    	try {
	        textFieldContent = searcher.doc(docId).get(field);
	        if(textFieldContent != null) {
		        try (TokenStream tokenStream = analyzer.tokenStream(field, textFieldContent)) {
		            CharTermAttribute charTermAttribute = tokenStream.addAttribute(CharTermAttribute.class);
		            OffsetAttribute offsetAttribute = tokenStream.addAttribute(OffsetAttribute.class);
		
		            tokenStream.reset();
		
		        	// 대상문장 Term
		            while (tokenStream.incrementToken()) {
		                String term = charTermAttribute.toString();
		                int startOffset = offsetAttribute.startOffset();
		                int position = startOffset;  // You may use endOffset if needed
		
		                original_terms.add(term);
		                positions.add(position);
		            }
		        }
	        }
        }catch (Exception e) {
        	System.err.println("[ERROR]"+field+" "+textFieldContent);
			e.printStackTrace();
		}
    }
    
    List<Integer> indexOfList(ArrayList<String> list, String target){
    	List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equals(target)) {
                indices.add(i);
            }
        }

        return indices;
    }
    
    float calcSimilarity(ArrayList<Integer> matched_indies, int search_term_count, int ori_term_count) {
    	return calcSimilarity(matched_indies, search_term_count, ori_term_count, true, true);
    }
    
    float calcSimilarity(ArrayList<Integer> matched_indies, int search_term_count, int ori_term_count, boolean use_distance, boolean use_order) {
    	float score = 100;
    	try {


            // 매칭
            score = ((float)100 * matched_indies.size()) / ((search_term_count+ori_term_count)/2);

            // 순서
            if(use_order) {
                float order_gap = 0;
                long max_misorder = calcMaxOrder(matched_indies.size() - 1);


                ArrayList<Integer> matched_indies_cp = ( ArrayList<Integer>)matched_indies.clone();
                ArrayList<Integer> order_indices = new ArrayList<>();
                while(matched_indies_cp.size() > 0) {
                    Integer minValue = Collections.min(matched_indies_cp);
                    matched_indies_cp.remove(minValue);
                    Integer minIndex = matched_indies.indexOf(minValue);
                	order_indices.add(minIndex);
                }
                
                for(int i=0 ; i < order_indices.size() ; i++) {
                	int misorder = 0;
                	for(int j=i+1 ; j < order_indices.size() ; j++) {
            			int i_add = order_indices.get(j) - order_indices.get(i);
        				int i_cur = Math.abs(j - i);
    					i_add = order_indices.get(i) - order_indices.get(j);
    					if(i_add + i_cur != 0)
    						misorder += Math.abs(i_add + i_cur);
                	}
                	float order_gap_sub = 0;
                	if(misorder > 0) {
                    	if(max_misorder <= misorder) {
                    		order_gap_sub = ((float)1.0 / (float)matched_indies.size()) * ((float)(max_misorder - misorder) / (float)max_misorder);
                    	}else {
                    		order_gap_sub = ((float)1.0 / (float)matched_indies.size()) * ((float)1 / (float)max_misorder);
                    	}
                	}
                	order_gap += order_gap_sub;
                }
                if(order_gap > 0)
            		score = score * order_gap;
            }

            // 거리
            if(use_distance) {
                // 정렬
                Collections.sort(matched_indies);

                // 
                float distance_gap = (float) 1.0 / (float)matched_indies.size();
                for(int i=1 ; i < matched_indies.size() ; i++) {
                	int gap = matched_indies.get(i) - matched_indies.get(i-1);
                	if(gap == 0) {
//                		distance_gap +=1;
                	}else {
                    	distance_gap += ((float)1.0 / (float)matched_indies.size()) * ((float)1.0/(float)gap);
                	}
                }
                if(distance_gap == 0) distance_gap = 1;
                
                distance_gap = ((int)(distance_gap * 1000))/1000;

                if(distance_gap == 0) distance_gap = 1;
               score = score * distance_gap;
            }
    	}catch (Exception e) {
			e.printStackTrace();
		}
        return score;
    }
    
    long calcMaxOrder(int number) {
        long result = 0;

        for (int i = 1; i <= number; i++) {
            result += i;
        }
        return result;
    }

    
    long factorial(int number) {
        long result = 1;

        for (int factor = 2; factor <= number; factor++) {
            result *= factor;
        }

        return result;
    }

    @Override
    public int docID() {
        return scorer.docID();
    }

    @Override
    public DocIdSetIterator iterator() {
    	if(scorer == null)
    		return CustomIterator.empty();
        return new CustomIterator(scorer.iterator());
    }


	@Override
	public float getMaxScore(int upTo) throws IOException {
		// TODO Auto-generated method stub
		return 0;
	}
}