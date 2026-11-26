package com.qingcheng.campusmarket.util;

import java.util.Arrays;
import java.util.stream.Collectors;

public final class SearchUtil {

    private SearchUtil() {
    }

    /**
     * 过滤布尔全文检索中的控制字符，避免用户输入被解释为查询语法。
     */
    public static String cleanKeyword(String keyword) {
        if (keyword == null) {
            return null;
        }
        String cleaned = keyword.trim()
                .replaceAll("[+\\-<>()~*\"@]", " ")
                .replaceAll("\\s+", " ");
        if (cleaned.length() > 40) {
            cleaned = cleaned.substring(0, 40);
        }
        return cleaned.isEmpty() ? null : cleaned;
    }

    public static String booleanKeyword(String keyword) {
        String cleaned = cleanKeyword(keyword);
        if (cleaned == null) {
            return null;
        }
        return Arrays.stream(cleaned.split(" "))
                .filter(s -> !s.isEmpty())
                .map(s -> "+" + s)
                .collect(Collectors.joining(" "));
    }
}
