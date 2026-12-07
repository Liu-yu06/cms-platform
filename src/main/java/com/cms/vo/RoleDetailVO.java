package com.cms.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 角色详情视图对象。
 * <p>
 * 在 {@link RoleVO} 基础上追加已授权权限 ID 集合，供授权回显。
 *
 * @author cms-auth
 */
public class RoleDetailVO extends RoleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 已授权权限 ID 集合 */
    private List<Long> permissionIds = new ArrayList<>();

    public List<Long> getPermissionIds() {
        return permissionIds;
    }

    public void setPermissionIds(List<Long> permissionIds) {
        this.permissionIds = permissionIds == null ? new ArrayList<>() : permissionIds;
    }
}
