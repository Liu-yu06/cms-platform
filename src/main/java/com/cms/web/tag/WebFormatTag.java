package com.cms.web.tag;

import javax.servlet.jsp.JspException;
import javax.servlet.jsp.JspWriter;
import javax.servlet.jsp.tagext.TagSupport;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 通用 Web 格式化标签。
 * <p>
 * 支持文件体积、千分位数字、百分比与日期四种模式，
 * 统一在服务端把原始值转换为可直接展示的文本，避免 JSP 内散落格式化逻辑。
 *
 * @author cms-team
 */
public class WebFormatTag extends TagSupport {

    private static final long serialVersionUID = 1L;

    /** 格式化模式：size / number / percent / date */
    private String type;

    /** 原始值，日期模式接收 Date，其余接收数字 */
    private Object value;

    /** 日期模式的模式串，默认 yyyy-MM-dd HH:mm */
    private String pattern;

    @Override
    public int doStartTag() throws JspException {
        JspWriter out = pageContext.getOut();
        try {
            out.write(format());
        } catch (IOException ex) {
            throw new JspException("渲染格式化标签失败", ex);
        }
        return SKIP_BODY;
    }

    /**
     * 按模式分派格式化。
     */
    private String format() throws JspException {
        if (value == null) {
            return "-";
        }
        if ("date".equals(type)) {
            return formatDate();
        }
        double numeric = toDouble(value);
        if ("size".equals(type)) {
            return formatSize(numeric);
        }
        if ("percent".equals(type)) {
            return new DecimalFormat("0.00").format(numeric * 100) + "%";
        }
        if ("number".equals(type)) {
            return new DecimalFormat("#,##0").format(numeric);
        }
        throw new JspException("不支持的格式化模式：" + type);
    }

    /**
     * 文件体积按 1024 进位，自动选择单位。
     */
    public static String formatSize(double bytes) {
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        double size = bytes;
        int unitIndex = 0;
        while (size >= 1024 && unitIndex < units.length - 1) {
            size = size / 1024;
            unitIndex++;
        }
        DecimalFormat format = unitIndex == 0 ? new DecimalFormat("0")
                : new DecimalFormat("0.00");
        return format.format(size) + " " + units[unitIndex];
    }

    /**
     * 日期格式化。
     */
    private String formatDate() {
        if (!(value instanceof Date)) {
            throw new IllegalArgumentException("date 模式需要 Date 类型");
        }
        String usePattern = pattern == null ? "yyyy-MM-dd HH:mm" : pattern;
        return new SimpleDateFormat(usePattern).format((Date) value);
    }

    /**
     * 安全转换数字，兼容 Number 与数字字符串。
     */
    private double toDouble(Object raw) {
        if (raw instanceof Number) {
            return ((Number) raw).doubleValue();
        }
        return Double.parseDouble(String.valueOf(raw));
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public void setPattern(String pattern) {
        this.pattern = pattern;
    }
}
