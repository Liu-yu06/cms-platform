package com.cms.common.utils;

import javax.servlet.http.HttpServletRequest;

/**
 * IP 地址工具类，兼容多级代理与反向代理场景。
 *
 * @author cms-team
 */
public final class IpUtils {

    /** 本地回环地址 */
    private static final String LOCALHOST_IPV4 = "127.0.0.1";

    private static final String UNKNOWN = "unknown";

    /** 可能携带真实客户端 IP 的请求头，按优先级排列 */
    private static final String[] IP_HEADERS = {
            "X-Forwarded-For",
            "X-Real-IP",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",
            "HTTP_X_FORWARDED_FOR"
    };

    private IpUtils() {
    }

    /**
     * 获取客户端真实 IP。
     *
     * @param request 当前请求
     * @return 客户端 IP 字符串
     */
    public static String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return UNKNOWN;
        }
        String ip = null;
        for (String header : IP_HEADERS) {
            ip = request.getHeader(header);
            if (StringUtils.isNotBlank(ip) && !UNKNOWN.equalsIgnoreCase(ip)) {
                break;
            }
        }
        // 所有代理头均未命中时使用远端地址
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // X-Forwarded-For 可能包含多级代理，第一个为真实客户端
        if (ip != null && ip.contains(",")) {
            String[] segments = ip.split(",");
            for (String segment : segments) {
                String trimmed = segment.trim();
                if (StringUtils.isNotBlank(trimmed) && !UNKNOWN.equalsIgnoreCase(trimmed)) {
                    ip = trimmed;
                    break;
                }
            }
        }
        // IPv6 本地回环归一为 IPv4 展示
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = LOCALHOST_IPV4;
        }
        return ip;
    }
}
