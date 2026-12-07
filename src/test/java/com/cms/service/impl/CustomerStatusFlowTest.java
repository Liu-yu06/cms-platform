package com.cms.service.impl;

import com.cms.common.enums.CustomerLevelEnum;
import com.cms.common.enums.CustomerSourceEnum;
import com.cms.common.enums.CustomerStatusEnum;
import org.junit.Assert;
import org.junit.Test;

/**
 * 客户状态流转规则单元测试。
 * <p>
 * 纯逻辑测试，不依赖 Spring 容器与数据库：
 * 合法边 1→2、2→3，任意状态→4 流失；非法跳级与回流一律拒绝。
 *
 * @author cms-customer-domain
 */
public class CustomerStatusFlowTest {

    @Test
    public void testPotentialToIntentionAllowed() {
        Assert.assertTrue(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.POTENTIAL.getCode(),
                CustomerStatusEnum.INTENTION.getCode()));
    }

    @Test
    public void testIntentionToDealAllowed() {
        Assert.assertTrue(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.INTENTION.getCode(),
                CustomerStatusEnum.DEAL.getCode()));
    }

    @Test
    public void testPotentialToDealDirectJumpRejected() {
        // 潜在直接到成交属于跳级，非法
        Assert.assertFalse(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.POTENTIAL.getCode(),
                CustomerStatusEnum.DEAL.getCode()));
    }

    @Test
    public void testPotentialToLostAllowed() {
        // 任意状态可标记流失
        Assert.assertTrue(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.POTENTIAL.getCode(),
                CustomerStatusEnum.LOST.getCode()));
    }

    @Test
    public void testIntentionToLostAllowed() {
        Assert.assertTrue(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.INTENTION.getCode(),
                CustomerStatusEnum.LOST.getCode()));
    }

    @Test
    public void testDealToLostAllowed() {
        Assert.assertTrue(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.DEAL.getCode(),
                CustomerStatusEnum.LOST.getCode()));
    }

    @Test
    public void testLostToPotentialRejected() {
        // 流失后不允许回流到潜在
        Assert.assertFalse(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.LOST.getCode(),
                CustomerStatusEnum.POTENTIAL.getCode()));
    }

    @Test
    public void testLostToIntentionRejected() {
        Assert.assertFalse(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.LOST.getCode(),
                CustomerStatusEnum.INTENTION.getCode()));
    }

    @Test
    public void testDealBackToIntentionRejected() {
        // 成交不允许回退到意向
        Assert.assertFalse(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.DEAL.getCode(),
                CustomerStatusEnum.INTENTION.getCode()));
    }

    @Test
    public void testIntentionBackToPotentialRejected() {
        Assert.assertFalse(CustomerServiceImpl.canTransition(
                CustomerStatusEnum.INTENTION.getCode(),
                CustomerStatusEnum.POTENTIAL.getCode()));
    }

    @Test
    public void testUnknownFromCodeRejected() {
        // 非法状态码不在流转表内，且目标不是流失，应拒绝
        Assert.assertFalse(CustomerServiceImpl.canTransition(9, 2));
    }

    @Test
    public void testUnknownToCodeRejected() {
        Assert.assertFalse(CustomerServiceImpl.canTransition(1, 9));
    }

    @Test
    public void testLevelEnumValidation() {
        Assert.assertTrue(CustomerLevelEnum.isValidCode(1));
        Assert.assertTrue(CustomerLevelEnum.isValidCode(5));
        Assert.assertFalse(CustomerLevelEnum.isValidCode(0));
        Assert.assertFalse(CustomerLevelEnum.isValidCode(6));
        Assert.assertNull(CustomerLevelEnum.fromCode(null));
    }

    @Test
    public void testSourceEnumValidation() {
        Assert.assertTrue(CustomerSourceEnum.isValidCode(7));
        Assert.assertFalse(CustomerSourceEnum.isValidCode(8));
        Assert.assertEquals("展会渠道", CustomerSourceEnum.fromCode(6).getLabel());
    }
}
