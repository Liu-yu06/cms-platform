package com.cms.dto;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 客户分配负责人入参。
 * <p>
 * 目标负责人必须是存在且状态正常（status=1）的用户，
 * 否则由服务层抛出业务异常，避免客户悬空分配给停用账号。
 *
 * @author cms-customer-domain
 */
public class CustomerAssignOwnerDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 目标负责人用户 ID，必填 */
    @NotNull(message = "负责人用户 ID 不能为空")
    private Long ownerUserId;

    /** 分配备注，将写入操作日志与客户轨迹 */
    private String assignRemark;

    public Long getOwnerUserId() {
        return ownerUserId;
    }

    public void setOwnerUserId(Long ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    public String getAssignRemark() {
        return assignRemark;
    }

    public void setAssignRemark(String assignRemark) {
        this.assignRemark = assignRemark;
    }
}
