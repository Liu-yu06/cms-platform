package com.cms.service.impl;

import com.cms.common.BusinessException;
import com.cms.common.enums.CustomerLevelEnum;
import com.cms.common.enums.CustomerSourceEnum;
import org.junit.Assert;
import org.junit.Test;

/**
 * 客户状态机纯规则测试。
 *
 * @author cms-customer-domain
 */
public class CustomerFlowRuleTest {

    @Test
    public void testNullTransition() {
        Assert.assertFalse(CustomerFlowRule.canTransition(null, 1));
        Assert.assertFalse(CustomerFlowRule.canTransition(1, null));
    }

    @Test
    public void testAllToLost() {
        Assert.assertTrue(CustomerFlowRule.canTransition(1, 4));
        Assert.assertTrue(CustomerFlowRule.canTransition(2, 4));
        Assert.assertTrue(CustomerFlowRule.canTransition(3, 4));
        Assert.assertTrue(CustomerFlowRule.canTransition(4, 4));
    }

    @Test
    public void testForwardEdges() {
        Assert.assertTrue(CustomerFlowRule.canTransition(1, 2));
        Assert.assertTrue(CustomerFlowRule.canTransition(2, 3));
    }

    @Test
    public void testIllegalEdges() {
        Assert.assertFalse(CustomerFlowRule.canTransition(1, 3));
        Assert.assertFalse(CustomerFlowRule.canTransition(3, 2));
        Assert.assertFalse(CustomerFlowRule.canTransition(4, 1));
        Assert.assertFalse(CustomerFlowRule.canTransition(4, 2));
    }

    @Test
    public void testDescribeStatus() {
        Assert.assertEquals("潜在客户", CustomerFlowRule.describeStatus(1));
        Assert.assertEquals("成交客户", CustomerFlowRule.describeStatus(3));
        Assert.assertEquals("9", CustomerFlowRule.describeStatus(9));
    }

    @Test
    public void testValidateLevelOk() {
        CustomerFlowRule.validateLevel(1);
        CustomerFlowRule.validateLevel(5);
    }

    @Test
    public void testValidateLevelBad() {
        try {
            CustomerFlowRule.validateLevel(9);
            Assert.fail("应抛出业务异常");
        } catch (BusinessException e) {
            Assert.assertTrue(e.getMessage().contains("客户等级"));
        }
    }

    @Test
    public void testValidateLevelNullOk() {
        // 入参为空时不校验
        CustomerFlowRule.validateLevel(null);
    }

    @Test
    public void testValidateSourceBad() {
        try {
            CustomerFlowRule.validateSource(99);
            Assert.fail("应抛出业务异常");
        } catch (BusinessException e) {
            Assert.assertTrue(e.getMessage().contains("客户来源"));
        }
    }

    @Test
    public void testEnumLabels() {
        Assert.assertEquals("钻石客户", CustomerLevelEnum.DIAMOND.getLabel());
        Assert.assertEquals("展会渠道", CustomerSourceEnum.EXHIBITION.getLabel());
    }
}
