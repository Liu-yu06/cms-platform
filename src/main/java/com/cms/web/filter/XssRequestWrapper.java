package com.cms.web.filter;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * XSS 请求包装器。
 * <p>
 * 对查询参数与表单参数做 HTML 转义，拦截直接通过参数读取的恶意脚本；
 * JSON 请求体由消息转换器与输出转义负责，因此包装器仅处理参数名值对。
 *
 * @author cms-team
 */
public class XssRequestWrapper extends HttpServletRequestWrapper {

    /** 转义后的参数缓存，避免重复计算 */
    private final Map<String, String[]> sanitizedParameters = new LinkedHashMap<>();

    /**
     * 构造时对全部参数做一次清洗。
     */
    public XssRequestWrapper(HttpServletRequest request) {
        super(request);
        sanitize(request.getParameterMap());
    }

    /**
     * 逐参数转义并保留多值结构。
     */
    private void sanitize(Map<String, String[]> original) {
        for (Map.Entry<String, String[]> entry : original.entrySet()) {
            String[] values = entry.getValue();
            if (values == null) {
                sanitizedParameters.put(entry.getKey(), new String[0]);
                continue;
            }
            String[] cleaned = new String[values.length];
            for (int i = 0; i < values.length; i++) {
                cleaned[i] = cleanValue(values[i]);
            }
            sanitizedParameters.put(entry.getKey(), cleaned);
        }
    }

    /**
     * 单个值转义，复用统一的 HTML 清洗规则。
     */
    private String cleanValue(String value) {
        return value == null ? null : XssCleaner.clean(value);
    }

    @Override
    public String getParameter(String name) {
        String[] values = sanitizedParameters.get(name);
        return values == null || values.length == 0 ? null : values[0];
    }

    @Override
    public String[] getParameterValues(String name) {
        return sanitizedParameters.get(name);
    }

    @Override
    public Map<String, String[]> getParameterMap() {
        return sanitizedParameters;
    }

    @Override
    public Enumeration<String> getParameterNames() {
        return java.util.Collections.enumeration(sanitizedParameters.keySet());
    }

    @Override
    public String getHeader(String name) {
        String header = super.getHeader(name);
        return header == null ? null : XssCleaner.clean(header);
    }
}
