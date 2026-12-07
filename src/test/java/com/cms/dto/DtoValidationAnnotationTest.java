package com.cms.dto;

import org.junit.Assert;
import org.junit.Test;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.lang.reflect.Field;

/**
 * DTO JSR-303 校验注解存在性反射测试。
 * <p>
 * 校验关键入参字段带非空/长度/格式注解，且提示语为中文，
 * 避免重构时误删校验规则。
 *
 * @author cms-auth
 */
public class DtoValidationAnnotationTest {

    private Field field(Class<?> clazz, String name) throws Exception {
        return clazz.getDeclaredField(name);
    }

    @Test
    public void testLoginDtoRequired() throws Exception {
        Field username = field(LoginDTO.class, "username");
        NotBlank notBlank = username.getAnnotation(NotBlank.class);
        Assert.assertNotNull("LoginDTO.username 必须 @NotBlank", notBlank);
        Assert.assertFalse(notBlank.message().isEmpty());
    }

    @Test
    public void testRegisterDtoPattern() throws Exception {
        Field username = field(RegisterDTO.class, "username");
        Pattern pattern = username.getAnnotation(Pattern.class);
        Assert.assertNotNull("RegisterDTO.username 必须 @Pattern", pattern);
        Assert.assertFalse(pattern.message().isEmpty());
    }

    @Test
    public void testUserCreateDtoPasswordSize() throws Exception {
        Field password = field(UserCreateDTO.class, "password");
        Size size = password.getAnnotation(Size.class);
        Assert.assertNotNull("UserCreateDTO.password 必须 @Size", size);
        Assert.assertTrue(size.min() >= 6);
    }

    @Test
    public void testUserUpdateDtoIdNotNull() throws Exception {
        Field id = field(UserUpdateDTO.class, "id");
        NotNull notNull = id.getAnnotation(NotNull.class);
        Assert.assertNotNull("UserUpdateDTO.id 必须 @NotNull", notNull);
    }

    @Test
    public void testRoleCreateDtoCodePattern() throws Exception {
        Field roleCode = field(RoleCreateDTO.class, "roleCode");
        Pattern pattern = roleCode.getAnnotation(Pattern.class);
        Assert.assertNotNull("RoleCreateDTO.roleCode 必须 @Pattern", pattern);
    }

    @Test
    public void testPermissionCreateDtoNameNotBlank() throws Exception {
        Field name = field(PermissionCreateDTO.class, "permissionName");
        NotBlank notBlank = name.getAnnotation(NotBlank.class);
        Assert.assertNotNull("PermissionCreateDTO.permissionName 必须 @NotBlank", notBlank);
    }

    @Test
    public void testPermissionUpdateDtoIdNotNull() throws Exception {
        Field id = field(PermissionUpdateDTO.class, "id");
        Assert.assertNotNull("PermissionUpdateDTO.id 必须 @NotNull",
                id.getAnnotation(NotNull.class));
    }

    @Test
    public void testPasswordUpdateDtoNewPasswordSize() throws Exception {
        Field pwd = field(PasswordUpdateDTO.class, "newPassword");
        Size size = pwd.getAnnotation(Size.class);
        Assert.assertNotNull("PasswordUpdateDTO.newPassword 必须 @Size", size);
    }

    @Test
    public void testResetPasswordDtoUserIdNotNull() throws Exception {
        Field userId = field(UserResetPasswordDTO.class, "userId");
        Assert.assertNotNull("UserResetPasswordDTO.userId 必须 @NotNull",
                userId.getAnnotation(NotNull.class));
    }

    @Test
    public void testUserRoleAssignDtoUserIdNotNull() throws Exception {
        Field userId = field(UserRoleAssignDTO.class, "userId");
        Assert.assertNotNull("UserRoleAssignDTO.userId 必须 @NotNull",
                userId.getAnnotation(NotNull.class));
    }
}
