package com.cms.common.utils;

import org.junit.After;
import org.junit.Assert;
import org.junit.Test;

/**
 * 防重复提交工具测试。
 *
 * @author cms-team
 */
public class RepeatSubmitUtilsTest {

    @After
    public void tearDown() {
        RepeatSubmitUtils.clear();
    }

    @Test
    public void testFirstRequestNotRepeat() {
        boolean repeat = RepeatSubmitUtils.isRepeat(
                "u1", "/api/articles", "{\"id\":1}", 1000);
        Assert.assertFalse(repeat);
    }

    @Test
    public void testImmediateSecondIsRepeat() {
        RepeatSubmitUtils.isRepeat("u1", "/api/articles", "{}", 5000);
        Assert.assertTrue(RepeatSubmitUtils.isRepeat(
                "u1", "/api/articles", "{}", 5000));
    }

    @Test
    public void testDifferentPayloadNotRepeat() {
        RepeatSubmitUtils.isRepeat("u1", "/api/articles", "a", 5000);
        Assert.assertFalse(RepeatSubmitUtils.isRepeat(
                "u1", "/api/articles", "b", 5000));
    }

    @Test
    public void testDifferentUserNotRepeat() {
        RepeatSubmitUtils.isRepeat("u1", "/api/articles", "{}", 5000);
        Assert.assertFalse(RepeatSubmitUtils.isRepeat(
                "u2", "/api/articles", "{}", 5000));
    }

    @Test
    public void testDifferentUriNotRepeat() {
        RepeatSubmitUtils.isRepeat("u1", "/api/articles", "{}", 5000);
        Assert.assertFalse(RepeatSubmitUtils.isRepeat(
                "u1", "/api/customers", "{}", 5000));
    }

    @Test
    public void testRepeatExpiresAfterInterval() throws InterruptedException {
        RepeatSubmitUtils.isRepeat("u1", "/api/articles", "{}", 600);
        Thread.sleep(700);
        Assert.assertFalse(RepeatSubmitUtils.isRepeat(
                "u1", "/api/articles", "{}", 600));
    }

    @Test
    public void testBuildKeyStableAndDistinct() {
        String key1 = RepeatSubmitUtils.buildKey("u1", "/a", "x");
        String key2 = RepeatSubmitUtils.buildKey("u1", "/a", "x");
        Assert.assertEquals(key1, key2);
        String key3 = RepeatSubmitUtils.buildKey("u1", "/a", "y");
        Assert.assertNotEquals(key1, key3);
    }

    @Test
    public void testNullPayloadHandled() {
        Assert.assertFalse(RepeatSubmitUtils.isRepeat(
                "u1", "/a", null, 1000));
    }
}
