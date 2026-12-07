package com.cms.common;

import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

/**
 * 登录用户会话对象。
 * <p>
 * 登录成功后写入 HttpSession，同时作为 UserContext 线程本地缓存的载体，
 * 只保留鉴权所需的最小信息，不包含密码、盐值等敏感字段。
 *
 * @author cms-team
 */
public class SessionUser implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户主键 */
    private Long userId;

    /** 登录账号 */
    private String username;

    /** 昵称 / 姓名 */
    private String nickname;

    /** 头像地址 */
    private String avatar;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String phone;

    /** 本次登录时间 */
    private Date loginTime;

    /** 角色编码集合 */
    private Set<String> roles = new HashSet<>();

    /** 权限标识集合 */
    private Set<String> permissions = new HashSet<>();

    public SessionUser() {
    }

    public SessionUser(Long userId, String username, String nickname) {
        this.userId = userId;
        this.username = username;
        this.nickname = nickname;
    }

    /**
     * 追加角色编码。
     */
    public void addRole(String roleCode) {
        if (roleCode != null) {
            this.roles.add(roleCode);
        }
    }

    /**
     * 追加权限标识。
     */
    public void addPermission(String permissionCode) {
        if (permissionCode != null) {
            this.permissions.add(permissionCode);
        }
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Date getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(Date loginTime) {
        this.loginTime = loginTime;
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
