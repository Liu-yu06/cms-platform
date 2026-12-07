package com.cms.aspect;

import com.cms.annotation.DataScope;
import com.cms.common.DataScopeHolder;
import com.cms.common.DataScopeParam;
import com.cms.common.SecurityUtils;
import com.cms.common.SessionUser;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 数据范围切面。
 * <p>
 * 拦截带 {@link DataScope} 的 Service 方法，根据当前登录用户的身份
 * 组装 {@link DataScopeParam} 并写入 {@link DataScopeHolder}，
 * 供 Mapper 动态 SQL 拼接行级过滤条件；请求结束后清理上下文。
 *
 * @author cms-team
 */
@Aspect
@Component
@Order(50)
public class DataScopeAspect {

    /**
     * 环绕处理数据范围注入。
     */
    @Around("@annotation(annotation)")
    public Object around(ProceedingJoinPoint joinPoint, DataScope annotation) throws Throwable {
        try {
            DataScopeParam param = buildParam(annotation);
            DataScopeHolder.set(param);
            return joinPoint.proceed();
        } finally {
            DataScopeHolder.clear();
        }
    }

    /**
     * 根据当前用户与注解构建数据范围参数。
     */
    private DataScopeParam buildParam(DataScope annotation) {
        DataScopeParam param = new DataScopeParam();
        param.setDeptAlias(annotation.deptAlias());
        param.setUserAlias(annotation.userAlias());
        param.setDeptField(annotation.deptField());
        param.setUserField(annotation.userField());
        param.setEnableSelf(annotation.enableSelf());

        SessionUser user = SecurityUtils.getLoginUser();
        if (user == null) {
            // 无会话上下文时不做限制，交由登录拦截器在更外层保证
            param.setScopeType(DataScopeParam.ScopeType.ALL);
            return param;
        }

        param.setUserId(user.getUserId());
        if (SecurityUtils.isAdmin()) {
            param.setScopeType(DataScopeParam.ScopeType.ALL);
        } else {
            // 当前用户模型无部门 ID，统一走仅本人范围；引入部门表后可扩展为部门范围
            param.setDeptId(null);
            param.setScopeType(DataScopeParam.ScopeType.SELF);
        }
        return param;
    }
}
