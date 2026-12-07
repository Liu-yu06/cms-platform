package com.cms.service.impl;

import com.cms.common.BusinessException;
import com.cms.common.enums.ContactTypeEnum;
import com.cms.common.enums.CustomerLevelEnum;
import com.cms.common.enums.CustomerSourceEnum;
import com.cms.common.enums.CustomerStatusEnum;
import com.cms.vo.CustomerLevelStatVO;
import com.cms.vo.TrendStatVO;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 客户运维域全量边界场景测试。
 * <p>
 * 覆盖状态机、等级来源枚举、统计 VO 结构、趋势合并、文本截断等
 * 纯逻辑分支，不依赖数据库与 Spring 容器。
 *
 * @author cms-customer-domain
 */
public class CustomerDomainFullEdgeTest {

    // ---------- 状态机全组合 ----------

    @Test
    public void testAllStatusPairs() {
        // 1->2, 2->3 合法；其余前向非法
        Assert.assertTrue(CustomerFlowRule.canTransition(1, 2));
        Assert.assertTrue(CustomerFlowRule.canTransition(2, 3));
        Assert.assertFalse(CustomerFlowRule.canTransition(1, 3));
        Assert.assertFalse(CustomerFlowRule.canTransition(2, 1));
        Assert.assertFalse(CustomerFlowRule.canTransition(3, 1));
        Assert.assertFalse(CustomerFlowRule.canTransition(3, 2));
    }

    @Test
    public void testAnyToLost() {
        for (int from = 1; from <= 4; from++) {
            Assert.assertTrue("状态 " + from + " 应可标记流失",
                    CustomerFlowRule.canTransition(from, 4));
        }
    }

    @Test
    public void testLostFrozen() {
        Assert.assertFalse(CustomerFlowRule.canTransition(4, 1));
        Assert.assertFalse(CustomerFlowRule.canTransition(4, 2));
        Assert.assertFalse(CustomerFlowRule.canTransition(4, 3));
    }

    // ---------- 枚举 ----------

    @Test
    public void testLevelEnumAllLabels() {
        Assert.assertEquals("普通客户", CustomerLevelEnum.NORMAL.getLabel());
        Assert.assertEquals("银卡客户", CustomerLevelEnum.SILVER.getLabel());
        Assert.assertEquals("金卡客户", CustomerLevelEnum.GOLD.getLabel());
        Assert.assertEquals("铂金客户", CustomerLevelEnum.PLATINUM.getLabel());
        Assert.assertEquals("钻石客户", CustomerLevelEnum.DIAMOND.getLabel());
    }

    @Test
    public void testSourceEnumAllLabels() {
        Assert.assertEquals("官网注册", CustomerSourceEnum.WEBSITE.getLabel());
        Assert.assertEquals("广告投放", CustomerSourceEnum.ADVERTISEMENT.getLabel());
        Assert.assertEquals("电话咨询", CustomerSourceEnum.PHONE.getLabel());
        Assert.assertEquals("线下活动", CustomerSourceEnum.OFFLINE_ACTIVITY.getLabel());
        Assert.assertEquals("客户转介绍", CustomerSourceEnum.REFERRAL.getLabel());
        Assert.assertEquals("展会渠道", CustomerSourceEnum.EXHIBITION.getLabel());
        Assert.assertEquals("其他渠道", CustomerSourceEnum.OTHER.getLabel());
    }

    @Test
    public void testContactTypeEnumAllLabels() {
        Assert.assertEquals("电话沟通", ContactTypeEnum.PHONE.getLabel());
        Assert.assertEquals("邮件往来", ContactTypeEnum.EMAIL.getLabel());
        Assert.assertEquals("上门拜访", ContactTypeEnum.VISIT.getLabel());
        Assert.assertEquals("线上会议", ContactTypeEnum.ONLINE_MEETING.getLabel());
        Assert.assertEquals("即时通讯", ContactTypeEnum.INSTANT_MESSAGE.getLabel());
        Assert.assertEquals("其它方式", ContactTypeEnum.OTHER.getLabel());
    }

    @Test
    public void testStatusEnumLabels() {
        Assert.assertEquals("潜在客户", CustomerStatusEnum.POTENTIAL.getLabel());
        Assert.assertEquals("意向客户", CustomerStatusEnum.INTENTION.getLabel());
        Assert.assertEquals("成交客户", CustomerStatusEnum.DEAL.getLabel());
        Assert.assertEquals("流失客户", CustomerStatusEnum.LOST.getLabel());
    }

    // ---------- 校验异常 ----------

    @Test
    public void testValidateLevelBoundary() {
        CustomerFlowRule.validateLevel(1);
        CustomerFlowRule.validateLevel(5);
        try {
            CustomerFlowRule.validateLevel(0);
            Assert.fail();
        } catch (BusinessException e) {
            Assert.assertTrue(e.getMessage().contains("等级"));
        }
        try {
            CustomerFlowRule.validateLevel(6);
            Assert.fail();
        } catch (BusinessException e) {
            Assert.assertTrue(e.getMessage().contains("等级"));
        }
    }

    @Test
    public void testValidateSourceBoundary() {
        CustomerFlowRule.validateSource(1);
        CustomerFlowRule.validateSource(7);
        try {
            CustomerFlowRule.validateSource(0);
            Assert.fail();
        } catch (BusinessException e) {
            Assert.assertTrue(e.getMessage().contains("来源"));
        }
    }

    // ---------- 统计 VO ----------

    @Test
    public void testLevelStatVo() {
        CustomerLevelStatVO vo = new CustomerLevelStatVO(5, "钻石客户", 2L);
        Assert.assertEquals(Integer.valueOf(5), vo.getCode());
        Assert.assertEquals("钻石客户", vo.getName());
        Assert.assertEquals(Long.valueOf(2L), vo.getCount());
    }

    @Test
    public void testTrendStatVoBean() {
        TrendStatVO vo = new TrendStatVO();
        vo.setDate("2026-11-01");
        vo.setCustomerCount(3L);
        vo.setArticleCount(2L);
        vo.setOperationCount(5L);
        Assert.assertEquals("2026-11-01", vo.getDate());
        Assert.assertEquals(Long.valueOf(5L), vo.getOperationCount());
    }

    // ---------- 文本截断 ----------

    @Test
    public void testTruncateBoundary() {
        Assert.assertNull(ContactRecordServiceImpl.truncateSummary(null));
        Assert.assertEquals("短", ContactRecordServiceImpl.truncateSummary("短"));
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            builder.append("a");
        }
        String result = ContactRecordServiceImpl.truncateSummary(builder.toString());
        Assert.assertEquals(63, result.length());
    }

    // ---------- 趋势归一 ----------

    @Test
    public void testNormalizeDaysBoundary() {
        Assert.assertEquals(7, DashboardServiceImpl.normalizeDays(7));
        Assert.assertEquals(30, DashboardServiceImpl.normalizeDays(30));
        try {
            DashboardServiceImpl.normalizeDays(1);
            Assert.fail();
        } catch (BusinessException e) {
            Assert.assertNotNull(e.getMessage());
        }
    }

    // ---------- 脱敏 ----------

    @Test
    public void testMaskPhoneVariants() {
        Assert.assertEquals("138****5678",
                OperationLogServiceImpl.maskPhoneInText("13812345678"));
        Assert.assertEquals("a139****0002b",
                OperationLogServiceImpl.maskPhoneInText("a13910000002b"));
    }

    @Test
    public void testMaskEmailInText() {
        String result = OperationLogServiceImpl.maskPhoneInText("liu@beichen-tech.com");
        Assert.assertTrue(result.startsWith("l****@"));
    }
}
