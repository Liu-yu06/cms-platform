package com.cms.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 跟进记录分页查询入参。
 *
 * @author cms-customer-domain
 */
public class ContactRecordQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，从 1 开始 */
    private Long pageNum;

    /** 每页条数 */
    private Long pageSize;

    /** 按客户 ID 过滤 */
    private Long customerId;

    /** 按跟进方式过滤：1-6 */
    private Integer contactType;

    /** 按跟进人 ID 过滤 */
    private Long contactUserId;

    /** 按跟进结果过滤：1 有效 2 无效 3 待跟进 */
    private Integer resultStatus;

    /** 跟进时间区间起 */
    private Date contactTimeStart;

    /** 跟进时间区间止 */
    private Date contactTimeEnd;

    /** 关键字，模糊匹配跟进主题与详情 */
    private String keyword;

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

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Integer getContactType() {
        return contactType;
    }

    public void setContactType(Integer contactType) {
        this.contactType = contactType;
    }

    public Long getContactUserId() {
        return contactUserId;
    }

    public void setContactUserId(Long contactUserId) {
        this.contactUserId = contactUserId;
    }

    public Integer getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(Integer resultStatus) {
        this.resultStatus = resultStatus;
    }

    public Date getContactTimeStart() {
        return contactTimeStart;
    }

    public void setContactTimeStart(Date contactTimeStart) {
        this.contactTimeStart = contactTimeStart;
    }

    public Date getContactTimeEnd() {
        return contactTimeEnd;
    }

    public void setContactTimeEnd(Date contactTimeEnd) {
        this.contactTimeEnd = contactTimeEnd;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }
}
