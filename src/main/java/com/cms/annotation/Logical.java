package com.cms.annotation;

/**
 * 多权限 / 多角色校验时的逻辑关系。
 *
 * @author cms-team
 */
public enum Logical {

    /** 全部满足才放行 */
    AND,

    /** 满足任意一个即放行 */
    OR
}
