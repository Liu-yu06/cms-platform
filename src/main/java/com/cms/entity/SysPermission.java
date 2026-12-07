package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 系统权限实体，对应物理表 sys_permission。
 * <p>
 * 权限以树形结构组织：目录（1）为容器、菜单（2）为可路由页面、
 * 按钮（3）为页面内操作权限点。parent_id 为 0 表示顶层节点。
 *
 * @author cms-auth
 */
@TableName("sys_permission")
public class SysPermission extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 权限名称，如「用户管理」「新增用户」 */
    @TableField("permission_name")
    private String permissionName;

    /** 父级 ID，0 表示顶层 */
    @TableField("parent_id")
    private Long parentId;

    /** 权限标识，如 system:user:add，按钮级必填 */
    @TableField("permission_code")
    private String permissionCode;

    /** 类型：1 目录 2 菜单 3 按钮，参见 PermissionTypeEnum */
    @TableField("permission_type")
    private Integer permissionType;

    /** 前端路由地址 */
    @TableField("path")
    private String path;

    /** 前端组件路径 */
    @TableField("component")
    private String component;

    /** 菜单图标 */
    @TableField("icon")
    private String icon;

    /** 排序号，数值越小越靠前 */
    @TableField("sort_no")
    private Integer sortNo;

    /** 是否可见：0 隐藏 1 显示 */
    @TableField("visible")
    private Integer visible;

    /** 备注 */
    @TableField("remark")
    private String remark;

    public String getPermissionName() {
        return permissionName;
    }

    public void setPermissionName(String permissionName) {
        this.permissionName = permissionName;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getPermissionCode() {
        return permissionCode;
    }

    public void setPermissionCode(String permissionCode) {
        this.permissionCode = permissionCode;
    }

    public Integer getPermissionType() {
        return permissionType;
    }

    public void setPermissionType(Integer permissionType) {
        this.permissionType = permissionType;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public Integer getVisible() {
        return visible;
    }

    public void setVisible(Integer visible) {
        this.visible = visible;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
