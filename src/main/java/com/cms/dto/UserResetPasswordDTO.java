package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 管理员重置用户密码入参 DTO。
 *
 * @author cms-auth
 */
public class UserResetPasswordDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 被重置的用户主键 */
    @NotNull(message = "用户 ID 不能为空")
    private Long userId;

    /** 新密码，6-20 位 */
    @NotBlank(message = "新密码不能为空")
    @Size(min = 6, max = 20, message = "新密码长度须为 6-20 位")
    private String newPassword;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getNewPassword() {
        return newPassword;
    }

    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
