package com.cms.dto;

import org.junit.Assert;
import org.junit.Test;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.Date;

/**
 * DTO 校验注解存在性测试。
 * <p>
 * 通过反射断言关键字段带 JSR-303 注解且中文提示语齐备，
 * 避免后续重构时误删校验注解。
 *
 * @author cms-customer-domain
 */
public class DtoValidationTest {

    @Test
    public void testCustomerCreateNameNotBlank() throws NoSuchFieldException {
        Field field = CustomerCreateDTO.class.getDeclaredField("customerName");
        NotBlank notBlank = field.getAnnotation(NotBlank.class);
        Assert.assertNotNull(notBlank);
        Assert.assertTrue(notBlank.message().contains("客户名称"));
    }

    @Test
    public void testCustomerCreateNameSize() throws NoSuchFieldException {
        Field field = CustomerCreateDTO.class.getDeclaredField("customerName");
        Size size = field.getAnnotation(Size.class);
        Assert.assertNotNull(size);
        Assert.assertEquals(100, size.max());
    }

    @Test
    public void testCustomerUpdateIdNotNull() throws NoSuchFieldException {
        Field field = CustomerUpdateDTO.class.getDeclaredField("id");
        NotNull notNull = field.getAnnotation(NotNull.class);
        Assert.assertNotNull(notNull);
    }

    @Test
    public void testAssignOwnerNotNull() throws NoSuchFieldException {
        Field field = CustomerAssignOwnerDTO.class.getDeclaredField("ownerUserId");
        NotNull notNull = field.getAnnotation(NotNull.class);
        Assert.assertNotNull(notNull);
    }

    @Test
    public void testBatchIdsNotEmpty() throws NoSuchFieldException {
        Field field = CustomerBatchDTO.class.getDeclaredField("ids");
        javax.validation.constraints.NotEmpty notEmpty =
                field.getAnnotation(javax.validation.constraints.NotEmpty.class);
        Assert.assertNotNull(notEmpty);
    }

    @Test
    public void testRecordCreateFields() throws NoSuchFieldException {
        Field customerId = ContactRecordCreateDTO.class.getDeclaredField("customerId");
        Assert.assertNotNull(customerId.getAnnotation(NotNull.class));
        Field content = ContactRecordCreateDTO.class.getDeclaredField("content");
        Assert.assertNotNull(content.getAnnotation(NotBlank.class));
    }

    @Test
    public void testStatusUpdateRange() throws NoSuchFieldException {
        Field field = CustomerStatusUpdateDTO.class.getDeclaredField("status");
        Assert.assertNotNull(field.getAnnotation(NotNull.class));
        javax.validation.constraints.Max max = field.getAnnotation(javax.validation.constraints.Max.class);
        Assert.assertEquals(4L, max.value());
    }

    @Test
    public void testLevelUpdateRange() throws NoSuchFieldException {
        Field field = CustomerLevelUpdateDTO.class.getDeclaredField("level");
        Assert.assertNotNull(field.getAnnotation(NotNull.class));
        javax.validation.constraints.Min min = field.getAnnotation(javax.validation.constraints.Min.class);
        Assert.assertEquals(1L, min.value());
    }

    @Test
    public void testDtoBeanSetters() {
        CustomerCreateDTO dto = new CustomerCreateDTO();
        dto.setCustomerName("北辰科技");
        dto.setLevel(5);
        dto.setSource(1);
        dto.setOwnerUserId(4L);
        Assert.assertEquals("北辰科技", dto.getCustomerName());
        Assert.assertEquals(Integer.valueOf(5), dto.getLevel());
        Assert.assertEquals(Integer.valueOf(1), dto.getSource());
        Assert.assertEquals(Long.valueOf(4L), dto.getOwnerUserId());
    }

    @Test
    public void testStatusDtoBean() {
        CustomerStatusUpdateDTO dto = new CustomerStatusUpdateDTO();
        dto.setStatus(3);
        dto.setDealAmount(new BigDecimal("10000.00"));
        dto.setChangeRemark("签约成交");
        Assert.assertEquals(Integer.valueOf(3), dto.getStatus());
        Assert.assertEquals(0, new BigDecimal("10000.00").compareTo(dto.getDealAmount()));
    }

    @Test
    public void testRecordQueryBean() {
        ContactRecordQueryDTO query = new ContactRecordQueryDTO();
        query.setCustomerId(1L);
        query.setContactType(3);
        query.setContactTimeStart(new Date());
        Assert.assertEquals(Long.valueOf(1L), query.getCustomerId());
        Assert.assertNotNull(query.getContactTimeStart());
    }
}
