package com.cms.util;

import com.cms.common.PageResult;
import com.cms.common.utils.MaskUtils;
import com.cms.common.utils.Md5Utils;
import com.cms.common.utils.StringUtils;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * 工具类边界场景综合测试。
 * <p>
 * 覆盖脱敏、密码哈希、字符串处理与分页数学在真实输入下的行为，
 * 作为主流程回归的补充。
 *
 * @author cms-auth
 */
public class ComprehensiveUtilTest {

    // ==================== 手机号脱敏边界 ====================

    @Test
    public void testMaskPhoneVarious() {
        Assert.assertEquals("139****1234", MaskUtils.maskPhone("13912341234"));
        Assert.assertEquals("150****0000", MaskUtils.maskPhone("15000000000"));
        Assert.assertEquals("186****9999", MaskUtils.maskPhone("18699999999"));
    }

    @Test
    public void testMaskPhoneBoundary() {
        // 恰好 7 位
        Assert.assertEquals("123****4567", MaskUtils.maskPhone("1234567"));
        // 不足 7 位原样返回
        Assert.assertEquals("123456", MaskUtils.maskPhone("123456"));
    }

    // ==================== 邮箱脱敏边界 ====================

    @Test
    public void testMaskEmailVarious() {
        Assert.assertEquals("j*****@163.com", MaskUtils.maskEmail("jackchen@163.com"));
        Assert.assertEquals("l*****@qq.com", MaskUtils.maskEmail("lin@qq.com"));
    }

    @Test
    public void testMaskEmailNoAt() {
        // 不含 @ 原样返回
        Assert.assertEquals("notanemail", MaskUtils.maskEmail("notanemail"));
    }

    // ==================== 密码哈希往返 ====================

    @Test
    public void testPasswordRoundTrip() {
        String salt = Md5Utils.generateSalt();
        String raw = "MyP@ssw0rd!";
        String digest = Md5Utils.encrypt(raw, salt);
        Assert.assertTrue(Md5Utils.matches(raw, salt, digest));
    }

    @Test
    public void testDifferentSaltDifferentDigest() {
        String raw = "samePassword";
        String saltA = Md5Utils.generateSalt();
        String saltB = Md5Utils.generateSalt();
        String digestA = Md5Utils.encrypt(raw, saltA);
        String digestB = Md5Utils.encrypt(raw, saltB);
        Assert.assertNotEquals("不同盐值摘要应不同", digestA, digestB);
    }

    @Test
    public void testEncryptHexLength() {
        String digest = Md5Utils.encrypt("whatever", Md5Utils.generateSalt());
        // MD5 16 字节 -> 32 位十六进制
        Assert.assertEquals(32, digest.length());
    }

    // ==================== 字符串工具 ====================

    @Test
    public void testTrimAndBlank() {
        Assert.assertTrue(StringUtils.isBlank("\t\n"));
        Assert.assertTrue(StringUtils.isNotBlank(" x "));
        Assert.assertEquals("default", StringUtils.defaultIfBlank(null, "default"));
    }

    @Test
    public void testSplitEmptySegments() {
        List<String> parts = StringUtils.split("a,,b,", ',');
        Assert.assertEquals(2, parts.size());
        Assert.assertEquals("a", parts.get(0));
        Assert.assertEquals("b", parts.get(1));
    }

    // ==================== 分页数学 ====================

    @Test
    public void testPagePagesRounding() {
        PageResult<String> p1 = new PageResult<>(25, 1, 10, new ArrayList<>());
        Assert.assertEquals(3, p1.getPages());

        PageResult<String> p2 = new PageResult<>(20, 1, 10, new ArrayList<>());
        Assert.assertEquals(2, p2.getPages());

        PageResult<String> p3 = new PageResult<>(0, 1, 10, new ArrayList<>());
        Assert.assertEquals(0, p3.getPages());
    }

    @Test
    public void testPageResultEmptyListDefault() {
        PageResult<String> page = new PageResult<>();
        Assert.assertNotNull(page.getList());
        Assert.assertTrue(page.getList().isEmpty());
    }
}
