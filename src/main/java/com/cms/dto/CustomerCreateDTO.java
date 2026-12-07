package com.cms.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

/**
 * 客户新增入参。
 * <p>
 * 客户编号允许不传，由服务端按「KH + 年月日时分秒」规则生成并做唯一性校验；
 * 初始状态固定为潜在客户，不允许在新增时直接指定为成交或流失。
 *
 * @author cms-customer-domain
 */
public class CustomerCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 客户名称，必填，最长 100 字符 */
    @NotBlank(message = "客户名称不能为空")
    @Size(max = 100, message = "客户名称长度不能超过 100 个字符")
    private String customerName;

    /** 客户编号，选填；不传时由服务端生成，传值时不得与存量客户重复 */
    @Size(max = 50, message = "客户编号长度不能超过 50 个字符")
    @Pattern(regexp = "^[A-Za-z0-9-]*$", message = "客户编号只能包含字母、数字与短横线")
    private String customerCode;

    /** 公司全称，最长 150 字符 */
    @Size(max = 150, message = "公司名称长度不能超过 150 个字符")
    private String companyName;

    /** 对接联系人 */
    @Size(max = 50, message = "联系人姓名长度不能超过 50 个字符")
    private String contactPerson;

    /** 联系电话，11 位手机号或座机均可，前端展示时脱敏 */
    @Size(max = 20, message = "联系电话长度不能超过 20 个字符")
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$|^0\\d{2,3}-?\\d{7,8}$", message = "联系电话格式不正确")
    private String phone;

    /** 邮箱地址 */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
    private String email;

    /** 联系人性别：0 未知 1 男 2 女 */
    @Min(value = 0, message = "性别取值非法")
    @Max(value = 2, message = "性别取值非法")
    private Integer gender;

    /** 客户等级：1 普通 2 银卡 3 金卡 4 铂金 5 钻石，不传默认为普通 */
    @Min(value = 1, message = "客户等级取值范围为 1-5")
    @Max(value = 5, message = "客户等级取值范围为 1-5")
    private Integer level;

    /** 客户来源：1-7，不传默认为其它 */
    @Min(value = 1, message = "客户来源取值范围为 1-7")
    @Max(value = 7, message = "客户来源取值范围为 1-7")
    private Integer source;

    /** 所属行业 */
    @Size(max = 100, message = "所属行业长度不能超过 100 个字符")
    private String industry;

    /** 客户官网 */
    @Size(max = 255, message = "官网地址长度不能超过 255 个字符")
    private String website;

    /** 详细地址 */
    @Size(max = 255, message = "详细地址长度不能超过 255 个字符")
    private String address;

    /** 所在地区大区 */
    @Size(max = 100, message = "所在地区长度不能超过 100 个字符")
    private String region;

    /** 初始负责人用户 ID，选填；传入时必须为存在且状态正常的用户 */
    private Long ownerUserId;

    /** 统一社会信用代码 */
    @Size(max = 50, message = "统一社会信用代码长度不能超过 50 个字符")
    private String creditCode;

    /** 客户备注 */
    @Size(max = 500, message = "备注长度不能超过 500 个字符")
    private String remark;

    /** 下次联系时间，新增时可直接指定 */
    private Date nextContactTime;

    /**
     * 备注：新增时不接受成交金额与成交时间字段，
     * 这两个字段只能在状态流转为「成交」时由服务端写入，
     * 以保证业务口径一致。
     */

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

    public Date getNextContactTime() {
        return nextContactTime;
    }

    public void setNextContactTime(Date nextContactTime) {
        this.nextContactTime = nextContactTime;
    }
}
