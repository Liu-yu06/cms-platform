package com.cms.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 为用户分配角色入参 DTO。
 *
 * @author cms-auth
 */
public class UserRoleAssignDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 目标用户 ID */
    @NotNull(message = "用户 ID 不能为空")
    private Long userId;

    /** 待分配的角色 ID 集合，空集合表示清空全部角色 */
    private List<Long> roleIds;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public List<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(List<Long> roleIds) {
        this.roleIds = roleIds;
    }
}
