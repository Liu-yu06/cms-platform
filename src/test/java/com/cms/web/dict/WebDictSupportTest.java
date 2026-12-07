package com.cms.web.dict;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

/**
 * Web 字典支持工具单元测试。
 * <p>
 * 验证短名取字典、枚举转换、编码解析与缓存行为。
 *
 * @author cms-team
 */
public class WebDictSupportTest {

    @Before
    public void resetCache() {
        WebDictSupport.clearCache();
    }

    @Test
    public void testKnownDictReturnsOptions() {
        List<DictOption> options = WebDictSupport.options("userStatus");
        Assert.assertFalse(options.isEmpty());
    }

    @Test
    public void testUnknownDictReturnsEmpty() {
        Assert.assertTrue(WebDictSupport.options("notExists").isEmpty());
    }

    @Test
    public void testOptionContainsCodeAndLabel() {
        DictOption first = WebDictSupport.options("gender").get(0);
        Assert.assertNotNull(first.getCode());
        Assert.assertNotNull(first.getLabel());
    }

    @Test
    public void testLabelOfResolvesText() {
        String label = WebDictSupport.labelOf("userStatus", 1);
        Assert.assertEquals("正常", label);
    }

    @Test
    public void testLabelOfNullCode() {
        Assert.assertEquals("", WebDictSupport.labelOf("userStatus", null));
    }

    @Test
    public void testLabelOfUnknownCode() {
        Assert.assertEquals("", WebDictSupport.labelOf("userStatus", 999));
    }

    @Test
    public void testCacheReturnsSameInstance() {
        List<DictOption> first = WebDictSupport.options("gender");
        List<DictOption> second = WebDictSupport.options("gender");
        Assert.assertSame(first, second);
    }

    @Test
    public void testOptionsAreImmutable() {
        List<DictOption> options = WebDictSupport.options("gender");
        try {
            options.add(new DictOption(99, "x"));
            Assert.fail("不可变列表不应允许添加");
        } catch (UnsupportedOperationException expected) {
            Assert.assertTrue(true);
        }
    }

    @Test
    public void testAllRegisteredDictsConvertSuccessfully() {
        String[] names = {"userStatus", "gender", "articleStatus", "commentStatus",
                "customerLevel", "customerSource", "customerStatus", "contactType"};
        for (String name : names) {
            Assert.assertFalse(name + " 应能转换出选项",
                    WebDictSupport.options(name).isEmpty());
        }
    }
}
