package com.cms.vo;

import java.io.Serializable;

/**
 * 角色下拉选项视图对象。
 *
 * @author cms-auth
 */
public class RoleOptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 角色主键 */
    private Long id;

    /** 角色名称 */
    private String roleName;

    /** 角色编码 */
    private String roleCode;

    public RoleOptionVO() {
    }

    public RoleOptionVO(Long id, String roleName, String roleCode) {
        this.id = id;
        this.roleName = roleName;
        this.roleCode = roleCode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public void setRoleCode(String roleCode) {
        this.roleCode = roleCode;
    }
}
