package com.cms.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 文章审核入参。
 * <p>
 * auditResult=2 表示审核通过直接发布；
 * auditResult=3 表示审核驳回，驳回时必须填写审核意见。
 *
 * @author cms-content
 */
public class ArticleAuditDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 审核结果：2 已发布 3 审核驳回 */
    @NotNull(message = "审核结果不能为空")
    @Min(value = 2, message = "审核结果只能是 2（通过）或 3（驳回）")
    @Max(value = 3, message = "审核结果只能是 2（通过）或 3（驳回）")
    private Integer auditResult;

    /** 审核意见，驳回时必填 */
    @Size(max = 500, message = "审核意见长度不能超过 500 个字符")
    private String opinion;

    public Integer getAuditResult() {
        return auditResult;
    }

    public void setAuditResult(Integer auditResult) {
        this.auditResult = auditResult;
    }

    public String getOpinion() {
        return opinion;
    }

    public void setOpinion(String opinion) {
        this.opinion = opinion;
    }
}
