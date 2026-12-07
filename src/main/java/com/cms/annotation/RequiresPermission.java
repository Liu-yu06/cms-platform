package com.cms.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口细粒度权限校验注解。
 * <p>
 * 标注在 Controller 方法或类上，由 PermissionAspect 切面拦截，
 * 依据当前登录用户的权限标识集合进行判定，未通过抛出 403 业务异常。
 *
 * @author cms-team
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /**
     * 需要校验的权限标识，例如 {@code article:publish}。
     */
    String[] value();

    /**
     * 多个权限之间的逻辑关系，默认全部满足。
     */
    Logical logical() default Logical.AND;
}
