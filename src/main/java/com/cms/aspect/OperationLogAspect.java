package com.cms.aspect;

import com.cms.annotation.Log;
import com.cms.common.UserContext;
import com.cms.common.utils.IpUtils;
import com.cms.common.utils.JsonUtils;
import com.cms.common.utils.StringUtils;
import com.cms.entity.OperationLog;
import com.cms.service.LogWriterService;
import org.apache.log4j.Logger;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

/**
 * 操作日志切面。
 * <p>
 * 拦截标注 {@link Log} 的方法，自动采集请求上下文、操作人、参数、
 * 耗时、结果或异常信息并写入 sys_operation_log；日志自身故障不影响主业务。
 *
 * @author cms-team
 */
@Aspect
@Component
@Order(60)
public class OperationLogAspect {

    private static final Logger LOGGER = Logger.getLogger(OperationLogAspect.class);

    /** 参数与结果落库的最大长度，超出截断，防止超长文本撑爆字段 */
    private static final int PARAM_MAX_LENGTH = 4000;
    private static final int RESULT_MAX_LENGTH = 2000;
    private static final int ERROR_MAX_LENGTH = 2000;

    private final LogWriterService logWriterService;

    /**
     * 构造器注入日志异步落库服务。
     *
     * @param logWriterService 日志异步落库服务
     */
    public OperationLogAspect(LogWriterService logWriterService) {
        this.logWriterService = logWriterService;
    }

    /**
     * 环绕带 @Log 注解的方法完成日志采集。
     */
    @Around("@annotation(logAnnotation)")
    public Object recordOperation(ProceedingJoinPoint joinPoint, Log logAnnotation) throws Throwable {
        long startTime = System.currentTimeMillis();
        OperationLog logEntity = buildBaseLog(joinPoint, logAnnotation);

        Object result = null;
        Throwable thrown = null;
        try {
            result = joinPoint.proceed();
            return result;
        } catch (Throwable ex) {
            thrown = ex;
            logEntity.setStatus(1);
            logEntity.setErrorMsg(truncate(buildExceptionSummary(ex), ERROR_MAX_LENGTH));
            throw ex;
        } finally {
            logEntity.setCostTime(System.currentTimeMillis() - startTime);
            fillPayload(logEntity, logAnnotation, joinPoint, result);
            // 派发前在请求线程内固定审计字段：异步线程不持有 UserContext
            logEntity.setCreateBy(logEntity.getOperUserId() == null ? 0L : logEntity.getOperUserId());
            logEntity.setUpdateBy(logEntity.getCreateBy());
            // 旁路异步落库：不占用请求线程等待磁盘 I/O，也不随业务事务回滚
            logWriterService.saveOperationLog(logEntity);
        }
    }

    /**
     * 构建日志基础信息：模块、方法签名、请求信息、操作人。
     */
    private OperationLog buildBaseLog(ProceedingJoinPoint joinPoint, Log logAnnotation) {
        OperationLog logEntity = new OperationLog();
        logEntity.setTitle(logAnnotation.title());
        logEntity.setBusinessType(logAnnotation.businessType().getCode());
        logEntity.setStatus(0);
        logEntity.setDeleted(0);

        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String fullMethod = signature.getDeclaringTypeName() + "#" + signature.getName();
        logEntity.setMethod(fullMethod);

        HttpServletRequest request = resolveCurrentRequest();
        if (request != null) {
            logEntity.setRequestMethod(request.getMethod());
            logEntity.setRequestUrl(request.getRequestURI());
            logEntity.setOperIp(IpUtils.getClientIp(request));
        }

        logEntity.setOperUserId(UserContext.getUserId());
        logEntity.setOperUserName(UserContext.getUsername());
        logEntity.setCreateTime(new Date());
        return logEntity;
    }

    /**
     * 填充请求参数与响应结果。
     */
    private void fillPayload(OperationLog logEntity, Log logAnnotation,
                             ProceedingJoinPoint joinPoint, Object result) {
        if (logAnnotation.recordParam()) {
            String paramJson = toJsonSafely(JsonUtils.sanitizeForLog(joinPoint.getArgs()));
            logEntity.setRequestParam(truncate(paramJson, PARAM_MAX_LENGTH));
        }
        if (logAnnotation.recordResult() && result != null) {
            String resultJson = toJsonSafely(JsonUtils.sanitizeForLog(result));
            logEntity.setResponseResult(truncate(resultJson, RESULT_MAX_LENGTH));
        }
    }

    /**
     * 安全压缩对象为 JSON，失败返回占位文本。
     */
    private String toJsonSafely(Object target) {
        try {
            return JsonUtils.toJsonQuiet(target);
        } catch (Exception e) {
            LOGGER.warn("操作日志参数序列化失败：" + e.getMessage());
            return null;
        }
    }

    /**
     * 从 RequestContextHolder 获取当前请求，非 Web 线程返回 null。
     */
    private HttpServletRequest resolveCurrentRequest() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes == null ? null : attributes.getRequest();
    }

    /**
     * 组装异常摘要：异常类型 + message。
     */
    private String buildExceptionSummary(Throwable throwable) {
        return throwable.getClass().getName() + ": " + throwable.getMessage();
    }

    /**
     * 字符串超长截断并追加省略标记。
     */
    private String truncate(String text, int maxLength) {
        if (StringUtils.isBlank(text) || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }
}
