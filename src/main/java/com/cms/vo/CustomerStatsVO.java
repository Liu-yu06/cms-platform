package com.cms.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 客户域统计视图对象。
 * <p>
 * 由「客户管理」页统计区与仪表盘客户卡片共用：
 * 总量、漏斗各阶段数量、等级分布、来源分布、累计成交金额。
 *
 * @author cms-customer-domain
 */
public class CustomerStatsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 客户总数（未删除） */
    private Long totalCount;

    /** 潜在客户数 */
    private Long potentialCount;

    /** 意向客户数 */
    private Long intentionCount;

    /** 成交客户数 */
    private Long dealCount;

    /** 流失客户数 */
    private Long lostCount;

    /** 成交转化率：成交客户数 / 客户总数，0-100 保留两位小数 */
    private BigDecimal dealConversionRate;

    /** 累计成交金额 */
    private BigDecimal totalDealAmount;

    /** 等级分布 */
    private List<CustomerLevelStatVO> levelStats;

    /** 来源分布（复用等级分布结构：code + name + count） */
    private List<CustomerLevelStatVO> sourceStats;

    public Long getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(Long totalCount) {
        this.totalCount = totalCount;
    }

    public Long getPotentialCount() {
        return potentialCount;
    }

    public void setPotentialCount(Long potentialCount) {
        this.potentialCount = potentialCount;
    }

    public Long getIntentionCount() {
        return intentionCount;
    }

    public void setIntentionCount(Long intentionCount) {
        this.intentionCount = intentionCount;
    }

    public Long getDealCount() {
        return dealCount;
    }

    public void setDealCount(Long dealCount) {
        this.dealCount = dealCount;
    }

    public Long getLostCount() {
        return lostCount;
    }

    public void setLostCount(Long lostCount) {
        this.lostCount = lostCount;
    }

    public BigDecimal getDealConversionRate() {
        return dealConversionRate;
    }

    public void setDealConversionRate(BigDecimal dealConversionRate) {
        this.dealConversionRate = dealConversionRate;
    }

    public BigDecimal getTotalDealAmount() {
        return totalDealAmount;
    }

    public void setTotalDealAmount(BigDecimal totalDealAmount) {
        this.totalDealAmount = totalDealAmount;
    }

    public List<CustomerLevelStatVO> getLevelStats() {
        return levelStats;
    }

    public void setLevelStats(List<CustomerLevelStatVO> levelStats) {
        this.levelStats = levelStats;
    }

    public List<CustomerLevelStatVO> getSourceStats() {
        return sourceStats;
    }

    public void setSourceStats(List<CustomerLevelStatVO> sourceStats) {
        this.sourceStats = sourceStats;
    }
}
