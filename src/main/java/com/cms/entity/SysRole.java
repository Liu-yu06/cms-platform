package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 系统角色实体，对应物理表 sys_role。
 * <p>
 * 角色是权限的集合载体，通过 sys_user_role 关联用户、
 * 通过 sys_role_permission 关联权限节点；角色编码全表唯一。
 *
 * @author cms-auth
 */
@TableName("sys_role")
public class SysRole extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 角色名称，如「系统管理员」「运营专员」 */
    @TableField("role_name")
    private String roleName;

    /** 角色编码，如 admin / operator，全表唯一 */
    @TableField("role_code")
    private String roleCode;

    /** 显示排序，数值越小越靠前 */
    @TableField("role_sort")
    private Integer roleSort;

    /** 数据范围：1 全部 2 本部门 3 本人 */
    @TableField("data_scope")
    private Integer dataScope;

    /** 备注 */
    @TableField("remark")
    private String remark;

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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
