package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 修改角色入参 DTO。
 *
 * @author cms-auth
 */
public class RoleUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 角色主键 */
    @NotNull(message = "角色 ID 不能为空")
    private Long id;

    /** 角色名称 */
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称长度不能超过 50 个字符")
    private String roleName;

    /** 角色编码 */
    @NotBlank(message = "角色编码不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_:]{2,50}$", message = "角色编码须为 2-50 位字母、数字、下划线或冒号")
    private String roleCode;

    /** 显示排序 */
    private Integer roleSort;

    /** 数据范围：1 全部 2 本部门 3 本人 */
    private Integer dataScope;

    /** 状态：0 停用 1 启用 */
    private Integer status;

    /** 备注 */
    @Size(max = 255, message = "备注长度不能超过 255 个字符")
    private String remark;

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

    public Integer getRoleSort() {
        return roleSort;
    }

    public void setRoleSort(Integer roleSort) {
        this.roleSort = roleSort;
    }

    public Integer getDataScope() {
        return dataScope;
    }

    public void setDataScope(Integer dataScope) {
        this.dataScope = dataScope;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
