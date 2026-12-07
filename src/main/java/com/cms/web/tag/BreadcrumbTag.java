package com.cms.web.tag;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.JspWriter;
import javax.servlet.jsp.tagext.TagSupport;
import java.io.IOException;

/**
 * 面包屑导航标签。
 * <p>
 * 接收以斜杠分隔的层级文本，渲染为带分隔符的面包屑，
 * 最后一级作为当前页高亮，帮助用户理解所处模块层级。
 *
 * @author cms-team
 */
public class BreadcrumbTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    /** 层级文本，使用 / 分隔，例如 系统管理/用户管理 */
    private String levels;

    @Override
    public int doStartTag() throws JspException {
        JspWriter out = pageContext.getOut();
        try {
            out.write(render());
        } catch (IOException ex) {
            throw new JspException("渲染面包屑失败", ex);
        }
        return SKIP_BODY;
    }

    /**
     * 拆分层级并生成面包屑 HTML。
     */
    private String render() {
        if (levels == null || levels.trim().isEmpty()) {
            return "<div class=\"breadcrumb\"></div>";
        }
        String[] parts = levels.split("/");
        StringBuilder builder = new StringBuilder();
        builder.append("<div class=\"breadcrumb\">");
        for (int i = 0; i < parts.length; i++) {
            String text = parts[i].trim();
            if (text.isEmpty()) {
                continue;
            }
            if (i == parts.length - 1) {
                builder.append("<span class=\"current-crumb\">").append(text).append("</span>");
            } else {
                builder.append("<span class=\"crumb\">").append(text).append("</span>");
                builder.append("<span class=\"separator\">/</span>");
            }
        }
        builder.append("</div>");
        return builder.toString();
    }

    public void setLevels(String levels) {
        this.levels = levels;
    }
}
