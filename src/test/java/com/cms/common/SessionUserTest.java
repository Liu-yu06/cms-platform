package com.cms.common;

import org.junit.Assert;
import org.junit.Test;

import java.util.Set;

/**
 * 登录会话对象纯逻辑测试。
 *
 * @author cms-auth
 */
public class SessionUserTest {

    @Test
    public void testAddRoleAndPermission() {
        SessionUser user = new SessionUser(1L, "admin", "管理员");
        user.addRole("admin");
        user.addRole("operator");
        user.addPermission("system:user:list");
        user.addPermission("system:role:grant");

        Set<String> roles = user.getRoles();
        Assert.assertEquals(2, roles.size());
        Assert.assertTrue(roles.contains("admin"));
        Assert.assertTrue(roles.contains("operator"));

        Set<String> perms = user.getPermissions();
        Assert.assertEquals(2, perms.size());
        Assert.assertTrue(perms.contains("system:user:list"));
    }

    @Test
    public void testAddNullRoleIgnored() {
        SessionUser user = new SessionUser();
        user.addRole(null);
        Assert.assertTrue(user.getRoles().isEmpty());
    }

    @Test
    public void testSecurityUtilsIsAdmin() {
        // 无上下文时 isAdmin 应返回 false
        UserContext.clear();
        Assert.assertFalse(SecurityUtils.isAdmin());
        Assert.assertFalse(SecurityUtils.hasPermission("system:user:list"));
        Assert.assertNull(SecurityUtils.getLoginUser());
    }

    @Test
    public void testSecurityUtilsWithUserContext() {
        SessionUser user = new SessionUser(2L, "editor", "编辑");
        user.addRole("editor");
        user.addPermission("content:article:list");
        UserContext.setContext(user);
        try {
            Assert.assertTrue(SecurityUtils.hasRole("editor"));
            Assert.assertTrue(SecurityUtils.hasPermission("content:article:list"));
            Assert.assertFalse(SecurityUtils.hasPermission("system:user:add"));
            Assert.assertEquals(Long.valueOf(2L), SecurityUtils.requireUserId());
        } finally {
            UserContext.clear();
        }
    }

    @Test
    public void testSecurityUtilsAdminBypass() {
        SessionUser admin = new SessionUser(1L, "admin", "超级管理员");
        admin.addRole(Constants.SUPER_ADMIN_ROLE);
        UserContext.setContext(admin);
        try {
            Assert.assertTrue(SecurityUtils.isAdmin());
            // 超级管理员即使未分配权限也应通过
            Assert.assertTrue(SecurityUtils.hasPermission("any:thing:here"));
        } finally {
            UserContext.clear();
        }
    }

    @Test(expected = BusinessException.class)
    public void testRequireLoginUserThrowsWhenNotLogin() {
        UserContext.clear();
        SecurityUtils.requireLoginUser();
    }
}
