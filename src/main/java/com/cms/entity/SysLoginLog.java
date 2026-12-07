package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/**
 * 登录日志实体，对应物理表 sys_login_log。
 * <p>
 * 继承 {@link BaseEntity}，其中通用 status 字段在本表语义为登录结果：
 * 0 成功，1 失败；loginTime 为业务登录时间，与审计 createTime 区分。
 *
 * @author cms-auth
 */
@TableName("sys_login_log")
public class SysLoginLog extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 登录账号 */
    @TableField("username")
    private String username;

    /** 登录 IP */
    @TableField("login_ip")
    private String loginIp;

    /** 登录地点，可由 IP 解析得到 */
    @TableField("login_location")
    private String loginLocation;

    /** 浏览器标识 */
    @TableField("browser")
    private String browser;

    /** 操作系统标识 */
    @TableField("os")
    private String os;

    /** 提示信息，如失败原因 */
    @TableField("message")
    private String message;

    /** 登录时间 */
    @TableField("login_time")
    private Date loginTime;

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
