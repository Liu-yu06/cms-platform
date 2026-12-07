package com.cms.dto;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 登录入参 DTO。
 *
 * @author cms-auth
 */
public class LoginDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 登录账号 */
    @NotBlank(message = "登录账号不能为空")
    private String username;

    /** 登录密码（明文，仅用于本次传输与校验，不入库） */
    @NotBlank(message = "登录密码不能为空")
    private String password;

    /** 算术验证码输入结果 */
    @NotBlank(message = "验证码不能为空")
    private String captcha;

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

    public String getCaptcha() {
        return captcha;
    }

    public void setCaptcha(String captcha) {
        this.captcha = captcha;
    }
}
