package com.cms.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 防重复提交注解。
 * <p>
 * 标注在 Controller 方法上，由 {@code RepeatSubmitAspect} 解析，
 * 在指定间隔内对同一用户、同一请求参数指纹的重复请求直接拦截，
 * 用于避免因网络抖动、用户连续点击导致的重复落库。
 *
 * @author cms-team
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RepeatSubmit {

    /**
     * 两次相同请求允许的最小间隔（毫秒），间隔内重复提交将被拒绝。
     */
    long interval() default 5000L;

    /**
     * 触发拦截时返回给调用方的提示信息。
     */
    String message() default "请求提交过于频繁，请勿重复操作";

    /**
     * 是否将请求体纳入指纹计算，关闭后仅依据路径与当前用户判定。
     */
    boolean includeParams() default true;
}
