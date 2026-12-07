package com.cms.util;

import com.cms.common.utils.StringUtils;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * 字符串工具纯逻辑测试。
 *
 * @author cms-auth
 */
public class StringUtilsTest {

    @Test
    public void testIsBlank() {
        Assert.assertTrue(StringUtils.isBlank(null));
        Assert.assertTrue(StringUtils.isBlank(""));
        Assert.assertTrue(StringUtils.isBlank("   "));
        Assert.assertFalse(StringUtils.isBlank("abc"));
    }

    @Test
    public void testIsNotBlank() {
        Assert.assertTrue(StringUtils.isNotBlank("x"));
        Assert.assertFalse(StringUtils.isNotBlank("  "));
    }

    @Test
    public void testCamelToUnderline() {
        Assert.assertEquals("user_name", StringUtils.camelToUnderline("userName"));
        Assert.assertEquals("create_time", StringUtils.camelToUnderline("createTime"));
    }

    @Test
    public void testUnderlineToCamel() {
        Assert.assertEquals("userName", StringUtils.underlineToCamel("user_name"));
    }

    @Test
    public void testSplit() {
        List<String> parts = StringUtils.split("a,b,,c", ',');
        Assert.assertEquals(3, parts.size());
        Assert.assertEquals("a", parts.get(0));
        Assert.assertEquals("c", parts.get(2));
    }

    @Test
    public void testContainsAny() {
        Assert.assertTrue(StringUtils.containsAny("system:user:add", "system:user:list", "add"));
        Assert.assertFalse(StringUtils.containsAny("abc", "xyz"));
    }
}
