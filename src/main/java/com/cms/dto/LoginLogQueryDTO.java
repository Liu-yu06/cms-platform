package com.cms.dto;

import java.io.Serializable;

/**
 * 登录日志分页条件查询入参 DTO。
 *
 * @author cms-auth
 */
public class LoginLogQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 页码，默认 1 */
    private Long pageNum;

    /** 每页条数，默认 10 */
    private Long pageSize;

    /** 登录账号（模糊） */
    private String username;

    /** 登录结果：0 成功 1 失败 */
    private Integer status;

    /** 登录 IP（模糊） */
    private String loginIp;

    /** 登录起始时间（yyyy-MM-dd HH:mm:ss） */
    private String beginTime;

    /** 登录结束时间（yyyy-MM-dd HH:mm:ss） */
    private String endTime;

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getLoginIp() {
        return loginIp;
    }

    public void setLoginIp(String loginIp) {
        this.loginIp = loginIp;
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
}
