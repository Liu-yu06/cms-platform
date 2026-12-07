package com.cms.entity;

import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 实体访问器测试。
 * <p>
 * 验证客户与跟进记录实体的字段读写与基类审计字段共存。
 *
 * @author cms-customer-domain
 */
public class EntityBeanTest {

    @Test
    public void testCustomerEntity() {
        Customer customer = new Customer();
        customer.setId(1L);
        customer.setCustomerName("北辰科技");
        customer.setCustomerCode("KH20260001");
        customer.setPhone("13910000001");
        customer.setLevel(5);
        customer.setStatus(3);
        customer.setOwnerUserId(4L);
        customer.setDealAmount(new BigDecimal("286000.00"));
        customer.setDealTime(new Date());
        Assert.assertEquals(Long.valueOf(1L), customer.getId());
        Assert.assertEquals("KH20260001", customer.getCustomerCode());
        Assert.assertEquals(Integer.valueOf(5), customer.getLevel());
        Assert.assertEquals(Integer.valueOf(3), customer.getStatus());
        Assert.assertNotNull(customer.getDealTime());
    }

    @Test
    public void testContactRecordEntity() {
        ContactRecord record = new ContactRecord();
        record.setId(1L);
        record.setCustomerId(1L);
        record.setContactType(3);
        record.setContent("现场沟通");
        record.setResultStatus(1);
        record.setStatus(null);
        Assert.assertEquals(Long.valueOf(1L), record.getCustomerId());
        Assert.assertEquals(Integer.valueOf(3), record.getContactType());
        Assert.assertEquals(Integer.valueOf(1), record.getResultStatus());
    }

    @Test
    public void testContactRecordStatusShadow() {
        // 子类遮蔽字段与基类语义一致
        ContactRecord record = new ContactRecord();
        record.setStatus(0);
        Assert.assertEquals(Integer.valueOf(0), record.getStatus());
    }

    @Test
    public void testBaseEntityAuditFields() {
        Customer customer = new Customer();
        Date now = new Date();
        customer.setCreateTime(now);
        customer.setCreateBy(4L);
        customer.setDeleted(0);
        Assert.assertEquals(now, customer.getCreateTime());
        Assert.assertEquals(Long.valueOf(4L), customer.getCreateBy());
        Assert.assertEquals(Integer.valueOf(0), customer.getDeleted());
    }
}
