package com.cms.common.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * 字符串工具类（自实现，不依赖第三方 commons-lang）。
 *
 * @author cms-team
 */
public final class StringUtils {

    private StringUtils() {
    }

    /**
     * 判断字符串是否为 null 或长度为 0。
     */
    public static boolean isEmpty(CharSequence value) {
        return value == null || value.length() == 0;
    }

    /**
     * 判断字符串是否非空。
     */
    public static boolean isNotEmpty(CharSequence value) {
        return !isEmpty(value);
    }

    /**
     * 判断是否为空白：null、空串或仅含空白字符。
     */
    public static boolean isBlank(CharSequence value) {
        if (value == null) {
            return true;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isWhitespace(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否非空白。
     */
    public static boolean isNotBlank(CharSequence value) {
        return !isBlank(value);
    }

    /**
     * 空值返回默认值，否则去空白后返回。
     */
    public static String defaultIfBlank(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value.trim();
    }

    /**
     * 驼峰转下划线，例如 articleTitle -> article_title。
     */
    public static String camelToUnderline(String camelName) {
        if (isEmpty(camelName)) {
            return camelName;
        }
        StringBuilder builder = new StringBuilder(camelName.length() + 8);
        for (int i = 0; i < camelName.length(); i++) {
            char current = camelName.charAt(i);
            if (Character.isUpperCase(current)) {
                if (i > 0) {
                    builder.append('_');
                }
                builder.append(Character.toLowerCase(current));
            } else {
                builder.append(current);
            }
        }
        return builder.toString();
    }

    /**
     * 下划线转驼峰，例如 article_title -> articleTitle。
     */
    public static String underlineToCamel(String underlineName) {
        if (isEmpty(underlineName)) {
            return underlineName;
        }
        StringBuilder builder = new StringBuilder(underlineName.length());
        boolean upperNext = false;
        for (int i = 0; i < underlineName.length(); i++) {
            char current = underlineName.charAt(i);
            if (current == '_') {
                upperNext = true;
            } else if (upperNext) {
                builder.append(Character.toUpperCase(current));
                upperNext = false;
            } else {
                builder.append(current);
            }
        }
        return builder.toString();
    }

    /**
     * 首字母大写。
     */
    public static String capitalize(String value) {
        if (isEmpty(value)) {
            return value;
        }
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    /**
     * 首字母小写。
     */
    public static String uncapitalize(String value) {
        if (isEmpty(value)) {
            return value;
        }
        return Character.toLowerCase(value.charAt(0)) + value.substring(1);
    }

    /**
     * 按分隔符切分，忽略空白片段。
     */
    public static List<String> split(String value, char separator) {
        List<String> result = new ArrayList<>();
        if (isEmpty(value)) {
            return result;
        }
        StringBuilder segment = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char current = value.charAt(i);
            if (current == separator) {
                if (segment.length() > 0) {
                    result.add(segment.toString());
                    segment.setLength(0);
                }
            } else {
                segment.append(current);
            }
        }
        if (segment.length() > 0) {
            result.add(segment.toString());
        }
        return result;
    }

    /**
     * 左侧填充至目标长度。
     */
    public static String padLeft(String value, int length, char padChar) {
        if (value == null) {
            value = "";
        }
        StringBuilder builder = new StringBuilder();
        while (builder.length() + value.length() < length) {
            builder.append(padChar);
        }
        return builder.append(value).toString();
    }

    /**
     * 判断字符串是否包含任意候选片段。
     */
    public static boolean containsAny(String value, CharSequence... candidates) {
        if (isEmpty(value) || candidates == null) {
            return false;
        }
        for (CharSequence candidate : candidates) {
            if (candidate != null && value.contains(candidate)) {
                return true;
            }
        }
        return false;
    }
}
