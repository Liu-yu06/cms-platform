package com.cms.common;

/**
 * 系统级异常。
 * <p>
 * 用于不可预期的基础设施故障（IO、反射、序列化等），
 * 区别于业务规则异常，统一按 500 处理。
 *
 * @author cms-team
 */
public class SystemException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** 异常对应的状态码 */
    private final int code;

    public SystemException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }

    public SystemException(ResultCode resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
    }

    public SystemException(ResultCode resultCode, String message, Throwable cause) {
        super(message, cause);
        this.code = resultCode.getCode();
    }

    public SystemException(ResultCode resultCode, Throwable cause) {
        super(resultCode.getMessage(), cause);
        this.code = resultCode.getCode();
    }

    public SystemException(String message, Throwable cause) {
        super(message, cause);
        this.code = ResultCode.SERVER_ERROR.getCode();
    }

    public int getCode() {
        return code;
    }
}
