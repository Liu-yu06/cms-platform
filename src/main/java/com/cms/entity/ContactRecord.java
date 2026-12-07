package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/**
 * 客户跟进记录实体，对应表 cms_contact_record。
 * <p>
 * 一条记录对应一次客户触达（电话 / 邮件 / 拜访 / 线上会议 / 即时通讯），
 * 与客户为多对一关系。本表没有独立的通用 status 列，跟进结果由
 * {@code resultStatus} 表达，因此对基类继承的 status 字段标注
 * {@code @TableField(exist = false)}，避免 MyBatis-Plus 生成不存在的列。
 *
 * @author cms-customer-domain
 */
@TableName("cms_contact_record")
public class ContactRecord extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 跟进客户 ID，关联 cms_customer.id */
    @TableField("customer_id")
    private Long customerId;

    /** 跟进方式：1 电话 2 邮件 3 拜访 4 线上会议 5 即时通讯 6 其它 */
    @TableField("contact_type")
    private Integer contactType;

    /** 本次跟进实际发生的时间 */
    @TableField("contact_time")
    private Date contactTime;

    /** 跟进操作人 ID，关联 sys_user.id */
    @TableField("contact_user_id")
    private Long contactUserId;

    /** 本次对接的客户方联系人 */
    @TableField("contact_person")
    private String contactPerson;

    /** 本次对接使用的联系电话，展示时需脱敏 */
    @TableField("contact_phone")
    private String contactPhone;

    /** 跟进主题 / 标题 */
    @TableField("title")
    private String title;

    /** 跟进详情内容 */
    @TableField("content")
    private String content;

    /** 后续跟进计划说明 */
    @TableField("next_plan")
    private String nextPlan;

    /** 下次计划联系时间，新增记录后回写至客户主表 */
    @TableField("next_contact_time")
    private Date nextContactTime;

    /** 线下拜访时的跟进地点 */
    @TableField("location")
    private String location;

    /** 跟进结果：1 有效 2 无效 3 待跟进 */
    @TableField("result_status")
    private Integer resultStatus;

    /**
     * 基类 status 字段在本表无对应物理列，显式声明为非数据库字段，
     * 仅为了在对象模型层面保持与基类一致的可访问性。
     */
    @TableField(exist = false)
    private Integer status;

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

    public Long getContactUserId() {
        return contactUserId;
    }

    public void setContactUserId(Long contactUserId) {
        this.contactUserId = contactUserId;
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

    /**
     * 覆盖基类 getter，操作子类遮蔽字段，保持对象语义一致。
     */
    @Override
    public Integer getStatus() {
        return status;
    }

    /**
     * 覆盖基类 setter，操作子类遮蔽字段，保持对象语义一致。
     */
    @Override
    public void setStatus(Integer status) {
        this.status = status;
    }
}
