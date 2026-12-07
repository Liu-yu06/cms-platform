package com.cms.util;

import com.cms.common.utils.MaskUtils;
import org.junit.Assert;
import org.junit.Test;

/**
 * 敏感数据脱敏工具纯逻辑测试。
 *
 * @author cms-auth
 */
public class MaskUtilsTest {

    @Test
    public void testMaskPhone() {
        String masked = MaskUtils.maskPhone("13812345678");
        Assert.assertEquals("138****5678", masked);
    }

    @Test
    public void testMaskPhoneShort() {
        // 长度不足 7 位保持原样
        Assert.assertEquals("12345", MaskUtils.maskPhone("12345"));
    }

    @Test
    public void testMaskEmail() {
        String masked = MaskUtils.maskEmail("zhangsan@corp.com");
        Assert.assertEquals("z*****@corp.com", masked);
    }

    @Test
    public void testMaskEmailSingleChar() {
        String masked = MaskUtils.maskEmail("a@corp.com");
        Assert.assertEquals("*@corp.com", masked);
    }

    @Test
    public void testMaskNameTwoChars() {
        Assert.assertEquals("张*", MaskUtils.maskName("张三"));
    }

    @Test
    public void testMaskNameThreeChars() {
        Assert.assertEquals("李*丰", MaskUtils.maskName("李丰丰"));
    }

    @Test
    public void testMaskBlank() {
        Assert.assertNull(MaskUtils.maskPhone(null));
        Assert.assertNull(MaskUtils.maskEmail(null));
    }
}
