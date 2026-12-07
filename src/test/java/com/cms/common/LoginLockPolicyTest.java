package com.cms.common;

import org.junit.Assert;
import org.junit.Test;

import java.util.Date;

/**
 * 登录失败锁定策略单元测试。
 *
 * @author cms-auth
 */
public class LoginLockPolicyTest {

    /** 毫秒与分钟的换算 */
    private static final long MINUTE_MILLIS = 60 * 1000L;

    @Test
    public void failCountIncreasesFromPrevious() {
        Assert.assertEquals(1, LoginLockPolicy.nextFailCount(null));
        Assert.assertEquals(1, LoginLockPolicy.nextFailCount(0));
        Assert.assertEquals(6, LoginLockPolicy.nextFailCount(5));
    }

    @Test
    public void negativePreviousCountIsTreatedAsZero() {
        Assert.assertEquals(1, LoginLockPolicy.nextFailCount(-3));
    }

    @Test
    public void lockTriggersExactlyAtThreshold() {
        Assert.assertFalse(LoginLockPolicy.shouldLock(0));
        Assert.assertFalse(LoginLockPolicy.shouldLock(LoginLockPolicy.MAX_FAIL_COUNT - 1));
        Assert.assertTrue(LoginLockPolicy.shouldLock(LoginLockPolicy.MAX_FAIL_COUNT));
        Assert.assertTrue(LoginLockPolicy.shouldLock(LoginLockPolicy.MAX_FAIL_COUNT + 3));
    }

    @Test
    public void lockDeadlineIsFifteenMinutesLater() {
        Date now = new Date(1700000000000L);
        Date deadline = LoginLockPolicy.lockDeadline(now);
        Assert.assertEquals(now.getTime() + 15 * MINUTE_MILLIS, deadline.getTime());
    }

    @Test
    public void lockStateDependsOnDeadline() {
        Date now = new Date();
        Assert.assertFalse(LoginLockPolicy.isLocked(null, now));
        Assert.assertFalse(LoginLockPolicy.isLocked(new Date(now.getTime() - 1000L), now));
        Assert.assertTrue(LoginLockPolicy.isLocked(new Date(now.getTime() + 1000L), now));
        Assert.assertFalse(LoginLockPolicy.isLocked(new Date(now.getTime() + 1000L), null));
    }

    @Test
    public void remainingMinutesRoundsUpToOneWhenAlmostExpired() {
        Date now = new Date();
        Date deadline = new Date(now.getTime() + 1000L);
        Assert.assertEquals(1, LoginLockPolicy.remainingMinutes(deadline, now));
        Assert.assertEquals(0, LoginLockPolicy.remainingMinutes(new Date(now.getTime() - 1000L), now));
        Assert.assertEquals(0, LoginLockPolicy.remainingMinutes(null, now));
    }

    @Test
    public void remainingMinutesCoversFullLockWindow() {
        Date now = new Date();
        Date deadline = LoginLockPolicy.lockDeadline(now);
        Assert.assertEquals(LoginLockPolicy.LOCK_MINUTES,
                LoginLockPolicy.remainingMinutes(deadline, now));
    }
}
