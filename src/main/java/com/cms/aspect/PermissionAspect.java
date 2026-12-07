package com.cms.aspect;

import com.cms.annotation.Logical;
import com.cms.annotation.RequiresPermission;
import com.cms.annotation.RequiresRoles;
import com.cms.common.BusinessException;
import com.cms.common.ResultCode;
import com.cms.common.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * 权限与角色校验切面。
 * <p>
 * 统一拦截 controller 包下的方法，解析方法级与类级的
 * {@link RequiresPermission}、{@link RequiresRoles} 注解，
 * 基于当前会话用户完成判定，未通过抛出 403 业务异常。
 *
 * @author cms-team
 */
@Aspect
@Component
@Order(20)
public class PermissionAspect {

    /**
     * 环绕 Controller 全部方法执行鉴权。
     */
    @Around("execution(* com.cms.controller..*.*(..))")
    public Object authorize(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Class<?> targetClass = joinPoint.getTarget().getClass();

        checkPermissionAnnotation(method, targetClass);
        checkRoleAnnotation(method, targetClass);

        return joinPoint.proceed();
    }

    /**
     * 解析并校验权限注解，方法级优先，缺失时回退类级。
     */
    private void checkPermissionAnnotation(Method method, Class<?> targetClass) {
        RequiresPermission annotation = method.getAnnotation(RequiresPermission.class);
        if (annotation == null) {
            annotation = targetClass.getAnnotation(RequiresPermission.class);
        }
        if (annotation == null) {
            return;
        }
        String[] requiredPermissions = annotation.value();
        boolean passed = annotation.logical() == Logical.AND
                ? SecurityUtils.hasAllPermissions(requiredPermissions)
                : SecurityUtils.hasAnyPermission(requiredPermissions);
        if (!passed) {
            throw new BusinessException(ResultCode.FORBIDDEN,
                    "缺少权限标识：" + Arrays.toString(requiredPermissions));
        }
    }

    /**
     * 解析并校验角色注解。
     */
    private void checkRoleAnnotation(Method method, Class<?> targetClass) {
        RequiresRoles annotation = method.getAnnotation(RequiresRoles.class);
        if (annotation == null) {
            annotation = targetClass.getAnnotation(RequiresRoles.class);
        }
        if (annotation == null) {
            return;
        }
        String[] requiredRoles = annotation.value();
        boolean passed = annotation.logical() == Logical.AND
                ? hasAllRoles(requiredRoles)
                : SecurityUtils.hasAnyRole(requiredRoles);
        if (!passed) {
            throw new BusinessException(ResultCode.FORBIDDEN,
                    "缺少所需角色：" + Arrays.toString(requiredRoles));
        }
    }

    /**
     * 全部角色满足判定。
     */
    private boolean hasAllRoles(String[] roleCodes) {
        for (String roleCode : roleCodes) {
            if (!SecurityUtils.hasRole(roleCode)) {
                return false;
            }
        }
        return true;
    }
}
