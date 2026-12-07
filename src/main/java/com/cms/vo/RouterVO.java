package com.cms.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 前端动态路由视图对象。
 * <p>
 * 登录后由后端按当前用户可见菜单构建，前端据此生成侧边栏与路由表；
 * 按钮级权限不进入路由，仅作为权限标识集合返回。
 *
 * @author cms-auth
 */
public class RouterVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 路由名称，通常取菜单名称 */
    private String name;

    /** 路由地址 */
    private String path;

    /** 前端组件路径 */
    private String component;

    /** 重定向地址（目录节点使用） */
    private String redirect;

    /** 菜单图标 */
    private String icon;

    /** 是否隐藏：true 表示不在侧边栏显示 */
    private Boolean hidden;

    /** 子路由集合 */
    private List<RouterVO> children = new ArrayList<>();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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

    public String getRedirect() {
        return redirect;
    }

    public void setRedirect(String redirect) {
        this.redirect = redirect;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Boolean getHidden() {
        return hidden;
    }

    public void setHidden(Boolean hidden) {
        this.hidden = hidden;
    }

    public List<RouterVO> getChildren() {
        return children;
    }

    public void setChildren(List<RouterVO> children) {
        this.children = children == null ? new ArrayList<>() : children;
    }
}
