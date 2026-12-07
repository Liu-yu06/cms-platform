package com.cms.common;

import com.cms.common.enums.CommonStatusEnum;
import com.cms.common.enums.GenderEnum;
import com.cms.common.enums.PermissionTypeEnum;
import com.cms.common.enums.UserStatusEnum;
import org.junit.Assert;
import org.junit.Test;

/**
 * 枚举与状态码纯逻辑测试。
 *
 * @author cms-auth
 */
public class EnumTest {

    @Test
    public void testUserStatusFromCode() {
        Assert.assertEquals(UserStatusEnum.NORMAL, UserStatusEnum.fromCode(1));
        Assert.assertEquals(UserStatusEnum.DISABLED, UserStatusEnum.fromCode(0));
        Assert.assertNull(UserStatusEnum.fromCode(99));
    }

    @Test
    public void testUserStatusIsValidCode() {
        Assert.assertTrue(UserStatusEnum.isValidCode(1));
        Assert.assertFalse(UserStatusEnum.isValidCode(7));
    }

    @Test
    public void testPermissionType() {
        Assert.assertEquals(PermissionTypeEnum.MENU, PermissionTypeEnum.fromCode(2));
        Assert.assertTrue(PermissionTypeEnum.isValidCode(3));
        Assert.assertFalse(PermissionTypeEnum.isValidCode(9));
    }

    @Test
    public void testCommonStatus() {
        Assert.assertEquals(CommonStatusEnum.ENABLED.getLabel(),
                CommonStatusEnum.fromCode(1).getLabel());
    }

    @Test
    public void testGender() {
        Assert.assertEquals(GenderEnum.MALE, GenderEnum.fromCode(1));
    }

    @Test
    public void testResultCodeValues() {
        Assert.assertEquals(200, ResultCode.SUCCESS.getCode());
        Assert.assertEquals(1003, ResultCode.ACCOUNT_DISABLED.getCode());
        Assert.assertEquals(1008, ResultCode.OLD_PASSWORD_ERROR.getCode());
    }
}
