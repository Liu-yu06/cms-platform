package com.cms.common;

/**
 * 统一响应状态码枚举。
 * <p>
 * 编码规则：HTTP 标准状态码沿用 2xx/4xx/5xx；
 * 业务自定义状态码统一使用 1xxx 段，便于前端区分处理。
 *
 * @author cms-team
 */
public enum ResultCode {

    /** 成功状态 */
    SUCCESS(200, "操作成功"),
    CREATED(201, "资源创建成功"),
    NO_CONTENT(204, "操作执行成功，无返回内容"),

    /** 客户端错误 */
    PARAM_ERROR(400, "请求参数校验失败"),
    UNAUTHORIZED(401, "未登录或登录状态已过期"),
    FORBIDDEN(403, "没有该资源的访问权限"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不被支持"),
    CONFLICT(409, "资源状态冲突，操作被拒绝"),

    /** 服务端错误 */
    SERVER_ERROR(500, "系统内部繁忙，请稍后再试"),
    BAD_GATEWAY(502, "上游服务响应异常"),
    SERVICE_UNAVAILABLE(503, "服务暂时不可用"),

    /** 业务自定义状态码 */
    BUSINESS_ERROR(1001, "业务处理失败"),
    LOGIN_FAILED(1002, "用户名或密码错误"),
    ACCOUNT_DISABLED(1003, "账号已被停用，请联系管理员"),
    REPEAT_SUBMIT(1004, "请求提交过于频繁，请勿重复操作"),
    DATA_IN_USE(1005, "数据正被其他资源引用，无法删除"),
    AUDIT_REJECTED(1006, "内容审核未通过"),
    ILLEGAL_SORT_FIELD(1007, "检测到非法排序字段，请求已拒绝"),
    OLD_PASSWORD_ERROR(1008, "原密码校验不正确"),
    CUSTOMER_LOCKED(1009, "客户已被锁定，暂不允许变更"),
    STOCK_NOT_ENOUGH(1010, "可用资源不足，操作未完成");

    /** 状态码 */
    private final int code;

    /** 提示信息 */
    private final String message;

    ResultCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
