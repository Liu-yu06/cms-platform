package com.cms.web.filter;

import java.util.regex.Pattern;

/**
 * XSS 清洗规则工具。
 * <p>
 * 提供基于 HTML 实体转义与危险脚本片段处理的纯静态方法，
 * 不依赖容器，便于被包装器、过滤器与单元测试复用。
 *
 * @author cms-team
 */
public final class XssCleaner {

    /** 匹配脚本标签（不区分大小写，含属性） */
    private static final Pattern SCRIPT_PATTERN =
            Pattern.compile("<\\s*script.*?<\\s*/\\s*script\\s*>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    /** 匹配事件属性，例如 onerror=... */
    private static final Pattern EVENT_PATTERN =
            Pattern.compile("on\\w+\\s*=\\s*([\"']?).*?\\1", Pattern.CASE_INSENSITIVE);

    /** 匹配 javascript: 协议 */
    private static final Pattern PROTOCOL_PATTERN =
            Pattern.compile("javascript\\s*:", Pattern.CASE_INSENSITIVE);

    private XssCleaner() {
    }

    /**
     * 清洗输入：先移除危险脚本片段，再对 HTML 特殊字符做实体转义。
     *
     * @param raw 原始文本
     * @return 安全文本，null 安全
     */
    public static String clean(String raw) {
        if (raw == null || raw.isEmpty()) {
            return raw;
        }
        String withoutScript = SCRIPT_PATTERN.matcher(raw).replaceAll("");
        String withoutEvents = EVENT_PATTERN.matcher(withoutScript).replaceAll("");
        String withoutProtocol = PROTOCOL_PATTERN.matcher(withoutEvents).replaceAll("");
        return escapeHtml(withoutProtocol);
    }

    /**
     * 对 HTML 关键字符做实体转义。
     */
    public static String escapeHtml(String text) {
        if (text == null) {
            return null;
        }
        StringBuilder builder = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            switch (ch) {
                case '<':
                    builder.append("&lt;");
                    break;
                case '>':
                    builder.append("&gt;");
                    break;
                case '&':
                    builder.append("&amp;");
                    break;
                case '"':
                    builder.append("&quot;");
                    break;
                case '\'':
                    builder.append("&#39;");
                    break;
                default:
                    builder.append(ch);
            }
        }
        return builder.toString();
    }

    /**
     * 仅判断文本是否包含明显脚本特征，不做修改。
     */
    public static boolean looksUnsafe(String text) {
        if (text == null) {
            return false;
        }
        return SCRIPT_PATTERN.matcher(text).find()
                || EVENT_PATTERN.matcher(text).find()
                || PROTOCOL_PATTERN.matcher(text).find();
    }
}
