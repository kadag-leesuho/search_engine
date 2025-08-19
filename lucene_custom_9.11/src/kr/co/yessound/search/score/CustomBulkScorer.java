package kr.co.yessound.search.score;

import java.io.IOException;
import java.util.ArrayList;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.analysis.TokenStream;
import org.apache.lucene.analysis.tokenattributes.CharTermAttribute;
import org.apache.lucene.analysis.tokenattributes.OffsetAttribute;
import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.Term;
import org.apache.lucene.index.TermState;
import org.apache.lucene.index.Terms;
import org.apache.lucene.index.TermsEnum;
import org.apache.lucene.search.BulkScorer;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.LeafCollector;
import org.apache.lucene.search.Scorer;
import org.apache.lucene.search.Weight;
import org.apache.lucene.util.Bits;

public class CustomBulkScorer extends BulkScorer {
	private IndexSearcher searcher;
    private BulkScorer scorer;
    private Analyzer analyzer;
    private Weight weight;
    private String field = "contents";
    private LeafReaderContext leafContext;

    public CustomBulkScorer(IndexSearcher searcher, Weight weight, BulkScorer scorer, Analyzer analyzer) {
    	this.searcher = searcher;
        this.scorer = scorer;
        this.analyzer = analyzer;
        this.weight = weight;
        this.leafContext = searcher.getTopReaderContext().leaves().get(0);

    }
    
    @Override
    public int score(LeafCollector collector, Bits acceptDocs, int min, int max) throws IOException {
        // Implement custom scoring logic here using collector
    	
        int score = scorer.score(collector, acceptDocs, min, max);

//    	if(scorer != null && scorer.docID() >= 0) {
//    		score = calcSimilarity(scorer.docID());
//    	}
        
        return score;
    }

	@Override
	public long cost() {
		// TODO Auto-generated method stub
		return 0;
	}

	
	
	

    float calcSimilarity(int docId) {
    	ArrayList<Integer> positions = new ArrayList<>();
    	
    	float score = 0;
        try {

            String textFieldContent = searcher.doc(docId).get(field);
            try (TokenStream tokenStream = analyzer.tokenStream(field, textFieldContent)) {
                CharTermAttribute charTermAttribute = tokenStream.addAttribute(CharTermAttribute.class);
                OffsetAttribute offsetAttribute = tokenStream.addAttribute(OffsetAttribute.class);

                // Set to keep track of unique positions
                

                // Iterate over tokens and extract position information
                tokenStream.reset();
                while (tokenStream.incrementToken()) {
                    String term = charTermAttribute.toString();
//                    TermState termState = getTermState(leafContext, term);
                    int startOffset = offsetAttribute.startOffset();
                    int endOffset = offsetAttribute.endOffset();
                    int position = startOffset;  // You may use endOffset if needed

                    // Custom logic to process term, startOffset, endOffset, and position
                    // ...

                    // Keep track of unique positions
                    positions.add(position);
                }

                // Custom logic using positions
                // ...
            }
        }catch (Exception e) {
			e.printStackTrace();
		}
        return score;
    }

    private TermState getTermState(LeafReaderContext context, Term term) throws IOException {
        Terms terms = context.reader().terms(term.field());

        if (terms != null) {
            TermsEnum termsEnum = terms.iterator();
            if (termsEnum.seekExact(term.bytes())) {
                return termsEnum.termState();
            }
        }

        return null;
    }
}