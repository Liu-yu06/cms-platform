package com.cms.web.util;

/**
 * 重定向地址安全工具。
 * <p>
 * 校验登录后回跳地址是否为站内相对路径，防止开放重定向把用户导向外部站点；
 * 仅允许以单斜杠开头且非协议相对的地址。
 *
 * @author cms-team
 */
public final class WebUrlUtil {

    /** 站内默认落地页 */
    public static final String DEFAULT_TARGET = "/home";

    private WebUrlUtil() {
    }

    /**
     * 获得安全的回跳地址，非法输入回退到默认页。
     *
     * @param target 待校验地址
     * @return 可安全重定向的站内路径
     */
    public static String safeRedirect(String target) {
        if (isInternal(target)) {
            return target;
        }
        return DEFAULT_TARGET;
    }

    /**
     * 判断是否为站内相对路径：以 / 开头，但不能是 // 或 /\\ 这类协议相对写法。
     */
    public static boolean isInternal(String target) {
        if (target == null || target.isEmpty()) {
            return false;
        }
        if (!target.startsWith("/")) {
            return false;
        }
        if (target.startsWith("//") || target.startsWith("/\\")) {
            return false;
        }
        return !target.contains("://");
    }
}
