package com.cms.common;

/**
 * 基于 ThreadLocal 的用户上下文。
 * <p>
 * 登录拦截器在请求进入时写入，请求结束时清理，
 * 供审计填充、权限切面、日志切面等组件获取当前操作人。
 *
 * @author cms-team
 */
public final class UserContext {

    private UserContext() {
    }

    /** 当前线程的登录用户 */
    private static final ThreadLocal<SessionUser> CONTEXT = new ThreadLocal<>();

    /**
     * 设置当前线程登录用户。
     */
    public static void setContext(SessionUser sessionUser) {
        CONTEXT.set(sessionUser);
    }

    /**
     * 获取当前线程登录用户，未登录返回 null。
     */
    public static SessionUser getContext() {
        return CONTEXT.get();
    }

    /**
     * 获取当前用户 ID。
     */
    public static Long getUserId() {
        SessionUser sessionUser = CONTEXT.get();
        return sessionUser == null ? null : sessionUser.getUserId();
    }

    /**
     * 获取当前登录账号。
     */
    public static String getUsername() {
        SessionUser sessionUser = CONTEXT.get();
        return sessionUser == null ? null : sessionUser.getUsername();
    }

    /**
     * 获取当前用户昵称。
     */
    public static String getNickname() {
        SessionUser sessionUser = CONTEXT.get();
        return sessionUser == null ? null : sessionUser.getNickname();
    }

    /**
     * 清理线程本地变量，防止线程池复用导致的身份串用。
     */
    public static void clear() {
        CONTEXT.remove();
    }
}
