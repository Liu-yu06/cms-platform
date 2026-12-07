package com.cms.vo;

import com.cms.common.utils.TreeUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 权限树节点视图对象。
 * <p>
 * 实现 {@link TreeUtils.TreeNode} 接口，接入通用树构建工具，
 * 将扁平权限列表组装为目录→菜单→按钮的多级树。
 *
 * @author cms-auth
 */
public class PermissionTreeVO implements TreeUtils.TreeNode<Long>, Serializable {

    private static final long serialVersionUID = 1L;

    /** 权限主键 */
    private Long id;

    /** 父级 ID，0 为顶层 */
    private Long parentId;

    /** 权限名称 */
    private String permissionName;

    /** 权限标识 */
    private String permissionCode;

    /** 类型：1 目录 2 菜单 3 按钮 */
    private Integer permissionType;

    /** 类型中文名 */
    private String permissionTypeName;

    /** 前端路由地址 */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 菜单图标 */
    private String icon;

    /** 排序号 */
    private Integer sortNo;

    /** 是否可见：0 隐藏 1 显示 */
    private Integer visible;

    /** 子节点集合 */
    private List<PermissionTreeVO> children = new ArrayList<>();

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    @Override
    public List<?> getChildren() {
        return children;
    }

    /**
     * 树构建工具以原始 List 调用，此处做unchecked 赋值以适配泛型接口。
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void setChildren(List<Long> children) {
        this.children = (List<PermissionTreeVO>) (List) children;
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

    public String getPermissionTypeName() {
        return permissionTypeName;
    }

    public void setPermissionTypeName(String permissionTypeName) {
        this.permissionTypeName = permissionTypeName;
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
}
