package kr.co.yessound.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtils {

	private static final char DEFAULT_TRIM_WHITESPACE = ' ';
    /**
     * Trims spaces from the left side of the string and returns the result.
     * @param string The string to trim.
     * @return A string with all spaces removed from the left side.
     */
    public static String trimLeft(String string){
        return trimLeft( string, DEFAULT_TRIM_WHITESPACE );
    }

    /**
     * Trims the character given from the given string and returns the result.
     * @param string The string to trim, cannot be null.
     * @param trimChar The character to trim from the left of the given string.
     * @return A string with the given character trimmed from the string given.
     */
    public static String trimLeft(final String string, final char trimChar){
    	if(string == null) {
    		return "";
    	}
        final int stringLength = string.length();
        int i;
        
        for (i = 0; i < stringLength && string.charAt(i) == trimChar; i++) {
            /* increment i until it is at the location of the first char that
             * does not match the trimChar given. */
        }

        if (i == 0) {
            return string;
        } else {
            return string.substring(i);
        }
    }

    /**
     * Trims spaces from the right side of the string given and returns the
     * result.
     * @param string The string to trim, cannot be null.
     * @return A string with all whitespace trimmed from the right side of it.
     */
    public static String trimRight(final String string){
        return trimRight(string, DEFAULT_TRIM_WHITESPACE);
    }

    /**
     * Trims the character given from the right side of the string given. The
     * result of this trimming is then returned.
     * @param string The string to trim, cannot be null.
     * @param trimChar The character to trim from the right side of the given string.
     * @return The result of trimming the character given from the right side of the given string.
     */
    public static String trimRight(final String string, final char trimChar){
        final int lastChar = string.length() - 1;
        int i;

        for (i = lastChar; i >= 0 && string.charAt(i) == trimChar; i--) {
            /* Decrement i until it is equal to the first char that does not
             * match the trimChar given. */
        }
        
        if (i < lastChar) {
            // the +1 is so we include the char at i
            return string.substring(0, i+1);
        } else {
            return string;
        }
    }
    
	public static boolean isBlank(Object[] objs){
		return objs == null || objs.length == 0;
	}
	public static boolean isNotBlank(Object[] objs){
		return !isBlank(objs);
	}
	
	public static boolean isBlank(Collection c) {
		return c == null || c.isEmpty();
	}
	public static boolean isNotBlank(Collection c) {
		return !isBlank(c);
	}

    public static String trimToObject(Object o) {
    	return o == null ? "" : o.toString().trim();
    }
    public static String trim(String s) {
    	return s == null ? "" : s.trim();
    }
    
	public static final boolean equalContents(String text1, String text2) {
		if(text1 == null || text2 == null) {
			return false;
		}

		return removeNonContentChar(text1).equals(removeNonContentChar(text2));
	}

	public static final String removeNonContentChar(String text) {
		if(text == null) {
			return null;
		}

		StringBuffer buffer = new StringBuffer();
		char[] cs = text.toCharArray();
		for(int i = 0; i < cs.length; i++) {
			char c = cs[i];
			if(Character.isWhitespace(c) || c == '(' || c == ')' || c == '[' || c == ']' || c == ':' || c == '-' || c == '=') {
				continue;
			}

			buffer.append(c);
		}

		return buffer.
				toString();
	}
	

	public static final String removeSpecialChar(String text) {
		return removeSpecialChar(text, null);
	}
	public static final String removeSpecialChar(String text, Character[] add_sp) {
		if(text == null) {
			return null;
		}

		StringBuffer buffer = new StringBuffer();
		char[] cs = text.toCharArray();
		Character[] sp = {'.', '“', '”', '(', ')', '[', ']', ':', '-', '=', '"', '\'', '/'}; //
		ArrayList<Character> sp_list = new ArrayList<>();
		for(Character c : sp)
			sp_list.add(c);
		
		if(add_sp != null && add_sp.length > 0) 
			for(Character c : add_sp)
				sp_list.add(c);

		
		
		for(int i = 0; i < cs.length; i++) {
			if(sp_list.contains(cs[i])) {
				continue;
			}
			buffer.append(cs[i]);
		}
		return buffer.toString();
	}

	public static Character[] SP_SEARCH_BRACE_OPEN = {'“', '(', '[', '{', ':', ';', '"', '\'',  'ㆍ', '「', ' '}; //'.', 
	public static Character[] SP_SEARCH_BRACE_CLOSE = {'”', ')', ']', '}',  '」'}; //'.', 
	   
	/**
	 * 검색시 비교를위해 특수문자 등 표준화
	 * @param text
	 * @return
	 */
	public static String refineSearchText(String text) {
		return refineSearchText(text, "");
	}
   	public static String refineSearchText(String text, String rep) {
		String refine_text = replaceSpecialChar(text, SP_SEARCH_BRACE_OPEN, " ");
		refine_text = replaceSpecialChar(refine_text, SP_SEARCH_BRACE_CLOSE, rep);
		
		if(rep.length() == 0) {
			while(refine_text.indexOf("  ") >= 0)
				refine_text = refine_text.replaceAll("  ", " ").replaceAll("\r\n", "\n");
		}
		
		return refine_text.toLowerCase();
	}
   	

   	
   	public static int refineIndexOf(String source, String compare) {
   		return refineIndexOf(source, compare, 0, null);
   	}
   	/**
   	 * 특수문자 포함해 문자열의 위치 반환
   	 * @param source
   	 * @param compare
   	 * @return
   	 */
   	public static int refineIndexOf(String source, String compare, int idx, Character[] add_chars) {

   		if(compare.length() == 0) return -1;
   		try {
	   		Character char_sp[] = {'“', '(', '{', ':', ';', '"', '\'',  'ㆍ', '「', '”', ')', '}', '」',',', ' '};
	   		ArrayList<Character> spChar_list = new ArrayList();
	   		if(add_chars != null && add_chars.length > 0) {
	   			for(Character c : char_sp)
	   				spChar_list.add(c);
	   			for(Character c : add_chars)
	   				spChar_list.add(c);
	   		}
	   		
	   		
	   		int c_first = 0;
	   		for(int c=0 ; c < compare.length() ; c++) {
	   			if(!spChar_list.contains(compare.charAt(c))) {
	   				c_first = c;
	   				break;
	   			}
	   		}

	   		for(int s=0 ; s < source.length() ; s++) {
	   			if(spChar_list.contains(source.charAt(s))) continue;

	   			if(source.charAt(s) == compare.charAt(c_first) ) { // && source.length() - s >= compare.length()
	   				if(c_first >= compare.length() - 1) return s;
	   				boolean is_valid = true;
	   				int c=c_first + 1;
	   				for(; c < compare.length() ; c++) {
	   					if(spChar_list.contains(compare.charAt(c))) continue;

	   					if(source.length() <= s+ 1) {
	   						is_valid = false;
	   						break;
	   					}
	   					int add = 0;
	   					for(int s2=s+ 1 ; s2 < source.length() ; s2++) {
	   						if(spChar_list.contains(source.charAt(s2))) continue;

	   						int c2= c + add;
	   						for(; c2 < compare.length() ; c2++) {
	   							if(spChar_list.contains(compare.charAt(c2))) { 
	   								add++;
	   								continue;
	   							}
	   							break;
	   						}

	   						if(source.length() > s2 && compare.length() > c2&& source.charAt(s2) != compare.charAt(c2)) {
	   							is_valid = false;
	   							break;
	   						}else if(c2 >= compare.length() - 1 && s >= idx) {
	   							return s;
	   						}
	   						add++;

	   					}
	   					if(!is_valid) break;
	   				}
	   				if(is_valid && s >= idx) {
	   					return s;
	   				}
	   			}
	   		}
   		}catch (Exception e) {
   			e.printStackTrace();
   		}
   		return -1;
   	}

   	/**
   	 * 특수문자 포함해 문자열 반환
   	 * @param source
   	 * @param compare
   	 * @return
   	 */
   	public static String getRefineText(String source, String compare, int idx, Character[] add_chars) {

   		String found_str = "";
   		Character char_sp[] = {'“', '(', '{', ':', ';', '"', '\'',  'ㆍ', '「', '”', ')', '}', '」',',', ' '};
   		ArrayList<Character> spChar_list = new ArrayList();
   		if(add_chars != null && add_chars.length > 0) {
   			for(Character c : char_sp)
   				spChar_list.add(c);
   			for(Character c : add_chars)
   				spChar_list.add(c);
   		}
   		
   		int found_idx = refineIndexOf(source, compare, idx, add_chars);
   		int c= 0;
   		for(int s=found_idx ; s < source.length() ; s++) {
   			found_str += source.charAt(s);
   			if(spChar_list.contains(source.charAt(s))) continue;

   			
			for(; c < compare.length() ; c++) {
	   			if(spChar_list.contains(compare.charAt(c))) continue;
	   			break;
			}
   			if(source.charAt(s) != compare.charAt(c))
   				return null;
   			if(c == compare.length() - 1) 
   				return found_str;
   			c++;
	   	}
   		return null;
   	}
   	
   	/**
   	 * 검색 wildcard 매칭되는 문자열 위치 반환
   	 * @param source
   	 * @param sentense
   	 * @return
   	 */
   	public static boolean containsWildMatches(String source, String sentense) {
   		if(!hasWildPattern(source)) 
   			return StringUtils.refineIndexOf(sentense, source) >= 0;
   		try {
   			String source_reg = makessWildMatchePattern(source);
   			

			Pattern pattern = Pattern.compile(source_reg);
			Matcher m = pattern.matcher(sentense);
			if(m.find()){
				return true;
			}
   			
   		}catch (Exception e) {
			e.printStackTrace();
		}
   		return false;
   	}

   	/**
   	 * 검색 wildcard 매칭되는 문자열 위치 반환
   	 * @param source
   	 * @param sentense
   	 * @return
   	 */
   	public static boolean containsWildMatches(String source, ArrayList<String> word_list) {
   		try {
   			for(String w : word_list) {
   				if(containsWildMatches(source, w)) {
   					return true;
   				}
   			}
   			
   		}catch (Exception e) {
			e.printStackTrace();
		}
   		return false;
   	}
   	
   	/**
   	 * 검색 wildcard와 매칭되는 문자열 위치 확인
   	 * @param source
   	 * @param word_list
   	 * @return
   	 */
   	public static int getsContainsWildMatchIndex(String source, ArrayList<String> word_list, boolean reverse) {
   		try {
   			for(int i=0 ; i < word_list.size() ; i++) {
   				if(!reverse && hasWildMatch(source, word_list.get(i)))
   					return i;
   				if(reverse && hasWildMatch(word_list.get(i), source))
   					return i;
   			}
   			
   		}catch (Exception e) {
			e.printStackTrace();
		}
   		return -1;
   	}

   	/**
   	 * 검색 wildcard 매칭되는 문자열 위치 반환
   	 * @param source
   	 * @param sentense
   	 * @return
   	 */
   	public static int getsWildMatcheIndex(String source, String sentense) {
   		if(!hasWildPattern(source)) 
   			return sentense.indexOf(source);
   		try {
   			String source_reg = makessWildMatchePattern(source);
   			

			Pattern pattern = Pattern.compile(source_reg);
			Matcher m = pattern.matcher(sentense);
			if(m.find()){
				return sentense.indexOf(m.group());
			}
   			
   		}catch (Exception e) {
			e.printStackTrace();
		}
   		return -1;
   	}
   	
/**
 * 검색 wildcard 패턴 존재여부
 * @param source
 * @return
 */
   	public static boolean hasWildPattern(String source) {
   		if(source.indexOf("#") < 0  && source.indexOf("*") < 0 && source.indexOf("?") < 0 && source.indexOf("|") < 0) 
   			return false;
   		return true;
   	}
/**
 * 검색 wildcard 패턴 목록
 * @param source
 * @return
 */
   	public static String makessWildMatchePattern(String source) {
   		if(!hasWildPattern(source)) 
   			return source;
   		source = refineSearchText(source);
		String source_reg = source.replaceAll("\\?", "([a-zA-Z가-힣])");
		source_reg = source_reg.replaceAll("[*]", "([a-zA-Z가-힣]+)");
		source_reg = source_reg.replaceAll("#", "([0-9]+[.]?[0-9]*)");
		while(source_reg.indexOf("<") >= 0 && source_reg.indexOf("|") > source_reg.indexOf("<") && source_reg.indexOf(">") > source_reg.indexOf("|")) {
			source_reg = source_reg.replaceFirst("\\<", "(").replaceFirst("\\>", ")");
		}
		
   		return source_reg;
   	}
   	


   	
   	/**
   	 * 검색 wildcard 매칭되는 문자열 반환
   	 * @param source
   	 * @param sentense
   	 * @return
   	 */
   	public static String getsWildMatcheText(String source, String sentense) {
   		if(!hasWildPattern(source)) 
   			return sentense.trim().indexOf(source) == 0 ? source:"";
   		try {
   			String source_reg = makessWildMatchePattern(source);

			Pattern pattern = Pattern.compile(source_reg.trim());
			Matcher m = pattern.matcher(sentense);
			if(m.find()){
				return m.group();
			}
   			
   		}catch (Exception e) {
			e.printStackTrace();
		}
   		return "";
   	}
   	
   	/**
   	 * 검색 wildcard 매칭여부 판단
   	 * @param source
   	 * @param compare
   	 * @return
   	 */
   	public static boolean hasWildMatch(String source, String compare) {
   		try {
   			if(!hasWildPattern(source)) 
   				return refineIndexOf(source, compare) >= 0;
   			String source_reg = makessWildMatchePattern(source);

			Pattern pattern = Pattern.compile(source_reg.trim());
			Matcher m = pattern.matcher(compare);
			if(m.find()){
				return compare.equals(m.group());
			}
   			
   		}catch (Exception e) {
			e.printStackTrace();
		}
   		return false;
   	}
   	
	/**
	 * 검색시에 사용
	 * "."의 경우 제외 (소수점 인식 못함)
	 * @param text
	 * @param rep
	 * @return
	 */
	
	static String replaceSpecialChar(String text, Character[] sp, String rep) {
		if(text == null) {
			return null;
		}

		StringBuffer buffer = new StringBuffer();
		char[] cs = text.toCharArray();
		for(int i = 0; i < cs.length; i++) {
			if(Arrays.asList(sp).contains(cs[i])) {
				buffer.append(rep);
				continue;
			}

			buffer.append(cs[i]);
		}

		return buffer.
				toString();
	}

	/**
	 * 검색시에 사용
	 * "."의 경우 제외 (소수점 인식 못함)
	 * @param text
	 * @param rep
	 * @return
	 */
	
	public static String replaceSpecialChar(String text, String rep) {
		if(text == null) {
			return null;
		}

		StringBuffer buffer = new StringBuffer();
		char[] cs = text.toCharArray();
		Character[] sp = {'“', '”', '(', ')', '[', ']', ':', ';', '"', '\'', '/', 'ㆍ', '「', '」', ' '}; //'.', 
		for(int i = 0; i < cs.length; i++) {
			if(Arrays.asList(sp).contains(cs[i])) {
				buffer.append(rep);
				continue;
			}

			buffer.append(cs[i]);
		}

		return buffer.
				toString();
	}

	
	public static void main(String[] args) {
		System.out.println(isDigitPoint("3.2"));
	}
	/**
	 * 
	 * @param in_Str
	 * @return
	 */
	public static boolean isDigit(String in_Str) {
		if(in_Str == null || in_Str.trim().length() == 0) return false;
		try {
			Integer.parseInt(in_Str.trim());
			return true;
		}catch (Exception e) {
			return false;
		}
	}
	/**
	 * 
	 * @param in_Str
	 * @return
	 */
	public static boolean isDigitPoint(String in_Str) {
		if(in_Str == null || in_Str.trim().length() == 0) return false;
		try {
			Double.parseDouble(in_Str.trim());
			return true;
		}catch (Exception e) {
			return false;
		}
	}
	/**
	 * 
	 * @param in_Str
	 * @return
	 */
	public static int parseInt(String in_Str) {
		if(in_Str == null || in_Str.trim().length() == 0 || !isDigit(in_Str)) return 0;
		try {
			return Integer.parseInt(in_Str.trim());
		}catch (Exception e) {
			return 0;
		}
	}
	public static double parseDouble(String in_Str) {
		if(in_Str == null || in_Str.trim().length() == 0 || !isDigit(in_Str)) return 0;
		try {
			return Double.parseDouble(in_Str.trim());
		}catch (Exception e) {
			return 0;
		}
	}
	public static long parseLong(String in_Str) {
		if(in_Str == null || in_Str.trim().length() == 0 || !isDigit(in_Str)) return 0;
		try {
			return Long.parseLong(in_Str.trim());
		}catch (Exception e) {
			return 0;
		}
	}
	

    public static boolean hasCommonWord(String sentence1, String sentence2) {
        // 공백을 기준으로 단어를 분리하여 Set에 저장
        Set<String> words1 = new HashSet<>(Arrays.asList(sentence1.trim().split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(sentence2.trim().split("\\s+")));

        // 교집합을 사용하여 공통 단어가 있는지 확인
        words1.retainAll(words2);
        return !words1.isEmpty();
    }
}
