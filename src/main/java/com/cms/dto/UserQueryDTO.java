package com.cms.dto;

import java.io.Serializable;

/**
 * 用户分页条件查询入参 DTO。
 *
 * @author cms-auth
 */
public class UserQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，默认 1 */
    private Long pageNum;

    /** 每页条数，默认 10，最大 100 */
    private Long pageSize;

    /** 登录账号（模糊） */
    private String username;

    /** 手机号（模糊） */
    private String phone;

    /** 账号状态：0 停用 1 正常 2 锁定 */
    private Integer status;

    /** 性别：0 未知 1 男 2 女 */
    private Integer gender;

    /** 创建起始时间（yyyy-MM-dd HH:mm:ss） */
    private String beginTime;

    /** 创建结束时间（yyyy-MM-dd HH:mm:ss） */
    private String endTime;

    /** 排序字段（白名单校验） */
    private String sortFields;

    /** 排序方向：asc / desc */
    private String sortOrder;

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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(String beginTime) {
        this.beginTime = beginTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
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
}
