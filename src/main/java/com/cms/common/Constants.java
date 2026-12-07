package com.cms.common;

/**
 * 系统级常量定义。
 *
 * @author cms-team
 */
public final class Constants {

    private Constants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }

    // ==================== Session 键 ====================

    /** Session 中保存当前登录用户的键 */
    public static final String SESSION_USER_KEY = "CMS_CURRENT_LOGIN_USER";

    /** Session 中保存权限标识集合的键 */
    public static final String SESSION_PERMISSION_KEY = "CMS_PERMISSION_CODE_SET";

    /** Session 中保存角色标识集合的键 */
    public static final String SESSION_ROLE_KEY = "CMS_ROLE_CODE_SET";

    // ==================== 权限与角色 ====================

    /** 超级管理员角色编码，拥有全部权限 */
    public static final String SUPER_ADMIN_ROLE = "admin";

    /** 通配权限标识 */
    public static final String ALL_PERMISSION = "*:*:*";

    // ==================== 分页默认值 ====================

    /** 默认页码 */
    public static final long DEFAULT_PAGE_NUM = 1L;

    /** 默认每页条数 */
    public static final long DEFAULT_PAGE_SIZE = 10L;

    /** 允许的最大每页条数 */
    public static final long MAX_PAGE_SIZE = 100L;

    // ==================== 通用状态 ====================

    /** 启用 / 正常 */
    public static final Integer STATUS_ENABLE = 1;

    /** 禁用 / 停用 */
    public static final Integer STATUS_DISABLE = 0;

    /** 未删除标记 */
    public static final Integer NOT_DELETED = 0;

    /** 已删除标记 */
    public static final Integer DELETED = 1;

    // ==================== 密码策略 ====================

    /** 密码加盐哈希迭代次数 */
    public static final int PASSWORD_HASH_ITERATIONS = 3;

    /** 盐值长度（字符） */
    public static final int SALT_LENGTH = 12;

    // ==================== 树形结构 ====================

    /** 根节点虚拟父级 ID */
    public static final Long ROOT_PARENT_ID = 0L;

    // ==================== 操作结果 ====================

    /** 操作日志：正常 */
    public static final Integer OPER_SUCCESS = 0;

    /** 操作日志：异常 */
    public static final Integer OPER_FAIL = 1;
}
