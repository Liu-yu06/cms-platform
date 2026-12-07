package com.cms.util;

import com.cms.common.BusinessException;
import com.cms.common.utils.PageUtils;
import com.cms.common.utils.SortUtils;
import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 分页与排序安全工具纯逻辑测试。
 *
 * @author cms-auth
 */
public class PageSortUtilsTest {

    @Test
    public void testNormalizePageNum() {
        Assert.assertEquals(1L, PageUtils.normalizePageNum(null));
        Assert.assertEquals(1L, PageUtils.normalizePageNum(0L));
        Assert.assertEquals(5L, PageUtils.normalizePageNum(5L));
    }

    @Test
    public void testNormalizePageSizeMaxCap() {
        Assert.assertEquals(10L, PageUtils.normalizePageSize(null));
        Assert.assertEquals(100L, PageUtils.normalizePageSize(500L));
        Assert.assertEquals(20L, PageUtils.normalizePageSize(20L));
    }

    @Test
    public void testBuildPage() {
        Assert.assertEquals(3L, PageUtils.buildPage(3L, 50L).getCurrent());
        Assert.assertEquals(50L, PageUtils.buildPage(3L, 50L).getSize());
    }

    @Test
    public void testResolveSortWhitelist() {
        Set<String> whitelist = new HashSet<>(Arrays.asList("createTime", "username"));
        List<SortUtils.OrderItem> items = SortUtils.resolve("createTime,username", "desc,asc", whitelist);
        Assert.assertEquals(2, items.size());
        Assert.assertEquals("createTime", items.get(0).getField());
        Assert.assertFalse(items.get(0).isAsc());
        Assert.assertTrue(items.get(1).isAsc());
    }

    @Test
    public void testResolveSortIllegalFieldThrows() {
        Set<String> whitelist = new HashSet<>(Arrays.asList("createTime"));
        try {
            SortUtils.resolve("password", "asc", whitelist);
            Assert.fail("应抛出非法排序字段异常");
        } catch (BusinessException e) {
            Assert.assertTrue(e.getCode() > 0);
        }
    }

    @Test
    public void testResolveSortIllegalDirectionThrows() {
        Set<String> whitelist = new HashSet<>(Arrays.asList("createTime"));
        try {
            SortUtils.resolve("createTime", "sideways", whitelist);
            Assert.fail("应抛出排序方向非法异常");
        } catch (BusinessException e) {
            Assert.assertNotNull(e.getMessage());
        }
    }

    @Test
    public void testResolveBlankSort() {
        Set<String> whitelist = new HashSet<>(Arrays.asList("createTime"));
        Assert.assertTrue(SortUtils.resolve("", null, whitelist).isEmpty());
    }
}
