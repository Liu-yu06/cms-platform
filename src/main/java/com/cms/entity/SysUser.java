package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/**
 * 系统用户实体，对应物理表 sys_user。
 * <p>
 * 继承 {@link BaseEntity}，复用主键、审计字段、逻辑删除与通用状态；
 * 本类仅声明用户专属业务字段。密码与盐值为敏感字段，仅用于服务端鉴权，
 * 严禁通过 VO 直接序列化返回前端。
 *
 * @author cms-auth
 */
@TableName("sys_user")
public class SysUser extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 登录账号，全表唯一 */
    @TableField("username")
    private String username;

    /** 加盐哈希后的密码摘要（十六进制） */
    @TableField("password")
    private String password;

    /** 用户专属密码盐值 */
    @TableField("salt")
    private String salt;

    /** 昵称 / 展示名 */
    @TableField("nickname")
    private String nickname;

    /** 真实姓名 */
    @TableField("real_name")
    private String realName;

    /** 性别：0 未知 1 男 2 女，参见 GenderEnum */
    @TableField("gender")
    private Integer gender;

    /** 邮箱地址 */
    @TableField("email")
    private String email;

    /** 手机号 */
    @TableField("phone")
    private String phone;

    /** 头像地址 */
    @TableField("avatar")
    private String avatar;

    /** 所属部门 */
    @TableField("department")
    private String department;

    /** 岗位 */
    @TableField("position")
    private String position;

    /** 备注 */
    @TableField("remark")
    private String remark;

    /** 最近一次登录时间 */
    @TableField("last_login_time")
    private Date lastLoginTime;

    /** 最近一次登录 IP */
    @TableField("last_login_ip")
    private String lastLoginIp;

    /** 连续登录失败次数，登录成功后清零 */
    @TableField("fail_count")
    private Integer failCount;

    /** 自动锁定截止时间，为空或早于当前时间表示未锁定 */
    @TableField("lock_time")
    private Date lockTime;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getSalt() {
        return salt;
    }

    public void setSalt(String salt) {
        this.salt = salt;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public Integer getGender() {
        return gender;
    }

    public void setGender(Integer gender) {
        this.gender = gender;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Date getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(Date lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    public String getLastLoginIp() {
        return lastLoginIp;
    }

    public void setLastLoginIp(String lastLoginIp) {
        this.lastLoginIp = lastLoginIp;
    }

    public Integer getFailCount() {
        return failCount;
    }

    public void setFailCount(Integer failCount) {
        this.failCount = failCount;
    }

    public Date getLockTime() {
        return lockTime;
    }

    public void setLockTime(Date lockTime) {
        this.lockTime = lockTime;
    }
}
