package com.cms.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 评论审核入参。
 *
 * @author cms-content
 */
public class CommentAuditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 审核结果：1 已通过 2 已驳回 */
    @NotNull(message = "审核结果不能为空")
    @Min(value = 1, message = "审核结果只能是 1（通过）或 2（驳回）")
    @Max(value = 2, message = "审核结果只能是 1（通过）或 2（驳回）")
    private Integer auditResult;

    public Integer getAuditResult() {
        return auditResult;
    }

    public void setAuditResult(Integer auditResult) {
        this.auditResult = auditResult;
    }
}
