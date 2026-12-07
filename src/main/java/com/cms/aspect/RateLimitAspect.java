package com.cms.aspect;

import com.cms.annotation.RateLimit;
import com.cms.common.BusinessException;
import com.cms.common.ResultCode;
import com.cms.common.SecurityUtils;
import com.cms.common.SessionUser;
import com.cms.common.utils.RateLimitUtils;
import com.cms.common.utils.ServletUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 接口限流切面。
 * <p>
 * 解析 {@link RateLimit} 注解的时间窗、阈值与限流维度，
 * 调用内存限流器判定，超出窗口配额的请求抛出服务不可用异常。
 *
 * @author cms-team
 */
@Aspect
@Component
@Order(30)
public class RateLimitAspect {

    /**
     * 环绕执行限流判定。
     */
    @Around("@annotation(annotation)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit annotation) throws Throwable {
        String key = buildLimitKey(joinPoint, annotation);
        boolean allowed = RateLimitUtils.tryAcquire(
                key, annotation.time(), annotation.count());
        if (!allowed) {
            throw new BusinessException(ResultCode.SERVICE_UNAVAILABLE,
                    "接口访问过于频繁，请在 " + annotation.time() + " 秒后重试");
        }
        return joinPoint.proceed();
    }

    /**
     * 按限流维度构建限流键。
     */
    private String buildLimitKey(ProceedingJoinPoint joinPoint, RateLimit annotation) {
        String base = "rate:" + joinPoint.getSignature().toShortString();
        RateLimit.LimitType type = annotation.limitType();
        if (type == RateLimit.LimitType.IP) {
            return base + ":ip:" + ServletUtils.getClientIp();
        }
        if (type == RateLimit.LimitType.USER) {
            SessionUser user = SecurityUtils.getLoginUser();
            String userId = user == null || user.getUserId() == null
                    ? "anonymous" : String.valueOf(user.getUserId());
            return base + ":user:" + userId;
        }
        return base + ":default";
    }
}
