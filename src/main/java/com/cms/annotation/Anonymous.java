package com.cms.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 匿名访问标记注解。
 * <p>
 * 标注在 Controller 方法或类上，表示该资源无需登录即可访问，
 * 供登录拦截器与安全组件识别放行；与统一的路径白名单互为补充，
 * 便于在代码内就地声明公开接口而无需集中维护拦截清单。
 *
 * @author cms-team
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Anonymous {
}
