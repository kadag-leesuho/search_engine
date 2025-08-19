package kr.co.yessound.search.similarity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.lucene.index.FieldInvertState;
import org.apache.lucene.search.CollectionStatistics;
import org.apache.lucene.search.Explanation;
import org.apache.lucene.search.TermStatistics;
import org.apache.lucene.search.similarities.BM25Similarity;
import org.apache.lucene.search.similarities.Similarity;
import org.apache.lucene.util.SmallFloat;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;

/**
 * Created by jiabao.gao on 2023-04-17.
 */
public class CustomBM25Similarity extends Similarity {
    private static final Similarity BM25_SIM = new BM25Similarity();

    private final String expression;
    private final Map<String, Float> params;

    public CustomBM25Similarity(String expression, Map<String, Float> params) {
        this.expression = expression;
        this.params = params;
    }

    /**
     * Implemented as <code>log(1 + (docCount - docFreq + 0.5)/(docFreq + 0.5))</code>.
     */
    protected float idf(long docFreq, long docCount) {
        return (float) Math.log(1 + (docCount - docFreq + 0.5D) / (docFreq + 0.5D));
    }

    /**
     * The default implementation computes the average as <code>sumTotalTermFreq / docCount</code>
     */
    protected float avgFieldLength(CollectionStatistics collectionStats) {
        return (float) (collectionStats.sumTotalTermFreq() / (double) collectionStats.docCount());
    }

    /**
     * Cache of decoded bytes.
     */
    private static final float[] LENGTH_TABLE = new float[256];

    static {
        for (int i = 0; i < 256; i++) {
            LENGTH_TABLE[i] = SmallFloat.byte4ToInt((byte) i);
        }
    }

    @Override
    public long computeNorm(FieldInvertState state) {
        return BM25_SIM.computeNorm(state);
    }

    /**
     * Computes a score factor for a simple term and returns an explanation
     * for that score factor.
     *
     * <p>
     * The default implementation uses:
     *
     * <pre class="prettyprint">
     * idf(docFreq, docCount);
     * </pre>
     * <p>
     * Note that {@link CollectionStatistics#docCount()} is used instead of
     * {@link org.apache.lucene.index.IndexReader#numDocs() IndexReader#numDocs()} because also
     * {@link TermStatistics#docFreq()} is used, and when the latter
     * is inaccurate, so is {@link CollectionStatistics#docCount()}, and in the same direction.
     * In addition, {@link CollectionStatistics#docCount()} does not skew when fields are sparse.
     *
     * @param collectionStats collection-level statistics
     * @param termStats       term-level statistics for the term
     * @return an Explain object that includes both an idf score factor
     * and an explanation for the term.
     */
    public Explanation idfExplain(CollectionStatistics collectionStats, TermStatistics termStats) {
        final long df = termStats.docFreq();
        final long docCount = collectionStats.docCount();
        final float idf = idf(df, docCount);
        return Explanation.match(idf, "idf, computed as log(1 + (N - n + 0.5) / (n + 0.5)) from:",
                Explanation.match(df, "n, number of documents containing term"),
                Explanation.match(docCount, "N, total number of documents with field"));
    }

    /**
     * Computes a score factor for a phrase.
     *
     * <p>
     * The default implementation sums the idf factor for
     * each term in the phrase.
     *
     * @param collectionStats collection-level statistics
     * @param termStats       term-level statistics for the terms in the phrase
     * @return an Explain object that includes both an idf
     * score factor for the phrase and an explanation
     * for each term.
     */
    public Explanation idfExplain(CollectionStatistics collectionStats, TermStatistics termStats[]) {
        double idf = 0d; // sum into a double before casting into a float
        List<Explanation> details = new ArrayList<>();
        for (final TermStatistics stat : termStats) {
            Explanation idfExplain = idfExplain(collectionStats, stat);
            details.add(idfExplain);
            idf += idfExplain.getValue().floatValue();
        }
        return Explanation.match((float) idf, "idf, sum of:", details);
    }

    @Override
    public SimScorer scorer(float boost, CollectionStatistics collectionStats, TermStatistics... termStats) {
        Explanation idf = termStats.length == 1 ? idfExplain(collectionStats, termStats[0]) : idfExplain(collectionStats, termStats);
        float avgdl = avgFieldLength(collectionStats);
        return new CustomScorer(expression, params, boost, idf, avgdl);
    }

    private static class CustomScorer extends SimScorer {
        private final String expression;
        private final Map<String, Float> params;
        private final float boost;
        private final Explanation idf;
        private final float avgdl;
        

        public CustomScorer(String expression, Map<String, Float> params, float boost, Explanation idf, float avgdl) {
            this.expression = expression;
            this.params = new HashMap<>(params); 
            this.boost = boost;
            this.idf = idf;
            this.avgdl = avgdl;
        }

        @Override
        public float score(float freq, long encodedNorm) {
            final float idf = this.idf.getValue().floatValue();
            final float dl = LENGTH_TABLE[((byte) encodedNorm) & 0xFF]; 
//            params.put("idf", idf);
//            params.put("boost", boost);
//            params.put("tf", freq);
//            params.put("dl", dl);
//            params.put("avgdl", avgdl);
            
            Expression exp = new ExpressionBuilder(expression)
            	      .variables("k", "b", "idf", "boost", "tf", "dl", "avgdl")
            	      .build()
            	      .setVariable("k", params.get("k"))
            	      .setVariable("b", params.get("b"))
            	      .setVariable("idf", idf)
            	      .setVariable("boost", boost)
            	      .setVariable("tf", freq)
            	      .setVariable("dl", dl)
            	      .setVariable("avgdl", avgdl);
            
            return (float)exp.evaluate();
        }
    }
}