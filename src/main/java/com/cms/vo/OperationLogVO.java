package com.cms.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志列表视图对象。
 * <p>
 * 列表展示时对请求参数 JSON 中的手机号等敏感信息做脱敏处理；
 * 异常日志保留错误摘要，便于运维定位问题。
 *
 * @author cms-customer-domain
 */
public class OperationLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 日志主键 */
    private Long id;

    /** 功能模块 / 标题 */
    private String title;

    /** 业务类型编码：0-9 */
    private Integer businessType;

    /** 业务类型中文名 */
    private String businessTypeName;

    /** 类与方法签名 */
    private String method;

    /** HTTP 请求方式 */
    private String requestMethod;

    /** 请求 URL */
    private String requestUrl;

    /** 请求参数 JSON（已脱敏） */
    private String requestParam;

    /** 操作人 IP */
    private String operIp;

    /** 操作人用户 ID */
    private Long operUserId;

    /** 操作人账号 */
    private String operUserName;

    /** 耗时（毫秒） */
    private Long costTime;

    /** 执行结果：0 正常 1 异常 */
    private Integer status;

    /** 执行结果中文名 */
    private String statusName;

    /** 异常信息摘要 */
    private String errorMsg;

    /** 操作时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public String getBusinessTypeName() {
        return businessTypeName;
    }

    public void setBusinessTypeName(String businessTypeName) {
        this.businessTypeName = businessTypeName;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
