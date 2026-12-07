package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

/**
 * 跟进记录新增入参。
 * <p>
 * 新增成功后，服务层会把本次记录中的 nextContactTime 回写到客户主表，
 * 形成「客户待跟进看板」的数据来源。
 *
 * @author cms-customer-domain
 */
public class ContactRecordCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 客户 ID，必填，必须指向已存在且未删除的客户 */
    @NotNull(message = "客户 ID 不能为空")
    private Long customerId;

    /** 跟进方式：1 电话 2 邮件 3 拜访 4 线上会议 5 即时通讯 6 其它 */
    @NotNull(message = "跟进方式不能为空")
    private Integer contactType;

    /** 跟进时间，必填，不得晚于当前时间过多（业务上允许补录近期记录） */
    @NotNull(message = "跟进时间不能为空")
    private Date contactTime;

    /** 本次对接的客户方联系人 */
    @Size(max = 50, message = "对接联系人长度不能超过 50 个字符")
    private String contactPerson;

    /** 本次对接使用的联系电话 */
    @Size(max = 20, message = "联系电话长度不能超过 20 个字符")
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$|^0\\d{2,3}-?\\d{7,8}$", message = "联系电话格式不正确")
    private String contactPhone;

    /** 跟进主题 */
    @Size(max = 200, message = "跟进主题长度不能超过 200 个字符")
    private String title;

    /** 跟进详情，必填 */
    @NotBlank(message = "跟进详情内容不能为空")
    @Size(max = 2000, message = "跟进详情长度不能超过 2000 个字符")
    private String content;

    /** 后续计划 */
    @Size(max = 500, message = "后续计划长度不能超过 500 个字符")
    private String nextPlan;

    /** 下次计划联系时间，将回写客户主表 */
    private Date nextContactTime;

    /** 线下拜访地点 */
    @Size(max = 200, message = "跟进地点长度不能超过 200 个字符")
    private String location;

    /** 跟进结果：1 有效 2 无效 3 待跟进，不传默认为待跟进 */
    private Integer resultStatus;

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

    public Date getContactTime() {
        return contactTime;
    }

    public void setContactTime(Date contactTime) {
        this.contactTime = contactTime;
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
}
