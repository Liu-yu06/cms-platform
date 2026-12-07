package com.cms.common.utils;

import org.junit.Assert;
import org.junit.Test;

/**
 * 数字工具测试。
 *
 * @author cms-team
 */
public class NumberUtilsTest {

    @Test
    public void testToInt() {
        Assert.assertEquals(12, NumberUtils.toInt("12"));
        Assert.assertEquals(0, NumberUtils.toInt(null));
        Assert.assertEquals(5, NumberUtils.toInt("abc", 5));
        Assert.assertEquals(7, NumberUtils.toInt(7));
    }

    @Test
    public void testToLong() {
        Assert.assertEquals(100L, NumberUtils.toLong("100"));
        Assert.assertEquals(9L, NumberUtils.toLong("x", 9L));
    }

    @Test
    public void testToDouble() {
        Assert.assertEquals(3.14, NumberUtils.toDouble("3.14", 0), 0.0001);
        Assert.assertEquals(1.0, NumberUtils.toDouble(null, 1.0), 0.0001);
    }

    @Test
    public void testToFloat() {
        Assert.assertEquals(2.5f, NumberUtils.toFloat("2.5", 0f), 0.0001);
    }

    @Test
    public void testIsNumber() {
        Assert.assertTrue(NumberUtils.isNumber("123"));
        Assert.assertTrue(NumberUtils.isNumber(" 4.5 "));
        Assert.assertFalse(NumberUtils.isNumber("abc"));
        Assert.assertFalse(NumberUtils.isNumber(""));
    }

    @Test
    public void testBetween() {
        Assert.assertTrue(NumberUtils.between(5, 1, 10));
        Assert.assertFalse(NumberUtils.between(11, 1, 10));
    }

    @Test
    public void testDefaultIfNull() {
        Assert.assertEquals(3L, NumberUtils.defaultIfNull(null, 3L));
        Assert.assertEquals(8L, NumberUtils.defaultIfNull(8L, 3L));
    }

    @Test
    public void testMaxMin() {
        Assert.assertEquals(9L, NumberUtils.max(9L, 2L));
        Assert.assertEquals(2L, NumberUtils.min(9L, 2L));
    }

    @Test
    public void testAbs() {
        Assert.assertEquals(6L, NumberUtils.abs(-6L));
        Assert.assertEquals(6L, NumberUtils.abs(6L));
    }

    @Test
    public void testToIntTrimsWhitespace() {
        Assert.assertEquals(42, NumberUtils.toInt("  42  "));
    }

    @Test
    public void testToLongNullReturnsZero() {
        Assert.assertEquals(0L, NumberUtils.toLong(null));
    }

    @Test
    public void testToDoubleInvalidReturnsDefault() {
        Assert.assertEquals(2.0, NumberUtils.toDouble("bad", 2.0), 0.0001);
    }

    @Test
    public void testToFloatInvalidReturnsDefault() {
        Assert.assertEquals(1.5f, NumberUtils.toFloat("n/a", 1.5f), 0.0001);
    }

    @Test
    public void testIsNumberNull() {
        Assert.assertFalse(NumberUtils.isNumber(null));
    }

    @Test
    public void testBetweenBoundaryInclusive() {
        Assert.assertTrue(NumberUtils.between(1, 1, 10));
        Assert.assertTrue(NumberUtils.between(10, 1, 10));
    }

    @Test
    public void testAbsZero() {
        Assert.assertEquals(0L, NumberUtils.abs(0L));
    }
}
