package com.cms.common.enums;

import org.junit.Assert;
import org.junit.Test;

/**
 * 权限类型与通用状态枚举纯逻辑测试。
 *
 * @author cms-auth
 */
public class PermissionEnumTest {

    @Test
    public void testPermissionTypeFromCode() {
        Assert.assertEquals(PermissionTypeEnum.DIRECTORY, PermissionTypeEnum.fromCode(1));
        Assert.assertEquals(PermissionTypeEnum.MENU, PermissionTypeEnum.fromCode(2));
        Assert.assertEquals(PermissionTypeEnum.BUTTON, PermissionTypeEnum.fromCode(3));
        Assert.assertNull(PermissionTypeEnum.fromCode(9));
    }

    @Test
    public void testPermissionTypeValid() {
        Assert.assertTrue(PermissionTypeEnum.isValidCode(1));
        Assert.assertTrue(PermissionTypeEnum.isValidCode(2));
        Assert.assertTrue(PermissionTypeEnum.isValidCode(3));
        Assert.assertFalse(PermissionTypeEnum.isValidCode(0));
    }

    @Test
    public void testPermissionTypeLabel() {
        Assert.assertEquals("目录", PermissionTypeEnum.DIRECTORY.getLabel());
        Assert.assertEquals("菜单", PermissionTypeEnum.MENU.getLabel());
        Assert.assertEquals("按钮", PermissionTypeEnum.BUTTON.getLabel());
    }

    @Test
    public void testCommonStatusFromCode() {
        Assert.assertEquals(CommonStatusEnum.ENABLED, CommonStatusEnum.fromCode(1));
        Assert.assertEquals(CommonStatusEnum.DISABLED, CommonStatusEnum.fromCode(0));
    }

    @Test
    public void testGenderEnum() {
        Assert.assertEquals(GenderEnum.MALE, GenderEnum.fromCode(1));
        Assert.assertEquals(GenderEnum.FEMALE, GenderEnum.fromCode(2));
        Assert.assertEquals(GenderEnum.UNKNOWN, GenderEnum.fromCode(0));
    }

    @Test
    public void testLogBusinessType() {
        Assert.assertEquals(LogBusinessTypeEnum.LOGIN, LogBusinessTypeEnum.fromCode(7));
        Assert.assertEquals(LogBusinessTypeEnum.GRANT, LogBusinessTypeEnum.fromCode(9));
        Assert.assertEquals(LogBusinessTypeEnum.INSERT, LogBusinessTypeEnum.fromCode(1));
    }
}
