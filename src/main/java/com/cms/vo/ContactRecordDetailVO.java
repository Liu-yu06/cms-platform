package com.cms.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 跟进记录详情视图对象。
 * <p>
 * 详情场景不脱敏，展示完整跟进内容与客户信息快照。
 *
 * @author cms-customer-domain
 */
public class ContactRecordDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 记录主键 */
    private Long id;

    /** 客户 ID */
    private Long customerId;

    /** 客户名称 */
    private String customerName;

    /** 客户编号 */
    private String customerCode;

    /** 客户当前状态中文名 */
    private String customerStatusName;

    /** 跟进方式编码 */
    private Integer contactType;

    /** 跟进方式中文名 */
    private String contactTypeName;

    /** 跟进时间 */
    private Date contactTime;

    /** 跟进人用户 ID */
    private Long contactUserId;

    /** 跟进人姓名 */
    private String contactUserName;

    /** 对接联系人 */
    private String contactPerson;

    /** 联系电话（详情不脱敏） */
    private String contactPhone;

    /** 跟进主题 */
    private String title;

    /** 跟进详情全文 */
    private String content;

    /** 后续计划 */
    private String nextPlan;

    /** 下次联系时间 */
    private Date nextContactTime;

    /** 跟进地点 */
    private String location;

    /** 跟进结果编码 */
    private Integer resultStatus;

    /** 跟进结果中文名 */
    private String resultStatusName;

    /** 创建时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerCode() {
        return customerCode;
    }

    public void setCustomerCode(String customerCode) {
        this.customerCode = customerCode;
    }

    public String getCustomerStatusName() {
        return customerStatusName;
    }

    public void setCustomerStatusName(String customerStatusName) {
        this.customerStatusName = customerStatusName;
    }

    public Integer getContactType() {
        return contactType;
    }

    public void setContactType(Integer contactType) {
        this.contactType = contactType;
    }

    public String getContactTypeName() {
        return contactTypeName;
    }

    public void setContactTypeName(String contactTypeName) {
        this.contactTypeName = contactTypeName;
    }

    public Date getContactTime() {
        return contactTime;
    }

    public void setContactTime(Date contactTime) {
        this.contactTime = contactTime;
    }

    public Long getContactUserId() {
        return contactUserId;
    }

    public void setContactUserId(Long contactUserId) {
        this.contactUserId = contactUserId;
    }

    public String getContactUserName() {
        return contactUserName;
    }

    public void setContactUserName(String contactUserName) {
        this.contactUserName = contactUserName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getNextPlan() {
        return nextPlan;
    }

    public void setNextPlan(String nextPlan) {
        this.nextPlan = nextPlan;
    }

    public Date getNextContactTime() {
        return nextContactTime;
    }

    public void setNextContactTime(Date nextContactTime) {
        this.nextContactTime = nextContactTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(Integer resultStatus) {
        this.resultStatus = resultStatus;
    }

    public String getResultStatusName() {
        return resultStatusName;
    }

    public void setResultStatusName(String resultStatusName) {
        this.resultStatusName = resultStatusName;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
