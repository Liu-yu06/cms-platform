package com.cms.web.token;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.JspWriter;
import javax.servlet.jsp.tagext.TagSupport;
import java.io.IOException;

/**
 * 表单令牌标签。
 * <p>
 * 在 JSP 表单内部调用，自动向会话签发令牌并渲染隐藏域，
 * 服务端再通过 {@link FormTokenHolder#consume} 完成一次性校验。
 *
 * @author cms-team
 */
public class FormTokenTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    /** 隐藏域名称，默认 formToken */
    private String fieldName = "formToken";

    @Override
    public int doStartTag() throws JspException {
        String token = FormTokenHolder.issue(pageContext.getSession());
        JspWriter out = pageContext.getOut();
        try {
            out.write("<input type=\"hidden\" name=\"");
            out.write(fieldName);
            out.write("\" value=\"");
            out.write(token);
            out.write("\">");
        } catch (IOException ex) {
            throw new JspException("渲染表单令牌失败", ex);
        }
        return SKIP_BODY;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }
}
