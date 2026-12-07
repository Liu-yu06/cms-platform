package com.cms.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 用户列表/通用视图对象。
 * <p>
 * 手机号与邮箱在服务端经脱敏后再返回，不暴露敏感字段。
 *
 * @author cms-auth
 */
public class UserVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 用户主键 */
    private Long id;

    /** 登录账号 */
    private String username;

    /** 昵称 */
    private String nickname;

    /** 真实姓名 */
    private String realName;

    /** 性别：0 未知 1 男 2 女 */
    private Integer gender;

    /** 性别中文名 */
    private String genderName;

    /** 邮箱（脱敏后） */
    private String email;

    /** 手机号（脱敏后） */
    private String phone;

    /** 头像地址 */
    private String avatar;

    /** 所属部门 */
    private String department;

    /** 岗位 */
    private String position;

    /** 账号状态：0 停用 1 正常 2 锁定 */
    private Integer status;

    /** 状态中文名 */
    private String statusName;

    /** 备注 */
    private String remark;

    /** 最近登录时间 */
    private Date lastLoginTime;

    /** 创建时间 */
    private Date createTime;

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

    public String getGenderName() {
        return genderName;
    }

    public void setGenderName(String genderName) {
        this.genderName = genderName;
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

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
