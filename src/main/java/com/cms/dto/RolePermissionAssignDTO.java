package com.cms.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 为角色分配权限入参 DTO。
 *
 * @author cms-auth
 */
public class RolePermissionAssignDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 目标角色 ID */
    @NotNull(message = "角色 ID 不能为空")
    private Long roleId;

    /** 待授权的权限 ID 集合，空集合表示清空全部权限 */
    private List<Long> permissionIds;

    public Long getRoleId() {
        return roleId;
    }

    public void setRoleId(Long roleId) {
        this.roleId = roleId;
    }

    public List<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(List<Long> permissionIds) {
        this.permissionIds = permissionIds;
    }
}
