package com.cms.common;

import java.util.Date;

/**
 * 登录失败锁定策略（纯逻辑，不依赖任何框架，可独立单测）。
 * <p>
 * 规则：同一账号在解锁前连续密码错误达到 {@link #MAX_FAIL_COUNT} 次时，
 * 写入锁定截止时间，期间即使密码正确也拒绝登录；锁定到期或登录成功后清零。
 * 该机制用于延缓暴力破解，属于账号层的补充防线，不替代验证码与限流。
 *
 * @author cms-auth
 */
public final class LoginLockPolicy {

    /** 触发锁定的连续失败次数 */
    public static final int MAX_FAIL_COUNT = 5;

    /** 每次锁定的时长（分钟） */
    public static final int LOCK_MINUTES = 15;

    /** 毫秒与分钟的换算 */
    private static final long MINUTE_MILLIS = 60 * 1000L;

    private LoginLockPolicy() {
    }

    /**
     * 计算本次密码错误后的累计失败次数。
     *
     * @param previousFailCount 此前已累计的失败次数，null 视为 0
     * @return 新的累计失败次数
     */
    public static int nextFailCount(Integer previousFailCount) {
        int previous = previousFailCount == null || previousFailCount < 0 ? 0 : previousFailCount;
        return previous + 1;
    }

    /**
     * 判定给定的累计失败次数是否达到锁定阈值。
     *
     * @param failCount 累计失败次数
     * @return 达到或超过阈值返回 true
     */
    public static boolean shouldLock(int failCount) {
        return failCount >= MAX_FAIL_COUNT;
    }

    /**
     * 计算锁定截止时间。
     *
     * @param now 当前时间
     * @return 当前时间加上锁定时长的时刻
     */
    public static Date lockDeadline(Date now) {
        return new Date(now.getTime() + LOCK_MINUTES * MINUTE_MILLIS);
    }

    /**
     * 判定账号当前是否处于锁定期。
     *
     * @param lockTime 锁定截止时间，null 表示未锁定
     * @param now      当前时间
     * @return 锁定截止时间晚于当前时间返回 true
     */
    public static boolean isLocked(Date lockTime, Date now) {
        return lockTime != null && now != null && lockTime.after(now);
    }

    /**
     * 计算剩余锁定分钟数，向上取整且最小为 1。
     *
     * @param lockTime 锁定截止时间
     * @param now      当前时间
     * @return 剩余分钟数；未锁定返回 0
     */
    public static int remainingMinutes(Date lockTime, Date now) {
        if (!isLocked(lockTime, now)) {
            return 0;
        }
        long remainMillis = lockTime.getTime() - now.getTime();
        return (int) Math.max(1L, (remainMillis + MINUTE_MILLIS - 1) / MINUTE_MILLIS);
    }
}
