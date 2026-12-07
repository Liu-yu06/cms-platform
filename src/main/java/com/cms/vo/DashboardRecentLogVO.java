package com.cms.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 仪表盘「最新操作」视图对象。
 * <p>
 * 运维监控首页展示最近若干条操作，字段精简。
 *
 * @author cms-customer-domain
 */
public class DashboardRecentLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 日志主键 */
    private Long id;

    /** 功能模块标题 */
    private String title;

    /** 业务类型中文名 */
    private String businessTypeName;

    /** 操作人账号 */
    private String operUserName;

    /** 请求方式 */
    private String requestMethod;

    /** 请求 URL */
    private String requestUrl;

    /** 执行结果：0 正常 1 异常 */
    private Integer status;

    /** 耗时（毫秒） */
    private Long costTime;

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

    public String getBusinessTypeName() {
        return businessTypeName;
    }

    public void setBusinessTypeName(String businessTypeName) {
        this.businessTypeName = businessTypeName;
    }

    public String getOperUserName() {
        return operUserName;
    }

    public void setOperUserName(String operUserName) {
        this.operUserName = operUserName;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getCostTime() {
        return costTime;
    }

    public void setCostTime(Long costTime) {
        this.costTime = costTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
