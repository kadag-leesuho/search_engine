package kr.co.yessound.search.score;

import java.io.IOException;
import java.util.Set;

import org.apache.lucene.analysis.Analyzer;
import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.Term;
import org.apache.lucene.search.Explanation;
import org.apache.lucene.search.IndexSearcher;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.ScoreMode;
import org.apache.lucene.search.Scorer;
import org.apache.lucene.search.Weight;

class CustomWildcardWeight extends Weight {

    public CustomWildcardWeight(Query query, IndexSearcher searcher, ScoreMode scoreMode, float boost) {
        super(query);
    }
    @Override
    public Scorer scorer(LeafReaderContext context) throws IOException {
        // 스코어러를 생성하고 반환합니다.
        return null;
    }

    @Override
    public boolean isCacheable(LeafReaderContext ctx) {
        return true;
    }

	@Override
	public Explanation explain(LeafReaderContext context, int doc) throws IOException {
		// TODO Auto-generated method stub
		return null;
	}
}