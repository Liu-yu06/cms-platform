package com.cms.service.impl;

import org.junit.Assert;
import org.junit.Test;

/**
 * 操作日志脱敏单元测试。
 * <p>
 * 验证请求参数文本中的手机号被正则替换为掩码形式，其余字符保持不变。
 *
 * @author cms-customer-domain
 */
public class OperationLogMaskTest {

    @Test
    public void testMaskNullText() {
        Assert.assertNull(OperationLogServiceImpl.maskPhoneInText(null));
    }

    @Test
    public void testMaskEmptyText() {
        Assert.assertEquals("", OperationLogServiceImpl.maskPhoneInText(""));
    }

    @Test
    public void testMaskSinglePhone() {
        String result = OperationLogServiceImpl.maskPhoneInText("13910000001");
        Assert.assertEquals("139****0001", result);
    }

    @Test
    public void testMaskPhoneInJson() {
        String json = "[{\"phone\":\"13800000001\",\"name\":\"张三\"}]";
        String result = OperationLogServiceImpl.maskPhoneInText(json);
        Assert.assertTrue(result.contains("138****0001"));
        Assert.assertTrue(result.contains("张三"));
    }

    @Test
    public void testMaskMultiplePhones() {
        String text = "13800000001 联系 13910000002";
        String result = OperationLogServiceImpl.maskPhoneInText(text);
        Assert.assertEquals("138****0001 联系 139****0002", result);
    }

    @Test
    public void testMaskNoPhone() {
        String text = "普通文本不含手机号";
        Assert.assertEquals(text, OperationLogServiceImpl.maskPhoneInText(text));
    }

    @Test
    public void testMaskEmail() {
        String result = OperationLogServiceImpl.maskPhoneInText("contact: liu@beichen-tech.com");
        Assert.assertTrue(result.contains("l****@beichen-tech.com"));
    }

    @Test
    public void testMaskPhoneAndEmailTogether() {
        String text = "phone=13800000001, email=liu@beichen-tech.com";
        String result = OperationLogServiceImpl.maskPhoneInText(text);
        Assert.assertTrue(result.contains("138****0001"));
        Assert.assertTrue(result.contains("l****@beichen-tech.com"));
    }
}
