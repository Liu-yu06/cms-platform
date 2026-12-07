package com.cms.web.tag;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.JspWriter;
import javax.servlet.jsp.tagext.TagSupport;
import java.io.IOException;

/**
 * 服务端分页标签。
 * <p>
 * 根据总条数、当前页与总页数渲染可点击的分页条，自动保留基础查询串；
 * 页面只需声明标签并传入分页对象字段，无需重复编写分页 HTML。
 *
 * @author cms-team
 */
public class PaginationTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    /** 数据总条数 */
    private long total;

    /** 当前页码（从 1 开始） */
    private long pageNum;

    /** 总页数 */
    private long pages;

    /** 分页请求基础地址 */
    private String url;

    /** 需要保留的附加查询参数（不含 pageNum） */
    private String queryString;

    @Override
    public int doStartTag() throws JspException {
        JspWriter out = pageContext.getOut();
        try {
            out.write(render());
        } catch (IOException ex) {
            throw new JspException("渲染分页标签失败", ex);
        }
        return SKIP_BODY;
    }

    /**
     * 生成分页 HTML，页码窗口最多展示 5 个可跳转页码。
     */
    private String render() {
        StringBuilder builder = new StringBuilder();
        builder.append("<div class=\"pagination\">");
        builder.append("<span class=\"total-info\">共 ").append(total).append(" 条，第 ")
                .append(pageNum).append(" / ").append(Math.max(pages, 1)).append(" 页</span>");

        String suffix = buildQuerySuffix();
        appendNavButton(builder, pageNum > 1, url + "?pageNum=" + (pageNum - 1) + suffix,
                "上一页", false);

        long start = Math.max(1, pageNum - 2);
        long end = Math.min(pages, start + 4);
        if (end - start < 4) {
            start = Math.max(1, end - 4);
        }
        for (long index = start; index <= end; index++) {
            if (index == pageNum) {
                builder.append("<span class=\"current\">").append(index).append("</span>");
            } else {
                builder.append("<a href=\"").append(url).append("?pageNum=").append(index)
                        .append(suffix).append("\">").append(index).append("</a>");
            }
        }

        appendNavButton(builder, pageNum < pages, url + "?pageNum=" + (pageNum + 1) + suffix,
                "下一页", false);
        builder.append("</div>");
        return builder.toString();
    }

    /**
     * 拼接保留的查询参数。
     */
    private String buildQuerySuffix() {
        if (queryString == null || queryString.trim().isEmpty()) {
            return "";
        }
        String cleaned = queryString.startsWith("?") ? queryString.substring(1) : queryString;
        return "&" + cleaned;
    }

    /**
     * 追加一个导航按钮，禁用态输出灰色文本。
     */
    private void appendNavButton(StringBuilder builder, boolean enabled,
                                 String href, String text, boolean strong) {
        if (enabled) {
            builder.append("<a href=\"").append(href).append("\">").append(text).append("</a>");
        } else {
            builder.append("<span class=\"disabled\">").append(text).append("</span>");
        }
    }

    public void setTotal(long total) {
        this.total = total;
    }

    public void setPageNum(long pageNum) {
        this.pageNum = pageNum;
    }

    public void setPages(long pages) {
        this.pages = pages;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }
}
