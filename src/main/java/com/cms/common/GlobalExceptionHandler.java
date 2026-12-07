package com.cms.common;

import org.apache.log4j.Logger;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.io.IOException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器。
 * <p>
 * 集中捕获 Controller 层抛出的各类异常，转换为统一 Result 结构（页面越权时以 403 交由容器渲染提示页），
 * 避免异常堆栈直接暴露给前端，同时保留服务端日志便于排查。
 *
 * @author cms-team
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务规则异常。
     * <p>
     * 页面控制器抛出的权限异常以 403 状态码转发到提示页，
     * 其余情况返回统一 Result 结构。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException ex, HandlerMethod handlerMethod,
                                                HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        LOGGER.warn("业务处理异常：code=" + ex.getCode() + "，message=" + ex.getMessage());
        if (ex.getCode() == ResultCode.FORBIDDEN.getCode() && isPageController(handlerMethod)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            request.getRequestDispatcher(PAGE_FORBIDDEN_VIEW).forward(request, response);
            return null;
        }
        return Result.error(ex.getCode(), ex.getMessage());
    }

    /**
     * 系统级异常。
     */
    @ExceptionHandler(SystemException.class)
    public Result<Void> handleSystemException(SystemException ex) {
        LOGGER.error("系统异常：" + ex.getMessage(), ex);
        return Result.error(ex.getCode(), ex.getMessage());
    }

    /**
     * 请求体 @Valid 校验失败。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("；"));
        LOGGER.warn("参数校验失败：" + message);
        return Result.error(ResultCode.PARAM_ERROR, message);
    }

    /**
     * 表单参数绑定校验失败。
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(this::formatFieldError)
                .collect(Collectors.joining("；"));
        LOGGER.warn("参数绑定失败：" + message);
        return Result.error(ResultCode.PARAM_ERROR, message);
    }

    /**
     * 方法级约束（@RequestParam + @Validated）校验失败。
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("；"));
        LOGGER.warn("约束校验失败：" + message);
        return Result.error(ResultCode.PARAM_ERROR, message);
    }

    /**
     * 请求体缺失或无法解析。
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        LOGGER.warn("请求体解析失败：" + ex.getMessage());
        return Result.error(ResultCode.PARAM_ERROR, "请求体格式错误或为空");
    }

    /**
     * 缺少必填请求参数。
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMissingParameter(MissingServletRequestParameterException ex) {
        String message = "缺少必填参数：" + ex.getParameterName();
        LOGGER.warn(message);
        return Result.error(ResultCode.PARAM_ERROR, message);
    }

    /**
     * 请求方法不支持。
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public Result<Void> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        LOGGER.warn("请求方法不支持：" + ex.getMethod());
        return Result.error(ResultCode.METHOD_NOT_ALLOWED,
                "不支持的请求方法：" + ex.getMethod());
    }

    /**
     * 非法参数异常兜底。
     */
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleIllegalArgument(IllegalArgumentException ex) {
        LOGGER.warn("非法参数：" + ex.getMessage());
        return Result.error(ResultCode.PARAM_ERROR, ex.getMessage());
    }

    /**
     * 未捕获异常兜底，防止堆栈外泄。
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception ex) {
        LOGGER.error("未捕获的系统异常：" + ex.getMessage(), ex);
        return Result.error(ResultCode.SERVER_ERROR);
    }

    /**
     * 页面控制器所在的包。
     */
    private static final String PAGE_CONTROLLER_PACKAGE = "com.cms.controller.page";

    /**
     * 页面越权时展示的提示页。
     */
    private static final String PAGE_FORBIDDEN_VIEW = "/WEB-INF/views/common/403.jsp";

    /**
     * 判断异常是否出自页面控制器（返回视图的控制器）。
     */
    private boolean isPageController(HandlerMethod handlerMethod) {
        if (handlerMethod == null || handlerMethod.getBeanType() == null) {
            return false;
        }
        Package beanPackage = handlerMethod.getBeanType().getPackage();
        return beanPackage != null && PAGE_CONTROLLER_PACKAGE.equals(beanPackage.getName());
    }

    /**
     * 格式化字段校验错误信息。
     */
    private String formatFieldError(FieldError fieldError) {
        return fieldError.getField() + " " + fieldError.getDefaultMessage();
    }
}
