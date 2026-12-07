package com.cms.dto;

import com.cms.vo.UserVO;
import org.junit.Assert;
import org.junit.Test;

import java.util.Date;

/**
 * DTO/VO 访问器与序列化字段纯逻辑测试。
 *
 * @author cms-auth
 */
public class DtoVoTest {

    @Test
    public void testLoginDtoAccessors() {
        LoginDTO dto = new LoginDTO();
        dto.setUsername("admin");
        dto.setPassword("pwd");
        dto.setCaptcha("5");
        Assert.assertEquals("admin", dto.getUsername());
        Assert.assertEquals("pwd", dto.getPassword());
        Assert.assertEquals("5", dto.getCaptcha());
    }

    @Test
    public void testRegisterDtoAccessors() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("newbie");
        dto.setPassword("123456");
        dto.setConfirmPassword("123456");
        dto.setEmail("a@b.com");
        Assert.assertEquals("newbie", dto.getUsername());
        Assert.assertEquals("123456", dto.getConfirmPassword());
    }

    @Test
    public void testUserVoAccessors() {
        UserVO vo = new UserVO();
        vo.setId(1L);
        vo.setUsername("admin");
        vo.setStatus(1);
        Date now = new Date();
        vo.setCreateTime(now);
        Assert.assertEquals(Long.valueOf(1L), vo.getId());
        Assert.assertEquals("admin", vo.getUsername());
        Assert.assertEquals(now, vo.getCreateTime());
    }

    @Test
    public void testUserRoleAssignDtoAccessors() {
        UserRoleAssignDTO dto = new UserRoleAssignDTO();
        dto.setUserId(10L);
        dto.setRoleIds(java.util.Arrays.asList(1L, 2L));
        Assert.assertEquals(Long.valueOf(10L), dto.getUserId());
        Assert.assertEquals(2, dto.getRoleIds().size());
    }

    @Test
    public void testRolePermissionAssignDto() {
        RolePermissionAssignDTO dto = new RolePermissionAssignDTO();
        dto.setRoleId(3L);
        dto.setPermissionIds(java.util.Arrays.asList(11L, 12L));
        Assert.assertEquals(Long.valueOf(3L), dto.getRoleId());
        Assert.assertEquals(2, dto.getPermissionIds().size());
    }

    @Test
    public void testPermissionCreateDtoAccessors() {
        PermissionCreateDTO dto = new PermissionCreateDTO();
        dto.setParentId(0L);
        dto.setPermissionName("用户管理");
        dto.setPermissionType(2);
        dto.setSortNo(1);
        Assert.assertEquals(Long.valueOf(0L), dto.getParentId());
        Assert.assertEquals(Integer.valueOf(2), dto.getPermissionType());
    }
}
