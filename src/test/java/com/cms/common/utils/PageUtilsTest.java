package com.cms.common.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.Assert;
import org.junit.Test;

/**
 * 分页归一化工具测试。
 *
 * @author cms-customer-domain
 */
public class PageUtilsTest {

    @Test
    public void testNormalizeNullPageNum() {
        Assert.assertEquals(1L, PageUtils.normalizePageNum(null));
    }

    @Test
    public void testNormalizeNegativePageNum() {
        Assert.assertEquals(1L, PageUtils.normalizePageNum(-3L));
    }

    @Test
    public void testNormalizePageSizeCap() {
        Assert.assertEquals(100L, PageUtils.normalizePageSize(500L));
    }

    @Test
    public void testBuildPage() {
        Page<Object> page = PageUtils.buildPage(2L, 20L);
        Assert.assertEquals(2L, page.getCurrent());
        Assert.assertEquals(20L, page.getSize());
    }
}
