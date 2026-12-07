package com.cms.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 客户状态流转入参。
 * <p>
 * 合法流转：1 潜在 → 2 意向 → 3 成交，任意状态可标记为 4 流失；
 * 直接跳级（如 1 → 3）或回流（如 3 → 1）由服务层抛出业务异常。
 * 流转为成交时可携带成交金额，成交时间由服务端写当前时间。
 *
 * @author cms-customer-domain
 */
public class CustomerStatusUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 目标状态：1 潜在 2 意向 3 成交 4 流失 */
    @NotNull(message = "目标状态不能为空")
    @Min(value = 1, message = "目标状态取值范围为 1-4")
    @Max(value = 4, message = "目标状态取值范围为 1-4")
    private Integer status;

    /** 成交金额，仅在流转为成交时生效 */
    @Min(value = 0, message = "成交金额不能为负数")
    private BigDecimal dealAmount;

    /** 流转说明，写入操作日志 */
    private String changeRemark;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public BigDecimal getDealAmount() {
        return dealAmount;
    }

    public void setDealAmount(BigDecimal dealAmount) {
        this.dealAmount = dealAmount;
    }

    public String getChangeRemark() {
        return changeRemark;
    }

    public void setChangeRemark(String changeRemark) {
        this.changeRemark = changeRemark;
    }
}
