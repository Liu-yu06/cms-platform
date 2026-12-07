package com.cms.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 客户等级调整入参。
 * <p>
 * 等级与生命周期状态解耦：等级只代表客户价值分层，
 * 调整等级不允许绕过状态流转规则直接改变销售漏斗阶段。
 *
 * @author cms-customer-domain
 */
public class CustomerLevelUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 目标等级：1 普通 2 银卡 3 金卡 4 铂金 5 钻石 */
    @NotNull(message = "目标等级不能为空")
    @Min(value = 1, message = "客户等级取值范围为 1-5")
    @Max(value = 5, message = "客户等级取值范围为 1-5")
    private Integer level;

    public Integer getLevel() {
        return level;
    }

    public void setLevel(Integer level) {
        this.level = level;
    }
}
