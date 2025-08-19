package kr.co.yessound.search.score;

import java.io.IOException;
import java.util.HashMap;
import java.util.Set;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.index.IndexReader;
import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.Term;
import org.apache.lucene.index.TermState;
import org.apache.lucene.index.Terms;
import org.apache.lucene.index.TermsEnum;
import org.apache.lucene.search.BulkScorer;
import org.apache.lucene.search.Explanation;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.Scorer;
import org.apache.lucene.search.Weight;

public class CustomWeight extends Weight {
	private final IndexSearcher searcher;
    private final Weight delegate;
    private final Analyzer analyzer;
    private final Analyzer analyzerPlain;
    private final LeafReaderContext context;
    private String field = "contents";
    private String field_custom = "contents_plain";
    private String search_text = "";
    boolean debug = false;
    HashMap<String, Object> options = null;

    public CustomWeight(IndexSearcher searcher, Query query, Weight delegate, Analyzer analyzer,Analyzer analyzerPlain, LeafReaderContext context, String field, String field_custom, String search_text, HashMap<String, Object> options, boolean debug) {
        super(query);
        this.searcher = searcher;
        this.delegate = delegate;
        this.analyzer = analyzer;
        this.analyzerPlain = analyzerPlain;
        this.context = context;
        this.field = field; 
        this.field_custom = field_custom; 
        this.search_text = search_text;
        this.options = options;
        this.debug = debug;
    }

    @Override
    public Scorer scorer(LeafReaderContext context) throws IOException {
        return new CustomScorer(searcher, delegate, delegate.scorer(context), analyzer, analyzerPlain, field, field_custom, context, search_text, options, debug);
    }

//    @Override
//    public BulkScorer bulkScorer(LeafReaderContext context) throws IOException {
//        return new CustomBulkScorer(searcher, delegate, delegate.bulkScorer(context), analyzer);
//    }

    @Override
    public boolean isCacheable(LeafReaderContext ctx) {
        return delegate.isCacheable(ctx);
    }

	@Override
	public Explanation explain(LeafReaderContext context, int doc) throws IOException {
		// TODO Auto-generated method stub
		return Explanation.match(1f, "Explanation for custom query");
	}

    // Implement other Weight methods as needed
}