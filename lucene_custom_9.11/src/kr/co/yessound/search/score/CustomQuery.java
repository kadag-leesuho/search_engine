package kr.co.yessound.search.score;
import java.io.IOException;
import java.util.HashMap;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.QueryVisitor;
import org.apache.lucene.search.ScoreMode;
import org.apache.lucene.search.Weight;
import org.apache.lucene.search.WildcardQuery;

public class CustomQuery extends Query {
    private Query originalQuery;
    private Analyzer analyzer;
    private Analyzer analyzerPlain;
    private String field = "contents";
    private String field_custom = "contents_plain";
	boolean debug = false;
	String search_text = "";
	HashMap<String, Object> options = null;

    public CustomQuery(Query originalQuery, Analyzer analyzer, Analyzer analyzerPlain, String field, String field_custom, String search_text, HashMap<String, Object> options, boolean debug) {
        super();  // 부모 클래스 Query의 기본 생성자 호출
        this.originalQuery = originalQuery;
        this.analyzer = analyzer;
        this.analyzerPlain = analyzerPlain;
        this.field = field;
        this.field_custom = field_custom; 
        this.search_text = search_text; 
        this.options = options; 
        this.debug = debug;
        
    }

    @Override
    public Weight createWeight(IndexSearcher searcher, ScoreMode scoreMode, float boost) throws IOException {
        Weight originalWeight = null;
        if(originalQuery instanceof WildcardQuery) {
        	originalWeight = new CustomWildcardWeight(this, searcher, scoreMode, boost);
        }else {
            originalWeight = originalQuery.createWeight(searcher, scoreMode, boost);
        }
        LeafReaderContext leafContext = null;
        if(searcher.getTopReaderContext().leaves() != null && searcher.getTopReaderContext().leaves().size() > 0) {
            leafContext = searcher.getTopReaderContext().leaves().get(0);
        }
        return new CustomWeight(searcher, this, originalWeight, analyzer, analyzerPlain, leafContext, field, field_custom, search_text, options, debug);	
    }

    

	@Override
	public String toString(String field) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean equals(Object obj) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public int hashCode() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void visit(QueryVisitor visitor) {
		// TODO Auto-generated method stub
		
	}
}