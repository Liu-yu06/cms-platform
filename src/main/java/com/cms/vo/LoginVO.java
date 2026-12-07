package com.cms.vo;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录成功返回视图对象。
 *
 * @author cms-auth
 */
public class LoginVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 会话标识（JSESSIONID 由前端持有） */
    private String token;

    /** 当前登录用户基本信息 */
    private UserVO user;

    /** 角色编码集合 */
    private Set<String> roles = new HashSet<>();

    /** 权限标识集合 */
    private Set<String> permissions = new HashSet<>();

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UserVO getUser() {
        return user;
    }

    public void setUser(UserVO user) {
        this.user = user;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public Set<String> getPermissions() {
        return permissions;
    }

    public void setPermissions(Set<String> permissions) {
        this.permissions = permissions;
    }
}
