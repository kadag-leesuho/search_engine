package kr.co.yessound.search;

import java.util.HashMap;

import org.apache.lucene.document.DoublePoint;
import org.apache.lucene.document.IntPoint;
import org.apache.lucene.index.Term;
import org.apache.lucene.search.BooleanClause;
import org.apache.lucene.search.BooleanQuery;
import org.apache.lucene.search.Query;
import org.apache.lucene.search.TermQuery;

import kr.co.yessound.utils.StringUtils;

public class SearchFilter {
	public SearchFilter() {
		
	}

	public BooleanQuery.Builder setFilter(HashMap<String, Object> filters) {
		BooleanQuery.Builder filter_query = new BooleanQuery.Builder();

		for(Object key : filters.keySet().toArray()){
			Object value_obj = filters.get(key);
			
			String value = value_obj.toString();
			if(value.indexOf("|") >= 0) {
				BooleanQuery.Builder sub_query = new BooleanQuery.Builder();
				boolean is_value = false;
				for(String value_s : value.split("[|]")) {
					if(value_s.trim().length() > 0) {
						is_value = true;
						sub_query.add( new TermQuery(new Term(key+"", value_s.trim())), BooleanClause.Occur.SHOULD);
					}
				}
				if(is_value) 
					filter_query.add(sub_query.build(), BooleanClause.Occur.MUST);
			}else if(value.indexOf("~") >= 0) {
				String pre = value.substring(0, value.indexOf("~"));
				String post = value.substring(value.indexOf("~") +1);
				if((pre.trim().length() == 0 || StringUtils.isDigit(pre.trim()))
						|| (post.trim().length() == 0 || StringUtils.isDigit(post.trim()))) {

					int start=Integer.MIN_VALUE, end=Integer.MAX_VALUE;

					if(pre.trim().length() > 0 && StringUtils.isDigit(pre.trim()))
						start = StringUtils.parseInt(pre.trim());
					if(post.trim().length() > 0 && StringUtils.isDigit(post.trim()))
						end = StringUtils.parseInt(post.trim());
					
					Query rangeQuery = IntPoint.newRangeQuery(key+"", start, end);
					filter_query.add(rangeQuery, BooleanClause.Occur.MUST);
				}else if((pre.trim().length() == 0 || StringUtils.isDigitPoint(pre.trim()))
						|| (post.trim().length() == 0 || StringUtils.isDigitPoint(post.trim()))) {
				
				double start=Double.MIN_VALUE, end=Double.MAX_VALUE;
					
					if(pre.trim().length() > 0 && StringUtils.isDigitPoint(pre.trim()))
						start = StringUtils.parseDouble(pre.trim());
					if(post.trim().length() > 0 && StringUtils.isDigitPoint(post.trim()))
						end = StringUtils.parseDouble(post.trim());
					Query rangeQuery = DoublePoint.newRangeQuery(key+"", start, end);
					filter_query.add(rangeQuery, BooleanClause.Occur.MUST);
				}else {
					filter_query.add(new TermQuery(new Term(key+"", value.trim())), BooleanClause.Occur.MUST);
				}
			}else {
//				BooleanQuery.Builder sub_query = new BooleanQuery.Builder();
//				sub_query.add( new TermQuery(new Term(key+"", value.trim())), BooleanClause.Occur.SHOULD);
//				filter_query.add(sub_query.build(), BooleanClause.Occur.MUST);
				filter_query.add(new TermQuery(new Term(key+"", value.trim())), BooleanClause.Occur.MUST);
			}
		}
		return filter_query;
	}
	
}
