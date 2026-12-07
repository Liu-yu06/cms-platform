package com.cms.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 登录日志视图对象。
 *
 * @author cms-auth
 */
public class LoginLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 日志主键 */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 登录 IP */
    private String loginIp;

    /** 登录地点 */
    private String loginLocation;

    /** 浏览器标识 */
    private String browser;

    /** 操作系统标识 */
    private String os;

    /** 结果：0 成功 1 失败 */
    private Integer status;

    /** 结果中文名 */
    private String statusName;

    /** 提示信息 */
    private String message;

    /** 登录时间 */
    private Date loginTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getLoginIp() {
        return loginIp;
    }

    public void setLoginIp(String loginIp) {
        this.loginIp = loginIp;
    }

    public String getLoginLocation() {
        return loginLocation;
    }

    public void setLoginLocation(String loginLocation) {
        this.loginLocation = loginLocation;
    }

    public String getBrowser() {
        return browser;
    }

    public void setBrowser(String browser) {
        this.browser = browser;
    }

    public String getOs() {
        return os;
    }

    public void setOs(String os) {
        this.os = os;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getLoginTime() {
        return loginTime;
    }

    public void setLoginTime(Date loginTime) {
        this.loginTime = loginTime;
    }
}
