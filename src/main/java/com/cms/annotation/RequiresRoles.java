package com.cms.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口角色校验注解。
 * <p>
 * 由 PermissionAspect 统一拦截，判定当前用户是否具备指定角色，
 * 超级管理员默认通过。
 *
 * @author cms-team
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresRoles {

    /**
     * 角色编码集合。
     */
    String[] value();

    /**
     * 多角色逻辑关系，默认满足任意一个。
     */
    Logical logical() default Logical.OR;
}
