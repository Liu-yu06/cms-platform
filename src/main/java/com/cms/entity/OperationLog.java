package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 系统操作日志实体，对应表 sys_operation_log。
 * <p>
 * 继承审计基类，其中 status 字段在本表语义为执行结果：0 正常，1 异常。
 *
 * @author cms-team
 */
@TableName("sys_operation_log")
public class OperationLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 日志标题 / 功能模块 */
    @TableField("title")
    private String title;

    /** 业务类型编码（参见 LogBusinessTypeEnum） */
    @TableField("business_type")
    private Integer businessType;

    /** 目标类与方法全限定签名 */
    @TableField("method")
    private String method;

    /** HTTP 请求方式 */
    @TableField("request_method")
    private String requestMethod;

    /** 请求 URL */
    @TableField("request_url")
    private String requestUrl;

    /** 请求参数 JSON */
    @TableField("request_param")
    private String requestParam;

    /** 响应结果 JSON 摘要 */
    @TableField("response_result")
    private String responseResult;

    /** 操作人 IP */
    @TableField("oper_ip")
    private String operIp;

    /** 操作人 ID */
    @TableField("oper_user_id")
    private Long operUserId;

    /** 操作人账号 */
    @TableField("oper_user_name")
    private String operUserName;

    /** 耗时（毫秒） */
    @TableField("cost_time")
    private Long costTime;

    /** 异常信息摘要 */
    @TableField("error_msg")
    private String errorMsg;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getBusinessType() {
        return businessType;
    }

    public void setBusinessType(Integer businessType) {
        this.businessType = businessType;
    }

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getRequestUrl() {
        return requestUrl;
    }

    public void setRequestUrl(String requestUrl) {
        this.requestUrl = requestUrl;
    }

    public String getRequestParam() {
        return requestParam;
    }

    public void setRequestParam(String requestParam) {
        this.requestParam = requestParam;
    }

    public String getResponseResult() {
        return responseResult;
    }

    public void setResponseResult(String responseResult) {
        this.responseResult = responseResult;
    }

    public String getOperIp() {
        return operIp;
    }

    public void setOperIp(String operIp) {
        this.operIp = operIp;
    }

    public Long getOperUserId() {
        return operUserId;
    }

    public void setOperUserId(Long operUserId) {
        this.operUserId = operUserId;
    }

    public String getOperUserName() {
        return operUserName;
    }

    public void setOperUserName(String operUserName) {
        this.operUserName = operUserName;
    }

    public Long getCostTime() {
        return costTime;
    }

    public void setCostTime(Long costTime) {
        this.costTime = costTime;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }
}
