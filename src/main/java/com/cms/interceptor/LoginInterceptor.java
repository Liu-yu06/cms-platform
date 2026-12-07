package com.cms.interceptor;

import com.cms.common.Constants;
import com.cms.common.Result;
import com.cms.common.ResultCode;
import com.cms.common.SessionUser;
import com.cms.common.UserContext;
import com.cms.common.utils.WebUtils;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.net.URLEncoder;

/**
 * 登录状态拦截器。
 * <p>
 * 校验 Session 中是否存在登录用户：缺失时对 AJAX 请求返回 401 JSON，
 * 对页面请求重定向到登录页；校验通过后将用户写入线程上下文，
 * 请求结束时清理，避免线程复用导致身份串用。
 *
 * @author cms-team
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {

    private static final Logger LOGGER = Logger.getLogger(LoginInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        SessionUser sessionUser = session == null ? null
                : (SessionUser) session.getAttribute(Constants.SESSION_USER_KEY);

        if (sessionUser == null) {
            handleNotLogin(request, response);
            return false;
        }

        // 写入当前线程上下文，供后续组件获取操作人
        UserContext.setContext(sessionUser);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // 必须清理 ThreadLocal
        UserContext.clear();
    }

    /**
     * 区分 AJAX 与页面请求处理未登录场景。
     */
    private void handleNotLogin(HttpServletRequest request, HttpServletResponse response)
            throws Exception {
        if (WebUtils.expectsJson(request)) {
            WebUtils.writeJson(response, HttpServletResponse.SC_UNAUTHORIZED,
                    Result.error(ResultCode.UNAUTHORIZED));
        } else {
            String contextPath = request.getContextPath();
            String target = URLEncoder.encode(request.getRequestURI(), "UTF-8");
            LOGGER.debug("未登录访问被重定向：" + request.getRequestURI());
            response.sendRedirect(contextPath + "/login?redirect=" + target);
        }
    }
}
