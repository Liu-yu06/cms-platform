package com.cms.common;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.Assert;
import org.junit.Test;

/**
 * 分页查询基类测试。
 *
 * @author cms-team
 */
public class PageQueryTest {

    @Test
    public void testDefaultPageNum() {
        PageQuery query = new PageQuery();
        Assert.assertEquals(Constants.DEFAULT_PAGE_NUM, query.safePageNum());
    }

    @Test
    public void testDefaultPageSize() {
        PageQuery query = new PageQuery();
        Assert.assertEquals(Constants.DEFAULT_PAGE_SIZE, query.safePageSize());
    }

    @Test
    public void testInvalidPageNumReset() {
        PageQuery query = new PageQuery();
        query.setPageNum(-3);
        Assert.assertEquals(1L, query.safePageNum());
    }

    @Test
    public void testPageSizeCapped() {
        PageQuery query = new PageQuery();
        query.setPageSize(5000);
        Assert.assertEquals(Constants.MAX_PAGE_SIZE, query.safePageSize());
    }

    @Test
    public void testToPage() {
        PageQuery query = new PageQuery();
        query.setPageNum(2);
        query.setPageSize(20);
        Page<Object> page = query.toPage();
        Assert.assertEquals(2L, page.getCurrent());
        Assert.assertEquals(20L, page.getSize());
    }

    @Test
    public void testIsAscending() {
        PageQuery query = new PageQuery();
        Assert.assertTrue(query.isAscending());
        query.setIsAsc("desc");
        Assert.assertFalse(query.isAscending());
    }

    @Test
    public void testGetterSetter() {
        PageQuery query = new PageQuery();
        query.setOrderByColumn("createTime");
        Assert.assertEquals("createTime", query.getOrderByColumn());
    }
}
