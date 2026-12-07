package com.cms.common.utils;

import org.junit.Assert;
import org.junit.Test;

/**
 * 敏感信息脱敏工具测试。
 *
 * @author cms-customer-domain
 */
public class MaskUtilsTest {

    @Test
    public void testMaskPhone() {
        Assert.assertEquals("138****5678", MaskUtils.maskPhone("13812345678"));
    }

    @Test
    public void testMaskPhoneNull() {
        Assert.assertNull(MaskUtils.maskPhone(null));
    }

    @Test
    public void testMaskPhoneShort() {
        // 过短号码原样返回
        Assert.assertEquals("12345", MaskUtils.maskPhone("12345"));
    }

    @Test
    public void testMaskEmail() {
        Assert.assertEquals("z*****@corp.com", MaskUtils.maskEmail("zhangsan@corp.com"));
    }

    @Test
    public void testMaskEmailSingleChar() {
        Assert.assertEquals("*@corp.com", MaskUtils.maskEmail("a@corp.com"));
    }

    @Test
    public void testMaskIdCard() {
        Assert.assertEquals("110101********1234", MaskUtils.maskIdCard("110101199001011234"));
    }

    @Test
    public void testMaskBankCard() {
        Assert.assertEquals("********1234", MaskUtils.maskBankCard("62220212345678901234"));
    }

    @Test
    public void testMaskName() {
        Assert.assertEquals("张*", MaskUtils.maskName("张三"));
        Assert.assertEquals("李*华", MaskUtils.maskName("李中华"));
    }

    @Test
    public void testMaskPhoneBlank() {
        Assert.assertEquals("", MaskUtils.maskPhone(""));
    }

    @Test
    public void testMaskEmailWithoutAt() {
        Assert.assertEquals("not-an-email", MaskUtils.maskEmail("not-an-email"));
    }

    @Test
    public void testMaskEmailNull() {
        Assert.assertNull(MaskUtils.maskEmail(null));
    }

    @Test
    public void testMaskIdCardShort() {
        Assert.assertEquals("12345", MaskUtils.maskIdCard("12345"));
    }

    @Test
    public void testMaskBankCardShort() {
        Assert.assertEquals("1234", MaskUtils.maskBankCard("1234"));
    }

    @Test
    public void testMaskNameSingleChar() {
        Assert.assertEquals("李", MaskUtils.maskName("李"));
    }

    @Test
    public void testMaskNameFourChars() {
        Assert.assertEquals("张**四", MaskUtils.maskName("张三三四"));
    }

    @Test
    public void testMaskNameNull() {
        Assert.assertNull(MaskUtils.maskName(null));
    }
}
