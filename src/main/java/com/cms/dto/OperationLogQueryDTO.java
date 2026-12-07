package com.cms.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志条件分页查询入参。
 * <p>
 * 运维监控场景使用，全部条件均为选填，按创建时间倒序展示。
 *
 * @author cms-customer-domain
 */
public class OperationLogQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，从 1 开始 */
    private Long pageNum;

    /** 每页条数 */
    private Long pageSize;

    /** 日志标题 / 功能模块模糊匹配 */
    private String title;

    /** 业务类型：0-9 */
    private Integer businessType;

    /** 操作人账号模糊匹配 */
    private String operUserName;

    /** 请求方式：GET / POST / PUT / DELETE */
    private String requestMethod;

    /** 执行结果：0 正常 1 异常 */
    private Integer status;

    /** 操作时间区间起 */
    private Date createTimeStart;

    /** 操作时间区间止 */
    private Date createTimeEnd;

    public Long getPageNum() {
        return pageNum;
    }

    public void setPageNum(Long pageNum) {
        this.pageNum = pageNum;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public void setPageSize(Long pageSize) {
        this.pageSize = pageSize;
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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTimeStart() {
        return createTimeStart;
    }

    public void setCreateTimeStart(Date createTimeStart) {
        this.createTimeStart = createTimeStart;
    }

    public Date getCreateTimeEnd() {
        return createTimeEnd;
    }

    public void setCreateTimeEnd(Date createTimeEnd) {
        this.createTimeEnd = createTimeEnd;
    }
}
