package com.cms.common.utils;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * {@link StringUtils} 字符串工具单元测试。
 * <p>
 * 覆盖空值判断、空白处理、驼峰与下划线互转、大小写转换、切分、填充与
 * 包含判断等常用能力。
 *
 * @author cms-common
 */
public class StringUtilsTest {

    @Test
    public void testIsEmpty() {
        Assert.assertTrue(StringUtils.isEmpty(null));
        Assert.assertTrue(StringUtils.isEmpty(""));
        Assert.assertFalse(StringUtils.isEmpty("a"));
    }

    @Test
    public void testIsNotEmpty() {
        Assert.assertTrue(StringUtils.isNotEmpty("x"));
        Assert.assertFalse(StringUtils.isNotEmpty(null));
    }

    @Test
    public void testIsBlank() {
        Assert.assertTrue(StringUtils.isBlank(null));
        Assert.assertTrue(StringUtils.isBlank("   "));
        Assert.assertFalse(StringUtils.isBlank(" a "));
    }

    @Test
    public void testIsNotBlank() {
        Assert.assertTrue(StringUtils.isNotBlank("a"));
        Assert.assertFalse(StringUtils.isNotBlank("  "));
    }

    @Test
    public void testDefaultIfBlank() {
        Assert.assertEquals("默认", StringUtils.defaultIfBlank("  ", "默认"));
        Assert.assertEquals("值", StringUtils.defaultIfBlank(" 值 ", "默认"));
    }

    @Test
    public void testCamelToUnderline() {
        Assert.assertEquals("article_title", StringUtils.camelToUnderline("articleTitle"));
        Assert.assertEquals("id", StringUtils.camelToUnderline("id"));
    }

    @Test
    public void testUnderlineToCamel() {
        Assert.assertEquals("articleTitle", StringUtils.underlineToCamel("article_title"));
    }

    @Test
    public void testCapitalize() {
        Assert.assertEquals("Hello", StringUtils.capitalize("hello"));
    }

    @Test
    public void testUncapitalize() {
        Assert.assertEquals("hello", StringUtils.uncapitalize("Hello"));
    }

    @Test
    public void testSplitIgnoresEmptySegments() {
        List<String> parts = StringUtils.split("a,,b", ',');
        Assert.assertEquals(2, parts.size());
        Assert.assertEquals("a", parts.get(0));
        Assert.assertEquals("b", parts.get(1));
    }

    @Test
    public void testPadLeft() {
        Assert.assertEquals("007", StringUtils.padLeft("7", 3, '0'));
    }

    @Test
    public void testContainsAny() {
        Assert.assertTrue(StringUtils.containsAny("hello world", "world", "xyz"));
        Assert.assertFalse(StringUtils.containsAny("hello", "a", "b"));
    }
}
