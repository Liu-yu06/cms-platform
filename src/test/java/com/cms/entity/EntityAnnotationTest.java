package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;

/**
 * 实体 MyBatis-Plus 注解静态测试。
 * <p>
 * 校验实体类带 @TableName，业务字段带 @TableField，
 * 且基类已有字段不重复声明，防止 ORM 映射偏差。
 *
 * @author cms-auth
 */
public class EntityAnnotationTest {

    private String tableName(Class<?> clazz) {
        TableName ann = clazz.getAnnotation(TableName.class);
        Assert.assertNotNull(clazz.getSimpleName() + " 必须标注 @TableName", ann);
        return ann.value();
    }

    private void assertTableField(Class<?> clazz, String fieldName, String columnName) throws Exception {
        Field field = clazz.getDeclaredField(fieldName);
        TableField ann = field.getAnnotation(TableField.class);
        Assert.assertNotNull(clazz.getSimpleName() + "." + fieldName + " 必须标注 @TableField", ann);
        Assert.assertEquals(columnName, ann.value());
    }

    @Test
    public void testSysUserTableName() {
        Assert.assertEquals("sys_user", tableName(SysUser.class));
    }

    @Test
    public void testSysUserFields() throws Exception {
        assertTableField(SysUser.class, "username", "username");
        assertTableField(SysUser.class, "password", "password");
        assertTableField(SysUser.class, "salt", "salt");
        assertTableField(SysUser.class, "nickname", "nickname");
        assertTableField(SysUser.class, "realName", "real_name");
        assertTableField(SysUser.class, "lastLoginTime", "last_login_time");
        assertTableField(SysUser.class, "lastLoginIp", "last_login_ip");
    }

    @Test
    public void testSysUserExtendsBaseEntity() {
        Assert.assertTrue("SysUser 应继承 BaseEntity", BaseEntity.class.isAssignableFrom(SysUser.class));
    }

    @Test
    public void testSysRoleTableNameAndFields() throws Exception {
        Assert.assertEquals("sys_role", tableName(SysRole.class));
        assertTableField(SysRole.class, "roleName", "role_name");
        assertTableField(SysRole.class, "roleCode", "role_code");
        assertTableField(SysRole.class, "roleSort", "role_sort");
        assertTableField(SysRole.class, "dataScope", "data_scope");
    }

    @Test
    public void testSysPermissionTableNameAndFields() throws Exception {
        Assert.assertEquals("sys_permission", tableName(SysPermission.class));
        assertTableField(SysPermission.class, "permissionName", "permission_name");
        assertTableField(SysPermission.class, "parentId", "parent_id");
        assertTableField(SysPermission.class, "permissionCode", "permission_code");
        assertTableField(SysPermission.class, "permissionType", "permission_type");
        assertTableField(SysPermission.class, "sortNo", "sort_no");
    }

    @Test
    public void testAssociationTablesNotExtendBase() {
        Assert.assertFalse("SysUserRole 关联表不应继承 BaseEntity",
                BaseEntity.class.isAssignableFrom(SysUserRole.class));
        Assert.assertFalse("SysRolePermission 关联表不应继承 BaseEntity",
                BaseEntity.class.isAssignableFrom(SysRolePermission.class));
    }

    @Test
    public void testSysUserRoleTableNameAndFields() throws Exception {
        Assert.assertEquals("sys_user_role", tableName(SysUserRole.class));
        assertTableField(SysUserRole.class, "userId", "user_id");
        assertTableField(SysUserRole.class, "roleId", "role_id");
    }

    @Test
    public void testSysRolePermissionTableNameAndFields() throws Exception {
        Assert.assertEquals("sys_role_permission", tableName(SysRolePermission.class));
        assertTableField(SysRolePermission.class, "roleId", "role_id");
        assertTableField(SysRolePermission.class, "permissionId", "permission_id");
    }

    @Test
    public void testSysLoginLogTableNameAndFields() throws Exception {
        Assert.assertEquals("sys_login_log", tableName(SysLoginLog.class));
        assertTableField(SysLoginLog.class, "loginIp", "login_ip");
        assertTableField(SysLoginLog.class, "loginLocation", "login_location");
        assertTableField(SysLoginLog.class, "loginTime", "login_time");
    }

    @Test
    public void testEntitiesDoNotRedefineBaseFields() {
        // BaseEntity 已含 id/createTime/updateTime/createBy/updateBy/deleted/status
        // 子类不得重复声明这些字段
        String[] reserved = {"id", "createTime", "updateTime", "createBy", "updateBy", "deleted", "status"};
        Class<?>[] subClasses = {SysUser.class, SysRole.class, SysPermission.class, SysLoginLog.class};
        for (Class<?> clazz : subClasses) {
            for (String fieldName : reserved) {
                boolean declaredHere = false;
                for (Field field : clazz.getDeclaredFields()) {
                    if (field.getName().equals(fieldName)) {
                        declaredHere = true;
                        break;
                    }
                }
                Assert.assertFalse(clazz.getSimpleName() + " 不应重复声明基类字段 " + fieldName,
                        declaredHere);
            }
        }
    }
}
