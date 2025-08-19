package kr.co.yessound.search.score;

import java.io.IOException;

import org.apache.lucene.search.DocIdSetIterator;

public class CustomIterator extends DocIdSetIterator {
    private final DocIdSetIterator delegate;

    public CustomIterator(DocIdSetIterator delegate) {
        this.delegate = delegate;
    }

    @Override
    public int nextDoc() throws IOException {
        // Move to the next document
        int docId = delegate.nextDoc();

//        if (docId != NO_MORE_DOCS) {
//            // Get the term states for the current document
//            TermStates termStates = delegate.termStates();
//
//            // Access the terms for the current document
//            for (Term term : termStates.terms) {
//                // Access the term information using the term states
//                TermState termState = termStates.get(term);
//                PostingsEnum postingsEnum = termStates.context.reader().postings(term, PostingsEnum.POSITIONS, termState, 0);
//
//                // Iterate over the positions of the term in the document
//                while (postingsEnum.nextDoc() != DocIdSetIterator.NO_MORE_DOCS) {
//                    int position = postingsEnum.nextPosition();
//
//                    // Custom logic to handle term and position
//                    // ...
//                }
//            }
//        }

        return docId;
    }

    @Override
    public int docID() {
        return delegate.docID();
    }

    @Override
    public int advance(int target) throws IOException {
        return delegate.advance(target);
    }

    @Override
    public long cost() {
        return delegate.cost();
    }
}