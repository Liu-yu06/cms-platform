package com.cms.common;

import java.util.Set;

/**
 * 安全工具类：面向业务层与切面的鉴权判断门面。
 *
 * @author cms-team
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    /**
     * 获取当前登录用户，未登录抛出未授权异常。
     */
    public static SessionUser requireLoginUser() {
        SessionUser sessionUser = UserContext.getContext();
        if (sessionUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return sessionUser;
    }

    /**
     * 获取当前登录用户，未登录返回 null。
     */
    public static SessionUser getLoginUser() {
        return UserContext.getContext();
    }

    /**
     * 获取当前用户 ID，未登录抛出未授权异常。
     */
    public static Long requireUserId() {
        return requireLoginUser().getUserId();
    }

    /**
     * 判断当前用户是否为超级管理员。
     */
    public static boolean isAdmin() {
        SessionUser sessionUser = UserContext.getContext();
        if (sessionUser == null || sessionUser.getRoles() == null) {
            return false;
        }
        return sessionUser.getRoles().contains(Constants.SUPER_ADMIN_ROLE);
    }

    /**
     * 判断是否拥有指定权限（超级管理员与通配权限直接放行）。
     */
    public static boolean hasPermission(String permissionCode) {
        SessionUser sessionUser = UserContext.getContext();
        if (sessionUser == null) {
            return false;
        }
        if (isAdmin()) {
            return true;
        }
        Set<String> permissions = sessionUser.getPermissions();
        return permissions != null
                && (permissions.contains(Constants.ALL_PERMISSION)
                || permissions.contains(permissionCode));
    }

    /**
     * 判断是否拥有给定权限中的任意一个。
     */
    public static boolean hasAnyPermission(String[] permissionCodes) {
        if (permissionCodes == null || permissionCodes.length == 0) {
            return true;
        }
        for (String permissionCode : permissionCodes) {
            if (hasPermission(permissionCode)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断是否拥有全部给定权限。
     */
    public static boolean hasAllPermissions(String[] permissionCodes) {
        if (permissionCodes == null || permissionCodes.length == 0) {
            return true;
        }
        for (String permissionCode : permissionCodes) {
            if (!hasPermission(permissionCode)) {
                return false;
            }
        }
        return true;
    }

    /**
     * 判断是否拥有指定角色。
     */
    public static boolean hasRole(String roleCode) {
        SessionUser sessionUser = UserContext.getContext();
        if (sessionUser == null) {
            return false;
        }
        if (isAdmin()) {
            return true;
        }
        Set<String> roles = sessionUser.getRoles();
        return roles != null && roles.contains(roleCode);
    }

    /**
     * 判断是否拥有给定角色中的任意一个。
     */
    public static boolean hasAnyRole(String[] roleCodes) {
        if (roleCodes == null || roleCodes.length == 0) {
            return true;
        }
        for (String roleCode : roleCodes) {
            if (hasRole(roleCode)) {
                return true;
            }
        }
        return false;
    }
}
