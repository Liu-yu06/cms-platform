package com.cms.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户详情视图对象。
 * <p>
 * 在 {@link UserVO} 基础上追加已分配角色 ID 与角色名称，
 * 供编辑回显与权限展示使用。
 *
 * @author cms-auth
 */
public class UserDetailVO extends UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 已分配角色 ID 集合 */
    private List<Long> roleIds = new ArrayList<>();

    /** 已分配角色名称集合 */
    private List<String> roleNames = new ArrayList<>();

    public List<Long> getRoleIds() {
        return roleIds;
    }

    public void setRoleIds(List<Long> roleIds) {
        this.roleIds = roleIds == null ? new ArrayList<>() : roleIds;
    }

    public List<String> getRoleNames() {
        return roleNames;
    }

    public void setRoleNames(List<String> roleNames) {
        this.roleNames = roleNames == null ? new ArrayList<>() : roleNames;
    }
}
