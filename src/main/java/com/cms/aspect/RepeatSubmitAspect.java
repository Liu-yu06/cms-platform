package com.cms.aspect;

import com.cms.annotation.RepeatSubmit;
import com.cms.common.BusinessException;
import com.cms.common.ResultCode;
import com.cms.common.SecurityUtils;
import com.cms.common.SessionUser;
import com.cms.common.utils.JsonUtils;
import com.cms.common.utils.RepeatSubmitUtils;
import com.cms.common.utils.ServletUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;

/**
 * 防重复提交切面。
 * <p>
 * 拦截带 {@link RepeatSubmit} 的方法，结合当前用户、请求路径与参数指纹
 * 判定重复请求，命中则抛出重复提交异常，阻止后续业务执行。
 *
 * @author cms-team
 */
@Aspect
@Component
@Order(40)
public class RepeatSubmitAspect {

    /**
     * 环绕处理重复提交校验。
     */
    @Around("@annotation(annotation)")
    public Object around(ProceedingJoinPoint joinPoint, RepeatSubmit annotation) throws Throwable {
        HttpServletRequest request = ServletUtils.getRequest();
        String identity = resolveIdentity(request);
        String uri = request == null ? joinPoint.getSignature().toShortString()
                : request.getRequestURI();
        String payload = annotation.includeParams()
                ? JsonUtils.toJsonQuiet(joinPoint.getArgs()) : "";

        boolean repeated = RepeatSubmitUtils.isRepeat(
                identity, uri, payload, annotation.interval());
        if (repeated) {
            throw new BusinessException(ResultCode.REPEAT_SUBMIT, annotation.message());
        }
        return joinPoint.proceed();
    }

    /**
     * 解析请求身份：优先登录用户 ID，未登录退化为会话标识。
     */
    private String resolveIdentity(HttpServletRequest request) {
        SessionUser sessionUser = SecurityUtils.getLoginUser();
        if (sessionUser != null && sessionUser.getUserId() != null) {
            return "u:" + sessionUser.getUserId();
        }
        if (request != null) {
            return "s:" + request.getSession(true).getId();
        }
        return "anonymous";
    }
}
