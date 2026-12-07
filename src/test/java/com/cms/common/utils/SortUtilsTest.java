package com.cms.common.utils;

import com.cms.common.BusinessException;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 排序白名单工具测试。
 *
 * @author cms-customer-domain
 */
public class SortUtilsTest {

    private Set<String> whitelist() {
        return new HashSet<>(Arrays.asList("createTime", "level", "dealTime"));
    }

    @Test
    public void testEmptySortReturnsEmpty() {
        Assert.assertTrue(SortUtils.resolve(null, null, whitelist()).isEmpty());
    }

    @Test
    public void testAllowedFieldAsc() {
        List<SortUtils.OrderItem> items = SortUtils.resolve("createTime", "asc", whitelist());
        Assert.assertEquals(1, items.size());
        Assert.assertEquals("createTime", items.get(0).getField());
        Assert.assertTrue(items.get(0).isAsc());
    }

    @Test
    public void testAllowedFieldDesc() {
        List<SortUtils.OrderItem> items = SortUtils.resolve("level", "desc", whitelist());
        Assert.assertFalse(items.get(0).isAsc());
    }

    @Test
    public void testIllegalFieldRejected() {
        try {
            SortUtils.resolve("password", "asc", whitelist());
            Assert.fail("应抛出非法排序异常");
        } catch (BusinessException e) {
            Assert.assertTrue(e.getMessage().contains("不在允许排序范围"));
        }
    }

    @Test
    public void testIllegalDirectionRejected() {
        try {
            SortUtils.resolve("createTime", "sideways", whitelist());
            Assert.fail("应抛出排序方向异常");
        } catch (BusinessException e) {
            Assert.assertNotNull(e.getMessage());
        }
    }

    @Test
    public void testInjectionFieldRejected() {
        try {
            SortUtils.resolve("createTime; DROP TABLE x", "asc", whitelist());
            Assert.fail("应抛出非法字符异常");
        } catch (BusinessException e) {
            Assert.assertNotNull(e.getMessage());
        }
    }
}
