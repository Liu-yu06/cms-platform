package com.cms.dto;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 管理员新增用户入参 DTO。
 *
 * @author cms-auth
 */
public class UserCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 登录账号，4-20 位字母数字下划线 */
    @NotBlank(message = "登录账号不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_]{4,20}$", message = "账号须为 4-20 位字母、数字或下划线")
    private String username;

    /** 初始密码，6-20 位 */
    @NotBlank(message = "初始密码不能为空")
    @Size(min = 6, max = 20, message = "初始密码长度须为 6-20 位")
    private String password;

    /** 昵称 */
    @Size(max = 50, message = "昵称长度不能超过 50 个字符")
    private String nickname;

    /** 真实姓名 */
    @Size(max = 50, message = "真实姓名长度不能超过 50 个字符")
    private String realName;

    /** 性别：0 未知 1 男 2 女 */
    private Integer gender;

    /** 邮箱 */
    @Email(message = "邮箱格式不正确")
    @Size(max = 100, message = "邮箱长度不能超过 100 个字符")
    private String email;

    /** 手机号 */
    @Pattern(regexp = "^$|^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /** 所属部门 */
    @Size(max = 100, message = "部门名称长度不能超过 100 个字符")
    private String department;

    /** 岗位 */
    @Size(max = 100, message = "岗位名称长度不能超过 100 个字符")
    private String position;

    /** 账号状态：0 停用 1 正常，缺省为正常 */
    private Integer status;

    /** 备注 */
    @Size(max = 255, message = "备注长度不能超过 255 个字符")
    private String remark;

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

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
