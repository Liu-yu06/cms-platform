package com.cms.web.tag;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.JspWriter;
import javax.servlet.jsp.tagext.TagSupport;
import java.beans.PropertyDescriptor;
import java.io.IOException;
import java.util.Collection;

/**
 * 下拉选项标签。
 * <p>
 * 接收一个 JavaBean 集合，通过反射读取每个元素的值字段与文本字段，
 * 渲染为 &lt;option&gt; 并自动选中当前值，常用于枚举字典与外键选择。
 *
 * @author cms-team
 */
public class OptionSelectTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    /** 选项数据集合，元素为标准 JavaBean */
    private Collection<?> items;

    /** 取值属性名，对应 option 的 value */
    private String valueField;

    /** 展示文本属性名，对应 option 的文本 */
    private String labelField;

    /** 当前选中值 */
    private Object selectedValue;

    /** 是否输出“请选择”空选项 */
    private boolean includeBlank;

    @Override
    public int doStartTag() throws JspException {
        JspWriter out = pageContext.getOut();
        try {
            writeOptions(out);
        } catch (Exception ex) {
            throw new JspException("渲染下拉选项失败", ex);
        }
        return SKIP_BODY;
    }

    /**
     * 输出全部选项。
     */
    private void writeOptions(JspWriter out) throws Exception {
        if (includeBlank) {
            out.write("<option value=\"\">请选择</option>");
        }
        if (items == null) {
            return;
        }
        for (Object bean : items) {
            Object value = readProperty(bean, valueField);
            Object label = readProperty(bean, labelField);
            out.write("<option value=\"");
            out.write(String.valueOf(value));
            out.write("\"");
            if (isSelected(value)) {
                out.write(" selected");
            }
            out.write(">");
            out.write(String.valueOf(label));
            out.write("</option>");
        }
    }

    /**
     * 判断当前选项是否被选中，空值与数字做兼容比较。
     */
    private boolean isSelected(Object value) {
        if (selectedValue == null || value == null) {
            return false;
        }
        if (value.equals(selectedValue)) {
            return true;
        }
        return String.valueOf(value).equals(String.valueOf(selectedValue));
    }

    /**
     * 通过 JavaBean 内省读取属性值。
     */
    private Object readProperty(Object bean, String property) throws Exception {
        PropertyDescriptor descriptor = new PropertyDescriptor(property, bean.getClass());
        return descriptor.getReadMethod().invoke(bean);
    }

    public void setItems(Collection<?> items) {
        this.items = items;
    }

    public void setValueField(String valueField) {
        this.valueField = valueField;
    }

    public void setLabelField(String labelField) {
        this.labelField = labelField;
    }

    public void setSelectedValue(Object selectedValue) {
        this.selectedValue = selectedValue;
    }

    public void setIncludeBlank(boolean includeBlank) {
        this.includeBlank = includeBlank;
    }
}
