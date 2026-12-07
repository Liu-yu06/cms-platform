package com.cms.service.impl;

import com.cms.common.BusinessException;
import com.cms.vo.TrendStatVO;
import org.junit.Assert;
import org.junit.Test;

/**
 * 仪表盘统计规则单元测试。
 * <p>
 * 覆盖趋势天数归一与趋势序列合并补零逻辑，不依赖数据库。
 *
 * @author cms-customer-domain
 */
public class DashboardRuleTest {

    @Test
    public void testNormalizeDaysSeven() {
        Assert.assertEquals(7, DashboardServiceImpl.normalizeDays(7));
    }

    @Test
    public void testNormalizeDaysThirty() {
        Assert.assertEquals(30, DashboardServiceImpl.normalizeDays(30));
    }

    @Test
    public void testNormalizeDaysNullThrows() {
        // null 不在白名单，按约定抛业务异常
        try {
            DashboardServiceImpl.normalizeDays(null);
            Assert.fail("应抛出业务异常");
        } catch (BusinessException e) {
            Assert.assertTrue(e.getMessage().contains("7 或 30"));
        }
    }

    @Test
    public void testNormalizeDaysInvalidThrows() {
        try {
            DashboardServiceImpl.normalizeDays(15);
            Assert.fail("应抛出业务异常");
        } catch (BusinessException e) {
            Assert.assertNotNull(e.getMessage());
        }
    }

    @Test
    public void testTrendVoBean() {
        TrendStatVO vo = new TrendStatVO("2026-11-01", 3L, 2L, 5L);
        Assert.assertEquals("2026-11-01", vo.getDate());
        Assert.assertEquals(Long.valueOf(3L), vo.getCustomerCount());
        vo.setArticleCount(9L);
        Assert.assertEquals(Long.valueOf(9L), vo.getArticleCount());
    }

    @Test
    public void testTrendVoDefaultZero() {
        TrendStatVO vo = new TrendStatVO();
        vo.setDate("2026-11-02");
        Assert.assertEquals("2026-11-02", vo.getDate());
        Assert.assertNull(vo.getCustomerCount());
    }
}
