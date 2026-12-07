package com.cms.common.utils;

import com.cms.common.Result;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Web 响应工具，主要供拦截器直接输出 JSON 结果。
 *
 * @author cms-team
 */
public final class WebUtils {

    /** JSON 内容类型 */
    public static final String JSON_CONTENT_TYPE = "application/json;charset=UTF-8";

    private WebUtils() {
    }

    /**
     * 直接向响应写入统一 JSON 结构。
     *
     * @param response 响应对象
     * @param httpStatus HTTP 状态码
     * @param result 统一结果
     */
    public static void writeJson(HttpServletResponse response, int httpStatus, Result<?> result)
            throws IOException {
        response.setStatus(httpStatus);
        response.setContentType(JSON_CONTENT_TYPE);
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        try (PrintWriter writer = response.getWriter()) {
            writer.write(JsonUtils.toJson(result));
            writer.flush();
        }
    }

    /**
     * 判断当前请求是否期望 JSON 响应（AJAX 或 JSON Accept 头）。
     */
    public static boolean expectsJson(javax.servlet.http.HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        boolean isAjax = "XMLHttpRequest".equalsIgnoreCase(requestedWith);
        boolean acceptsJson = accept != null && accept.contains("application/json");
        return isAjax || acceptsJson;
    }
}
