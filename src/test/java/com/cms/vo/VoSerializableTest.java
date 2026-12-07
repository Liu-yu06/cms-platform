package com.cms.vo;

import com.cms.dto.LoginDTO;
import com.cms.dto.RegisterDTO;
import com.cms.dto.UserCreateDTO;
import com.cms.dto.UserQueryDTO;
import org.junit.Assert;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.List;

/**
 * DTO/VO 可序列化与访问器一致性反射测试。
 * <p>
 * 校验每个业务字段都存在对应的 getter 与 setter，
 * 且类实现 Serializable，满足契约要求。
 *
 * @author cms-auth
 */
public class VoSerializableTest {

    /**
     * 校验类实现 Serializable。
     */
    private void assertSerializable(Class<?> clazz) {
        Assert.assertTrue(clazz.getSimpleName() + " 必须实现 Serializable",
                Serializable.class.isAssignableFrom(clazz));
    }

    /**
     * 校验每个非 static 字段都有 getter 与 setter。
     */
    private void assertAccessors(Class<?> clazz) throws Exception {
        for (Field field : clazz.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            String name = field.getName();
            String capital = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            Class<?> type = field.getType();
            // getter
            String getterName = "boolean".equals(type.getName())
                    ? "is" + capital : "get" + capital;
            Method getter;
            try {
                getter = clazz.getMethod(getterName);
            } catch (NoSuchMethodException e) {
                throw new AssertionError(clazz.getSimpleName() + " 缺少 getter：" + getterName);
            }
            Assert.assertEquals(clazz.getSimpleName() + "." + name + " getter 类型不一致",
                    type, getter.getReturnType());
            // setter
            String setterName = "set" + capital;
            try {
                clazz.getMethod(setterName, type);
            } catch (NoSuchMethodException e) {
                throw new AssertionError(clazz.getSimpleName() + " 缺少 setter：" + setterName);
            }
        }
    }

    @Test
    public void testLoginDtoSerializableAndAccessors() throws Exception {
        assertSerializable(LoginDTO.class);
        assertAccessors(LoginDTO.class);
    }

    @Test
    public void testRegisterDtoSerializableAndAccessors() throws Exception {
        assertSerializable(RegisterDTO.class);
        assertAccessors(RegisterDTO.class);
    }

    @Test
    public void testUserCreateDtoSerializableAndAccessors() throws Exception {
        assertSerializable(UserCreateDTO.class);
        assertAccessors(UserCreateDTO.class);
    }

    @Test
    public void testUserQueryDtoSerializableAndAccessors() throws Exception {
        assertSerializable(UserQueryDTO.class);
        assertAccessors(UserQueryDTO.class);
    }

    @Test
    public void testUserVoSerializableAndAccessors() throws Exception {
        assertSerializable(UserVO.class);
        assertAccessors(UserVO.class);
    }

    @Test
    public void testPermissionVoSerializableAndAccessors() throws Exception {
        assertSerializable(PermissionVO.class);
        assertAccessors(PermissionVO.class);
    }

    @Test
    public void testRouterVoSerializableAndAccessors() throws Exception {
        assertSerializable(RouterVO.class);
        assertAccessors(RouterVO.class);
    }

    @Test
    public void testLoginLogVoSerializableAndAccessors() throws Exception {
        assertSerializable(LoginLogVO.class);
        assertAccessors(LoginLogVO.class);
    }

    @Test
    public void testRoleVoSerializableAndAccessors() throws Exception {
        assertSerializable(RoleVO.class);
        assertAccessors(RoleVO.class);
    }

    @Test
    public void testProfileVoSerializableAndAccessors() throws Exception {
        assertSerializable(UserProfileVO.class);
        assertAccessors(UserProfileVO.class);
    }

    @Test
    public void testUserVoFieldRoundTrip() throws Exception {
        UserVO vo = new UserVO();
        vo.setId(9L);
        vo.setNickname("测试");
        vo.setStatus(1);
        vo.setCreateTime(new Date(0));
        Assert.assertEquals(Long.valueOf(9L), vo.getId());
        Assert.assertEquals("测试", vo.getNickname());
        Assert.assertEquals(Integer.valueOf(1), vo.getStatus());
    }

    @Test
    public void testRouterVoChildrenDefault() throws Exception {
        RouterVO router = new RouterVO();
        Assert.assertNotNull(router.getChildren());
        router.setChildren(null);
        Assert.assertNotNull("null 入参应回退为空集合", router.getChildren());
    }

    @Test
    public void testRoleDetailVoPermissionIdsDefault() throws Exception {
        RoleDetailVO detail = new RoleDetailVO();
        Assert.assertNotNull(detail.getPermissionIds());
        detail.setPermissionIds(null);
        Assert.assertTrue(detail.getPermissionIds().isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testUserDetailVoRoleNamesDefault() throws Exception {
        UserDetailVO detail = new UserDetailVO();
        List<String> names = detail.getRoleNames();
        Assert.assertNotNull(names);
        detail.setRoleNames(null);
        Assert.assertTrue(detail.getRoleNames().isEmpty());
    }
}
