package com.cms.util;

import com.cms.common.Constants;
import com.cms.common.utils.Md5Utils;
import org.junit.Assert;
import org.junit.Test;

/**
 * 密码加盐哈希工具纯逻辑测试，不依赖 Spring 容器。
 *
 * @author cms-auth
 */
public class Md5UtilsTest {

    @Test
    public void testGenerateSaltLength() {
        String salt = Md5Utils.generateSalt();
        Assert.assertNotNull(salt);
        Assert.assertEquals(Constants.SALT_LENGTH, salt.length());
    }

    @Test
    public void testGenerateSaltUnique() {
        String first = Md5Utils.generateSalt();
        String second = Md5Utils.generateSalt();
        Assert.assertNotEquals("两次生成的盐值应不同", first, second);
    }

    @Test
    public void testEncryptDeterministic() {
        String salt = Md5Utils.generateSalt();
        String digest1 = Md5Utils.encrypt("abc123", salt);
        String digest2 = Md5Utils.encrypt("abc123", salt);
        Assert.assertEquals("相同密码与盐值应得到相同摘要", digest1, digest2);
        Assert.assertNotEquals("摘要不应等于明文", "abc123", digest1);
    }

    @Test
    public void testMatchesSuccess() {
        String salt = Md5Utils.generateSalt();
        String digest = Md5Utils.encrypt("myPass123", salt);
        Assert.assertTrue(Md5Utils.matches("myPass123", salt, digest));
    }

    @Test
    public void testMatchesWrongPassword() {
        String salt = Md5Utils.generateSalt();
        String digest = Md5Utils.encrypt("myPass123", salt);
        Assert.assertFalse(Md5Utils.matches("wrongPass", salt, digest));
    }

    @Test
    public void testMatchesNullInput() {
        Assert.assertFalse(Md5Utils.matches(null, "salt", "digest"));
        Assert.assertFalse(Md5Utils.matches("pwd", null, "digest"));
        Assert.assertFalse(Md5Utils.matches("pwd", "salt", null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testEncryptNullThrows() {
        Md5Utils.encrypt(null, "salt");
    }
}
