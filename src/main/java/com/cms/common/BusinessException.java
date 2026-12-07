package com.cms.common;

/**
 * 业务异常。
 * <p>
 * 用于可预期的业务规则违反场景，携带统一状态码，
 * 由全局异常处理器转换为标准响应结构。
 *
 * @author cms-team
 */
public class BusinessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 异常对应的业务状态码 */
    private final int code;

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public BusinessException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public BusinessException(ResultCode resultCode, Throwable cause) {
        super(resultCode.getMessage(), cause);
        this.code = resultCode.getCode();
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(ResultCode resultCode, String message, Throwable cause) {
        super(message, cause);
        this.code = resultCode.getCode();
    }

    public int getCode() {
        return code;
    }
}
