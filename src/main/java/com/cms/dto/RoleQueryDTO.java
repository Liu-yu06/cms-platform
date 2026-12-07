package com.cms.dto;

import java.io.Serializable;

/**
 * 角色分页条件查询入参 DTO。
 *
 * @author cms-auth
 */
public class RoleQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，默认 1 */
    private Long pageNum;

    /** 每页条数，默认 10 */
    private Long pageSize;

    /** 角色名称（模糊） */
    private String roleName;

    /** 角色编码（模糊） */
    private String roleCode;

    /** 状态：0 停用 1 启用 */
    private Integer status;

    public Long getPageNum() {
        return pageNum;
    }

    public void setPageNum(Long pageNum) {
        this.pageNum = pageNum;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public void setPageSize(Long pageSize) {
        this.pageSize = pageSize;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
