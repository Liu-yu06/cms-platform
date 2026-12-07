package com.cms.aspect;

import com.cms.common.utils.JsonUtils;
import org.apache.log4j.Logger;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Web 请求日志切面。
 * <p>
 * 统一环绕 Controller 层，记录请求方法签名、入参、返回结果与耗时，
 * 异常时记录错误信息并原样抛出，便于通过日志还原一次请求的完整链路。
 * 与落库的操作日志不同，本切面输出到日志文件，面向开发排障。
 * 切面优先级为 10，位于权限、限流等切面最外层，被拒绝的请求同样会被记录。
 * 各切面的顺序约定：WebLog(10) → Permission(20) → RateLimit(30)
 * → RepeatSubmit(40) → DataScope(50) → OperationLog(60)，数值越小越靠外。
 *
 * @author cms-team
 */
@Aspect
@Component
@Order(10)
public class WebLogAspect {

    private static final Logger LOGGER = Logger.getLogger(WebLogAspect.class);

    /** 日志参数最大打印长度，避免超长报文刷屏 */
    private static final int ARG_MAX_LENGTH = 1000;

    /**
     * 切入全部 Controller 方法。
     */
    @Pointcut("execution(* com.cms.controller..*.*(..))")
    public void webPointcut() {
    }

    /**
     * 环绕打印请求与响应日志。
     */
    @Around("webPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        LOGGER.info("[WEB-REQ] " + method + " 入参：" + safeArgs(joinPoint.getArgs()));
        try {
            Object result = joinPoint.proceed();
            LOGGER.info("[WEB-RESP] " + method + " 耗时："
                    + (System.currentTimeMillis() - start) + "ms");
            return result;
        } catch (Throwable ex) {
            LOGGER.error("[WEB-ERR] " + method + " 耗时："
                    + (System.currentTimeMillis() - start) + "ms 异常：" + ex.getMessage());
            throw ex;
        }
    }

    /**
     * 安全压缩参数文本，控制日志长度。
     */
    private String safeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }
        String text = JsonUtils.toJsonQuietForLog(Arrays.asList(args));
        if (text.length() <= ARG_MAX_LENGTH) {
            return text;
        }
        return text.substring(0, ARG_MAX_LENGTH) + "...";
    }
}
