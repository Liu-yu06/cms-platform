package com.cms.web.tag;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.JspWriter;
import javax.servlet.jsp.tagext.TagSupport;
import java.io.IOException;

/**
 * HTML 安全转义标签。
 * <p>
 * 将用户可控文本中的特殊字符转义为实体引用后再输出，
 * 避免在服务端渲染场景下产生跨站脚本风险。
 *
 * @author cms-team
 */
public class HtmlEscapeTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    /** 待输出的原始文本 */
    private String value;

    @Override
    public int doStartTag() throws JspException {
        JspWriter out = pageContext.getOut();
        try {
            out.write(escape(value));
        } catch (IOException ex) {
            throw new JspException("渲染转义标签失败", ex);
        }
        return SKIP_BODY;
    }

    /**
     * 对 HTML 关键字符做实体替换，null 安全。
     */
    public static String escape(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder builder = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            switch (ch) {
                case '&':
                    builder.append("&amp;");
                    break;
                case '<':
                    builder.append("&lt;");
                    break;
                case '>':
                    builder.append("&gt;");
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

    public void setValue(String value) {
        this.value = value;
    }
}
