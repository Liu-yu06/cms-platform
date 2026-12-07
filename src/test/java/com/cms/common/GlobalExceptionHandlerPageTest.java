package com.cms.common;

import com.cms.controller.CustomerController;
import com.cms.controller.page.SystemPageController;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.method.HandlerMethod;

import java.lang.reflect.Method;

/**
 * 全局异常处理器的页面越权行为测试。
 * <p>
 * 页面控制器抛出的 403 业务异常应以 403 状态码转发到提示页，
 * 接口控制器与其他业务码仍返回统一 Result 结构。
 */
public class GlobalExceptionHandlerPageTest {

    /** 与处理器约定的 403 提示页路径 */
    private static final String FORBIDDEN_PAGE = "/WEB-INF/views/common/403.jsp";

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    /**
     * 构造处理器方法描述。
     */
    private HandlerMethod handlerMethod(Object bean, Class<?> type, String methodName,
                                        Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = type.getMethod(methodName, parameterTypes);
        return new HandlerMethod(bean, method);
    }

    @Test
    public void testPageForbiddenForwardsTo403Page() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        HandlerMethod pageMethod = handlerMethod(new SystemPageController(null, null, null),
                SystemPageController.class, "users", com.cms.dto.UserQueryDTO.class, Model.class);
        Result<Void> result = handler.handleBusinessException(
                new BusinessException(ResultCode.FORBIDDEN, "缺少权限标识"), pageMethod, request, response);
        Assert.assertNull("页面越权时不再返回 Result", result);
        Assert.assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());
        Assert.assertEquals("应转发到 403 提示页", FORBIDDEN_PAGE, response.getForwardedUrl());
    }

    @Test
    public void testApiForbiddenStillReturnsResult() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        HandlerMethod apiMethod = handlerMethod(new CustomerController(),
                CustomerController.class, "list", com.cms.dto.CustomerQueryDTO.class);
        Result<?> result = handler.handleBusinessException(
                new BusinessException(ResultCode.FORBIDDEN, "缺少权限标识"), apiMethod, request, response);
        Assert.assertTrue("接口越权应返回 Result", result instanceof Result);
        Assert.assertEquals(ResultCode.FORBIDDEN.getCode(), result.getCode());
        Assert.assertEquals(HttpStatus.OK.value(), response.getStatus());
        Assert.assertNull(response.getForwardedUrl());
    }

    @Test
    public void testPageOtherBusinessCodeStillReturnsResult() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        HandlerMethod pageMethod = handlerMethod(new SystemPageController(null, null, null),
                SystemPageController.class, "users", com.cms.dto.UserQueryDTO.class, Model.class);
        Result<?> result = handler.handleBusinessException(
                new BusinessException(ResultCode.PARAM_ERROR, "参数错误"), pageMethod, request, response);
        Assert.assertTrue(result instanceof Result);
        Assert.assertEquals(HttpStatus.OK.value(), response.getStatus());
        Assert.assertNull(response.getForwardedUrl());
    }

    @Test
    public void testMissingHandlerMethodReturnsResult() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        Result<?> result = handler.handleBusinessException(
                new BusinessException(ResultCode.FORBIDDEN, "缺少权限标识"), null, request, response);
        Assert.assertTrue(result instanceof Result);
        Assert.assertEquals(HttpStatus.OK.value(), response.getStatus());
    }
}
