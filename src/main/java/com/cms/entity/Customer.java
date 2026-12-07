package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 客户关系管理主实体，对应表 cms_customer。
 * <p>
 * 客户是销售漏斗的核心载体，记录线索来源、等级、生命周期状态、
 * 负责人归属与累计成交信息。继承 {@link BaseEntity} 的审计字段与逻辑删除，
 * 其中 status 在本表语义为客户生命周期状态：1 潜在 / 2 意向 / 3 成交 / 4 流失。
 *
 * @author cms-customer-domain
 */
@TableName("cms_customer")
public class Customer extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 客户名称（公司或个人称谓），例如「北辰科技」 */
    @TableField("customer_name")
    private String customerName;

    /** 客户编号，业务唯一，新增时由服务端按规则生成，例如 KH20260001 */
    @TableField("customer_code")
    private String customerCode;

    /** 客户所属公司全称 */
    @TableField("company_name")
    private String companyName;

    /** 对接联系人姓名 */
    @TableField("contact_person")
    private String contactPerson;

    /** 联系电话，列表展示时需脱敏 */
    @TableField("phone")
    private String phone;

    /** 邮箱地址，列表展示时需脱敏 */
    @TableField("email")
    private String email;

    /** 联系人性别：0 未知 1 男 2 女 */
    @TableField("gender")
    private Integer gender;

    /** 客户等级：1 普通 2 银卡 3 金卡 4 铂金 5 钻石 */
    @TableField("level")
    private Integer level;

    /** 客户来源：1 官网 2 广告 3 电话 4 线下活动 5 转介绍 6 展会 7 其它 */
    @TableField("source")
    private Integer source;

    /** 所属行业，例如「软件与信息服务」「装备制造」 */
    @TableField("industry")
    private String industry;

    /** 客户官网地址 */
    @TableField("website")
    private String website;

    /** 详细办公或经营地址 */
    @TableField("address")
    private String address;

    /** 所在地区大区，例如「华北」「华东」 */
    @TableField("region")
    private String region;

    /** 负责跟进的用户 ID，关联 sys_user.id */
    @TableField("owner_user_id")
    private Long ownerUserId;

    /** 累计成交金额，单位元，默认 0.00 */
    @TableField("deal_amount")
    private BigDecimal dealAmount;

    /** 最近一次成交时间，状态流转为成交时写入 */
    @TableField("deal_time")
    private Date dealTime;

    /** 下次联系时间，由跟进记录回写 */
    @TableField("next_contact_time")
    private Date nextContactTime;

    /** 统一社会信用代码，企业客户资质信息 */
    @TableField("credit_code")
    private String creditCode;

    /** 内部备注，例如续约意向、决策链情况等 */
    @TableField("remark")
    private String remark;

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
}
