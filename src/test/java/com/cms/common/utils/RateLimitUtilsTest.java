package com.cms.common.utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

/**
 * 固定时间窗限流工具测试。
 *
 * @author cms-team
 */
public class RateLimitUtilsTest {

    @After
    public void tearDown() {
        RateLimitUtils.clear();
    }

    @Test
    public void testAllowWithinThreshold() {
        String key = "k-allow";
        for (int i = 0; i < 5; i++) {
            Assert.assertTrue(RateLimitUtils.tryAcquire(key, 60, 5));
        }
    }

    @Test
    public void testRejectWhenExceedThreshold() {
        String key = "k-exceed";
        for (int i = 0; i < 3; i++) {
            Assert.assertTrue(RateLimitUtils.tryAcquire(key, 60, 3));
        }
        Assert.assertFalse(RateLimitUtils.tryAcquire(key, 60, 3));
    }

    @Test
    public void testWindowResetAfterExpiry() throws InterruptedException {
        String key = "k-reset";
        Assert.assertTrue(RateLimitUtils.tryAcquire(key, 1, 1));
        Assert.assertFalse(RateLimitUtils.tryAcquire(key, 1, 1));
        Thread.sleep(1100);
        Assert.assertTrue(RateLimitUtils.tryAcquire(key, 1, 1));
    }

    @Test
    public void testDifferentKeysIndependent() {
        Assert.assertTrue(RateLimitUtils.tryAcquire("a", 60, 1));
        Assert.assertFalse(RateLimitUtils.tryAcquire("a", 60, 1));
        Assert.assertTrue(RateLimitUtils.tryAcquire("b", 60, 1));
    }

    @Test
    public void testCurrentCountTracked() {
        String key = "k-count";
        RateLimitUtils.tryAcquire(key, 60, 10);
        RateLimitUtils.tryAcquire(key, 60, 10);
        Assert.assertEquals(2, RateLimitUtils.currentCount(key));
    }

    @Test
    public void testInvalidParamsNotLimited() {
        Assert.assertTrue(RateLimitUtils.tryAcquire(null, 60, 10));
        Assert.assertTrue(RateLimitUtils.tryAcquire("k", 0, 10));
        Assert.assertTrue(RateLimitUtils.tryAcquire("k", 60, 0));
    }

    @Test
    public void testRemoveClearsState() {
        String key = "k-remove";
        RateLimitUtils.tryAcquire(key, 60, 1);
        RateLimitUtils.remove(key);
        Assert.assertEquals(0, RateLimitUtils.currentCount(key));
    }
}
