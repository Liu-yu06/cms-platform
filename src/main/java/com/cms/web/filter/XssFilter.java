package com.cms.web.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.io.IOException;

/**
 * XSS 防护过滤器。
 * <p>
 * 对参数型请求使用 {@link XssRequestWrapper} 包装，JSON 请求体不做参数包装，
 * 避免破坏原始报文；过滤器可通过初始化参数开关，默认启用。
 *
 * @author cms-team
 */
public class XssFilter implements Filter {

    /** 是否启用 */
    private boolean enabled = true;

    @Override
    public void init(FilterConfig filterConfig) {
        String configValue = filterConfig.getInitParameter("enabled");
        if (configValue != null) {
            enabled = Boolean.parseBoolean(configValue);
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (enabled && request instanceof HttpServletRequest
                && !isJsonBody((HttpServletRequest) request)) {
            chain.doFilter(new XssRequestWrapper((HttpServletRequest) request), response);
        } else {
            chain.doFilter(request, response);
        }
    }

    /**
     * 判断是否为 JSON 请求体，这类请求交由消息转换器处理。
     */
    private boolean isJsonBody(HttpServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null && contentType.toLowerCase().contains("application/json");
    }

    @Override
    public void destroy() {
        // 无需要释放的资源
    }

    public boolean isEnabled() {
        return enabled;
    }
}
