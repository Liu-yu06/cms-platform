package com.cms.web.util;

import javax.servlet.http.HttpServletRequest;

/**
 * IP 地址工具。
 * <p>
 * 从请求中解析客户端真实 IP，依次检查常见代理转发头，
 * 并对本地回环与多级代理做兼容，供登录日志与操作日志使用。
 *
 * @author cms-team
 */
public final class IpAddressUtil {

    /** 代理可能携带真实 IP 的请求头，按优先级排列 */
    private static final String[] IP_HEADERS = {
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_CLIENT_IP",
            "HTTP_X_FORWARDED_FOR"
    };

    private static final String UNKNOWN = "unknown";

    private static final String LOCAL_IPV4 = "127.0.0.1";

    private static final String LOCAL_IPV6 = "0:0:0:0:0:0:0:1";

    private IpAddressUtil() {
    }

    /**
     * 从请求中获取客户端真实 IP。
     *
     * @param request 当前请求
     * @return 客户端 IP，无法确定返回 getRemoteAddr
     */
    public static String getClientIp(HttpServletRequest request) {
        String ip = null;
        for (String header : IP_HEADERS) {
            ip = request.getHeader(header);
            if (isValid(ip)) {
                break;
            }
        }
        if (!isValid(ip)) {
            ip = request.getRemoteAddr();
        }
        return normalize(ip);
    }

    /**
     * 判断 IP 头值是否有效。
     */
    private static boolean isValid(String ip) {
        return ip != null && !ip.isEmpty() && !UNKNOWN.equalsIgnoreCase(ip);
    }

    /**
     * 标准化处理：X-Forwarded-For 可能含多级，取首个；回环地址统一展示。
     */
    private static String normalize(String ip) {
        if (ip == null) {
            return "";
        }
        if (ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        if (LOCAL_IPV6.equals(ip)) {
            return LOCAL_IPV4;
        }
        return ip;
    }

    /**
     * 判断是否为本地访问。
     */
    public static boolean isLocal(String ip) {
        return LOCAL_IPV4.equals(ip) || LOCAL_IPV6.equals(ip);
    }
}
