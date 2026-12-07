package com.cms.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口限流注解。
 * <p>
 * 标注在 Controller 方法上，由 {@code RateLimitAspect} 基于固定时间窗
 * 计数器判定，超过阈值的请求返回限流提示；支持按默认、IP、登录用户三种维度统计。
 *
 * @author cms-team
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {

    /**
     * 统计时间窗口（秒）。
     */
    int time() default 60;

    /**
     * 一个时间窗口内允许的最大访问次数。
     */
    int count() default 100;

    /**
     * 限流维度，默认按方法全局统计。
     */
    LimitType limitType() default LimitType.DEFAULT;

    /**
     * 限流维度枚举。
     */
    enum LimitType {
        /** 按方法全局统计 */
        DEFAULT,
        /** 按客户端 IP 统计 */
        IP,
        /** 按登录用户统计 */
        USER
    }
}
