package com.cms.annotation;

import com.cms.common.enums.LogBusinessTypeEnum;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 操作日志注解。
 * <p>
 * 标注在 Controller 方法上，由 OperationLogAspect 切面解析，
 * 自动记录操作人、模块、业务类型、请求参数、IP、耗时与执行结果并落库。
 *
 * @author cms-team
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 日志标题 / 所属模块名称。
     */
    String title() default "";

    /**
     * 业务操作类型，默认其它。
     */
    LogBusinessTypeEnum businessType() default LogBusinessTypeEnum.OTHER;

    /**
     * 是否记录请求参数。
     */
    boolean recordParam() default true;

    /**
     * 是否记录响应结果。
     */
    boolean recordResult() default false;
}
