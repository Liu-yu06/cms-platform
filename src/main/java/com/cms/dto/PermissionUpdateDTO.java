package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 修改权限节点入参 DTO。
 *
 * @author cms-auth
 */
public class PermissionUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 权限主键 */
    @NotNull(message = "权限 ID 不能为空")
    private Long id;

    /** 父级 ID，0 表示顶层 */
    @NotNull(message = "父级 ID 不能为空，顶层请传 0")
    private Long parentId;

    /** 权限名称 */
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 100, message = "权限名称长度不能超过 100 个字符")
    private String permissionName;

    /** 权限标识 */
    @Size(max = 100, message = "权限标识长度不能超过 100 个字符")
    private String permissionCode;

    /** 类型：1 目录 2 菜单 3 按钮 */
    @NotNull(message = "权限类型不能为空")
    private Integer permissionType;

    /** 前端路由地址 */
    @Size(max = 200, message = "路由地址长度不能超过 200 个字符")
    private String path;

    /** 前端组件路径 */
    @Size(max = 200, message = "组件路径长度不能超过 200 个字符")
    private String component;

    /** 菜单图标 */
    @Size(max = 100, message = "图标名称长度不能超过 100 个字符")
    private String icon;

    /** 排序号 */
    private Integer sortNo;

    /** 是否可见：0 隐藏 1 显示 */
    private Integer visible;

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

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getPermissionName() {
        return permissionName;
    }

    public void setPermissionName(String permissionName) {
        this.permissionName = permissionName;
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
