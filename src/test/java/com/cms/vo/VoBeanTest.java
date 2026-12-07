package com.cms.vo;

import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;

/**
 * VO 视图对象 Bean 访问器测试。
 * <p>
 * 逐个字段断言 getter/setter 行为，防止后续重构破坏前端契约。
 *
 * @author cms-customer-domain
 */
public class VoBeanTest {

    @Test
    public void testCustomerVO() {
        CustomerVO vo = new CustomerVO();
        vo.setId(1L);
        vo.setCustomerName("北辰科技");
        vo.setCustomerCode("KH20260001");
        vo.setLevel(5);
        vo.setStatus(3);
        vo.setOwnerUserId(4L);
        vo.setDealAmount(new BigDecimal("286000.00"));
        Assert.assertEquals(Long.valueOf(1L), vo.getId());
        Assert.assertEquals("北辰科技", vo.getCustomerName());
        Assert.assertEquals(Integer.valueOf(5), vo.getLevel());
        Assert.assertEquals(Long.valueOf(4L), vo.getOwnerUserId());
        Assert.assertEquals(0, new BigDecimal("286000.00").compareTo(vo.getDealAmount()));
    }

    @Test
    public void testCustomerDetailVO() {
        CustomerDetailVO vo = new CustomerDetailVO();
        vo.setId(2L);
        vo.setContactPerson("陈总监");
        vo.setContactRecordCount(7L);
        vo.setRecentRecords(new ArrayList<>());
        Assert.assertEquals(Long.valueOf(2L), vo.getId());
        Assert.assertEquals("陈总监", vo.getContactPerson());
        Assert.assertEquals(Long.valueOf(7L), vo.getContactRecordCount());
        Assert.assertNotNull(vo.getRecentRecords());
    }

    @Test
    public void testCustomerOptionVO() {
        CustomerOptionVO vo = new CustomerOptionVO(1L, "北辰科技", "KH20260001", "成交客户");
        Assert.assertEquals(Long.valueOf(1L), vo.getId());
        Assert.assertEquals("KH20260001", vo.getCustomerCode());
        Assert.assertEquals("成交客户", vo.getStatusName());
    }

    @Test
    public void testCustomerStatsVO() {
        CustomerStatsVO vo = new CustomerStatsVO();
        vo.setTotalCount(12L);
        vo.setDealCount(5L);
        vo.setDealConversionRate(new BigDecimal("41.67"));
        vo.setLevelStats(new ArrayList<>());
        Assert.assertEquals(Long.valueOf(12L), vo.getTotalCount());
        Assert.assertEquals(0, new BigDecimal("41.67").compareTo(vo.getDealConversionRate()));
        Assert.assertNotNull(vo.getLevelStats());
    }

    @Test
    public void testContactRecordVO() {
        ContactRecordVO vo = new ContactRecordVO();
        vo.setId(1L);
        vo.setCustomerId(1L);
        vo.setContactType(3);
        vo.setContactTypeName("上门拜访");
        vo.setResultStatus(1);
        vo.setResultStatusName("有效");
        Assert.assertEquals(Integer.valueOf(3), vo.getContactType());
        Assert.assertEquals("上门拜访", vo.getContactTypeName());
        Assert.assertEquals("有效", vo.getResultStatusName());
    }

    @Test
    public void testContactRecordDetailVO() {
        ContactRecordDetailVO vo = new ContactRecordDetailVO();
        vo.setId(10L);
        vo.setContent("现场沟通续约需求");
        vo.setCreateTime(new Date());
        Assert.assertEquals(Long.valueOf(10L), vo.getId());
        Assert.assertNotNull(vo.getCreateTime());
    }

    @Test
    public void testOperationLogVO() {
        OperationLogVO vo = new OperationLogVO();
        vo.setId(1L);
        vo.setTitle("客户管理");
        vo.setBusinessType(1);
        vo.setBusinessTypeName("新增");
        vo.setStatus(0);
        vo.setStatusName("正常");
        vo.setCostTime(42L);
        Assert.assertEquals("客户管理", vo.getTitle());
        Assert.assertEquals("新增", vo.getBusinessTypeName());
        Assert.assertEquals("正常", vo.getStatusName());
        Assert.assertEquals(Long.valueOf(42L), vo.getCostTime());
    }

    @Test
    public void testDashboardSummaryVO() {
        DashboardSummaryVO vo = new DashboardSummaryVO();
        vo.setUserCount(5L);
        vo.setArticleCount(15L);
        vo.setCustomerCount(12L);
        vo.setPendingFollowUpCount(8L);
        Assert.assertEquals(Long.valueOf(5L), vo.getUserCount());
        Assert.assertEquals(Long.valueOf(15L), vo.getArticleCount());
        Assert.assertEquals(Long.valueOf(8L), vo.getPendingFollowUpCount());
    }

    @Test
    public void testArticleStatusStatVO() {
        ArticleStatusStatVO vo = new ArticleStatusStatVO(2, "已发布", 10L);
        Assert.assertEquals(Integer.valueOf(2), vo.getStatus());
        Assert.assertEquals("已发布", vo.getStatusLabel());
        Assert.assertEquals(Long.valueOf(10L), vo.getCount());
    }

    @Test
    public void testCategoryArticleStatVO() {
        CategoryArticleStatVO vo = new CategoryArticleStatVO();
        vo.setCategoryId(3L);
        vo.setCategoryName("后端开发");
        vo.setArticleCount(3L);
        Assert.assertEquals(Long.valueOf(3L), vo.getCategoryId());
        Assert.assertEquals("后端开发", vo.getCategoryName());
    }

    @Test
    public void testCustomerLevelStatVO() {
        CustomerLevelStatVO vo = new CustomerLevelStatVO(5, "钻石客户", 2L);
        Assert.assertEquals(Integer.valueOf(5), vo.getCode());
        Assert.assertEquals("钻石客户", vo.getName());
        Assert.assertEquals(Long.valueOf(2L), vo.getCount());
    }

    @Test
    public void testTrendStatVO() {
        TrendStatVO vo = new TrendStatVO("2026-11-01", 1L, 2L, 3L);
        Assert.assertEquals("2026-11-01", vo.getDate());
        Assert.assertEquals(Long.valueOf(1L), vo.getCustomerCount());
        Assert.assertEquals(Long.valueOf(3L), vo.getOperationCount());
    }

    @Test
    public void testDashboardRecentArticleVO() {
        DashboardRecentArticleVO vo = new DashboardRecentArticleVO();
        vo.setId(1L);
        vo.setTitle("Spring MVC 全注解整合实战详解");
        vo.setStatus(2);
        Assert.assertEquals("Spring MVC 全注解整合实战详解", vo.getTitle());
    }

    @Test
    public void testDashboardRecentLogVO() {
        DashboardRecentLogVO vo = new DashboardRecentLogVO();
        vo.setId(1L);
        vo.setOperUserName("admin");
        vo.setRequestMethod("POST");
        Assert.assertEquals("admin", vo.getOperUserName());
        Assert.assertEquals("POST", vo.getRequestMethod());
    }
}
