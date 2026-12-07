package com.cms.web.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 安全响应头过滤器。
 * <p>
 * 统一为响应追加浏览器侧安全头，降低 MIME 嗅探、点击劫持与引用泄露风险，
 * 头部以有序 Map 维护，便于扩展与测试。
 *
 * @author cms-team
 */
public class SecurityHeaderFilter implements Filter {

    /** 待写入的安全头集合 */
    private final Map<String, String> headers = new LinkedHashMap<>();

    @Override
    public void init(FilterConfig filterConfig) {
        headers.put("X-Content-Type-Options", "nosniff");
        headers.put("X-Frame-Options", "SAMEORIGIN");
        headers.put("X-XSS-Protection", "1; mode=block");
        headers.put("Referrer-Policy", "strict-origin-when-cross-origin");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (response instanceof HttpServletResponse) {
            HttpServletResponse httpResponse = (HttpServletResponse) response;
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                httpResponse.setHeader(entry.getKey(), entry.getValue());
            }
        }
        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {
        headers.clear();
    }

    /**
     * 暴露当前头部配置，便于测试校验。
     */
    public Map<String, String> configuredHeaders() {
        return headers;
    }
}
