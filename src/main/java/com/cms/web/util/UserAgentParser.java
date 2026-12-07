package com.cms.web.util;

/**
 * User-Agent 解析器。
 * <p>
 * 从请求头中识别操作系统与浏览器类型，用于登录日志的环境记录，
 * 采用关键字包含判断，覆盖常见桌面与移动环境。
 *
 * @author cms-team
 */
public final class UserAgentParser {

    private UserAgentParser() {
    }

    /**
     * 解析操作系统名称。
     *
     * @param userAgent 请求头
     * @return 系统名称，无法识别返回 未知系统
     */
    public static String parseOs(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "未知系统";
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("windows nt 10")) {
            return "Windows 10/11";
        }
        if (ua.contains("windows nt 6.3")) {
            return "Windows 8.1";
        }
        if (ua.contains("windows nt 6.1")) {
            return "Windows 7";
        }
        if (ua.contains("windows")) {
            return "Windows";
        }
        if (ua.contains("android")) {
            return "Android";
        }
        if (ua.contains("iphone") || ua.contains("ipad")) {
            return "iOS";
        }
        if (ua.contains("mac os x")) {
            return "macOS";
        }
        if (ua.contains("linux")) {
            return "Linux";
        }
        return "未知系统";
    }

    /**
     * 解析浏览器名称。
     *
     * @param userAgent 请求头
     * @return 浏览器名称，无法识别返回 未知浏览器
     */
    public static String parseBrowser(String userAgent) {
        if (userAgent == null || userAgent.isEmpty()) {
            return "未知浏览器";
        }
        String ua = userAgent.toLowerCase();
        if (ua.contains("edg/")) {
            return "Edge";
        }
        if (ua.contains("chrome") && !ua.contains("edg")) {
            return "Chrome";
        }
        if (ua.contains("firefox")) {
            return "Firefox";
        }
        if (ua.contains("safari") && !ua.contains("chrome")) {
            return "Safari";
        }
        if (ua.contains("msie") || ua.contains("trident")) {
            return "Internet Explorer";
        }
        if (ua.contains("opera") || ua.contains("opr")) {
            return "Opera";
        }
        return "未知浏览器";
    }

    /**
     * 判断是否为移动端访问。
     */
    public static boolean isMobile(String userAgent) {
        if (userAgent == null) {
            return false;
        }
        String ua = userAgent.toLowerCase();
        return ua.contains("android") || ua.contains("iphone")
                || ua.contains("ipad") || ua.contains("mobile");
    }
}
