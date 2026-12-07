package com.cms.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 客户详情视图对象。
 * <p>
 * 详情页在权限允许时展示完整联系方式（不脱敏），
 * 并附带最近跟进记录摘要，一次请求撑起详情页首屏。
 *
 * @author cms-customer-domain
 */
public class CustomerDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 客户主键 */
    private Long id;

    /** 客户名称 */
    private String customerName;

    /** 客户编号 */
    private String customerCode;

    /** 公司名称 */
    private String companyName;

    /** 对接联系人 */
    private String contactPerson;

    /** 联系电话（详情不脱敏） */
    private String phone;

    /** 邮箱（详情不脱敏） */
    private String email;

    /** 联系人性别：0 未知 1 男 2 女 */
    private Integer gender;

    /** 性别中文名 */
    private String genderName;

    /** 客户等级编码 */
    private Integer level;

    /** 客户等级中文名 */
    private String levelName;

    /** 客户来源编码 */
    private Integer source;

    /** 客户来源中文名 */
    private String sourceName;

    /** 客户状态编码 */
    private Integer status;

    /** 客户状态中文名 */
    private String statusName;

    /** 所属行业 */
    private String industry;

    /** 客户官网 */
    private String website;

    /** 详细地址 */
    private String address;

    /** 所在地区 */
    private String region;

    /** 负责人用户 ID */
    private Long ownerUserId;

    /** 负责人姓名 */
    private String ownerName;

    /** 负责人登录账号 */
    private String ownerUsername;

    /** 累计成交金额 */
    private BigDecimal dealAmount;

    /** 最近成交时间 */
    private Date dealTime;

    /** 下次联系时间 */
    private Date nextContactTime;

    /** 统一社会信用代码 */
    private String creditCode;

    /** 内部备注 */
    private String remark;

    /** 创建时间 */
    private Date createTime;

    /** 更新时间 */
    private Date updateTime;

    /** 该客户的跟进记录总数 */
    private Long contactRecordCount;

    /** 最近跟进记录摘要（最多 5 条） */
    private List<ContactRecordVO> recentRecords;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getGenderName() {
        return genderName;
    }

    public void setGenderName(String genderName) {
        this.genderName = genderName;
    }

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }

    public String getLevelName() {
        return levelName;
    }

    public void setLevelName(String levelName) {
        this.levelName = levelName;
    }

    public Integer getSource() {
        return source;
    }

    public void setSource(Integer source) {
        this.source = source;
    }

    public String getSourceName() {
        return sourceName;
    }

    public void setSourceName(String sourceName) {
        this.sourceName = sourceName;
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

    public String getIndustry() {
        return industry;
    }

    public void setIndustry(String industry) {
        this.industry = industry;
    }

    public String getWebsite() {
        return website;
    }

    public void setWebsite(String website) {
        this.website = website;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Long getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(Long ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getOwnerUsername() {
        return ownerUsername;
    }

    public void setOwnerUsername(String ownerUsername) {
        this.ownerUsername = ownerUsername;
    }

    public BigDecimal getDealAmount() {
        return dealAmount;
    }

    public void setDealAmount(BigDecimal dealAmount) {
        this.dealAmount = dealAmount;
    }

    public Date getDealTime() {
        return dealTime;
    }

    public void setDealTime(Date dealTime) {
        this.dealTime = dealTime;
    }

    public Date getNextContactTime() {
        return nextContactTime;
    }

    public void setNextContactTime(Date nextContactTime) {
        this.nextContactTime = nextContactTime;
    }

    public String getCreditCode() {
        return creditCode;
    }

    public void setCreditCode(String creditCode) {
        this.creditCode = creditCode;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    public Long getContactRecordCount() {
        return contactRecordCount;
    }

    public void setContactRecordCount(Long contactRecordCount) {
        this.contactRecordCount = contactRecordCount;
    }

    public List<ContactRecordVO> getRecentRecords() {
        return recentRecords;
    }

    public void setRecentRecords(List<ContactRecordVO> recentRecords) {
        this.recentRecords = recentRecords;
    }
}
