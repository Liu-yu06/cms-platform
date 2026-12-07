package com.cms.web.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.util.StringUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 字符串到日期的转换器。
 * <p>
 * 兼容常见的日期与日期时间格式，按顺序尝试解析，空字符串返回 null，
 * 注册到 SpringMVC 后可直接把查询参数绑定到 Date 字段。
 *
 * @author cms-team
 */
public class StringToDateConverter implements Converter<String, Date> {

    /** 支持的解析模式，按精度从高到低排列 */
    private static final String[] PATTERNS = {
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd",
            "yyyy/MM/dd HH:mm:ss",
            "yyyy/MM/dd",
            "yyyyMMddHHmmss",
            "yyyyMMdd"
    };

    @Override
    public Date convert(String source) {
        if (!StringUtils.hasText(source)) {
            return null;
        }
        String trimmed = source.trim();
        for (String pattern : PATTERNS) {
            Date parsed = tryParse(trimmed, pattern);
            if (parsed != null) {
                return parsed;
            }
        }
        throw new IllegalArgumentException("无法解析的日期格式：" + source);
    }

    /**
     * 按指定模式尝试解析，失败返回 null，且严格校验避免部分匹配。
     */
    private Date tryParse(String source, String pattern) {
        SimpleDateFormat format = new SimpleDateFormat(pattern);
        format.setLenient(false);
        try {
            Date date = format.parse(source);
            // 长度一致才视为命中，防止前缀误匹配
            if (format.format(date).length() == source.length()) {
                return date;
            }
            return null;
        } catch (ParseException ex) {
            return null;
        }
    }
}
