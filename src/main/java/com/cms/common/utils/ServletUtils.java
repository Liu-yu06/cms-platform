package com.cms.common.utils;

import com.cms.common.Constants;
import com.cms.common.SessionUser;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet 便捷工具。
 * <p>
 * 从 Spring 的 {@link RequestContextHolder} 中获取当前请求与响应，
 * 让非 Controller 层（如切面、工具）也能便捷读取 Web 上下文，
 * 同时封装会话用户的读取与常用请求头获取。
 *
 * @author cms-team
 */
public final class ServletUtils {

    private ServletUtils() {
    }

    /**
     * 获取当前请求属性，非 Web 线程返回 null。
     */
    public static ServletRequestAttributes getAttributes() {
        return (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    }

    /**
     * 获取当前请求，非 Web 线程返回 null。
     */
    public static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = getAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    /**
     * 获取当前响应，非 Web 线程返回 null。
     */
    public static HttpServletResponse getResponse() {
        ServletRequestAttributes attributes = getAttributes();
        return attributes == null ? null : attributes.getResponse();
    }

    /**
     * 获取当前会话，不存在时不主动创建。
     */
    public static HttpSession getSession() {
        HttpServletRequest request = getRequest();
        return request == null ? null : request.getSession(false);
    }

    /**
     * 读取指定请求头。
     */
    public static String getHeader(String name) {
        HttpServletRequest request = getRequest();
        return request == null ? null : request.getHeader(name);
    }

    /**
     * 读取请求参数。
     */
    public static String getParameter(String name) {
        HttpServletRequest request = getRequest();
        return request == null ? null : request.getParameter(name);
    }

    /**
     * 从会话中读取当前登录用户。
     */
    public static SessionUser getSessionUser() {
        HttpSession session = getSession();
        if (session == null) {
            return null;
        }
        Object user = session.getAttribute(Constants.SESSION_USER_KEY);
        return user instanceof SessionUser ? (SessionUser) user : null;
    }

    /**
     * 获取当前请求的客户端 IP。
     */
    public static String getClientIp() {
        HttpServletRequest request = getRequest();
        return request == null ? "" : IpUtils.getClientIp(request);
    }

    /**
     * 获取请求 URI。
     */
    public static String getRequestUri() {
        HttpServletRequest request = getRequest();
        return request == null ? "" : request.getRequestURI();
    }
}
