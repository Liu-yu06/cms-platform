package com.cms.dto;

import java.io.Serializable;
import java.util.Date;

/**
 * 客户分页查询入参。
 * <p>
 * 支持多条件组合：客户名称、公司、联系人、电话、等级、来源、状态、
 * 负责人、创建时间区间。排序字段必须命中服务端白名单，由 SortUtils 校验。
 *
 * @author cms-customer-domain
 */
public class CustomerQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，从 1 开始，空值默认 1 */
    private Long pageNum;

    /** 每页条数，空值默认 10，最大 100 */
    private Long pageSize;

    /** 排序字段，多个逗号分隔，仅允许白名单：create_time / update_time / next_contact_time / level / deal_time */
    private String sortFields;

    /** 排序方向，多个逗号分隔，asc 或 desc */
    private String sortOrder;

    /** 客户名称模糊匹配 */
    private String customerName;

    /** 公司名称模糊匹配 */
    private String companyName;

    /** 联系人模糊匹配 */
    private String contactPerson;

    /** 联系电话模糊匹配 */
    private String phone;

    /** 客户等级精确匹配：1-5 */
    private Integer level;

    /** 客户来源精确匹配：1-7 */
    private Integer source;

    /** 客户状态精确匹配：1 潜在 2 意向 3 成交 4 流失 */
    private Integer status;

    /** 负责人用户 ID 精确匹配 */
    private Long ownerUserId;

    /** 创建时间区间起 */
    private Date createTimeStart;

    /** 创建时间区间止 */
    private Date createTimeEnd;

    /** 是否仅查看「待跟进」客户（next_contact_time 非空） */
    private Boolean needFollowUp;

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

    public String getSortFields() {
        return sortFields;
    }

    public void setSortFields(String sortFields) {
        this.sortFields = sortFields;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(Long ownerUserId) {
        this.ownerUserId = ownerUserId;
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

    public Boolean getNeedFollowUp() {
        return needFollowUp;
    }

    public void setNeedFollowUp(Boolean needFollowUp) {
        this.needFollowUp = needFollowUp;
    }
}
