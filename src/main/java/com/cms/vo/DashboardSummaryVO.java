package com.cms.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 仪表盘首页汇总卡片视图对象。
 * <p>
 * 全部数字均由 Mapper 聚合 SQL 真实计算，
 * 服务层不做任何人为补值或缓存伪造。
 *
 * @author cms-customer-domain
 */
public class DashboardSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 注册用户总数（未删除） */
    private Long userCount;

    /** 文章总数（未删除） */
    private Long articleCount;

    /** 已发布文章数 */
    private Long publishedArticleCount;

    /** 分类总数（未删除） */
    private Long categoryCount;

    /** 客户总数（未删除） */
    private Long customerCount;

    /** 成交客户数 */
    private Long dealCustomerCount;

    /** 今日新增客户数 */
    private Long todayNewCustomerCount;

    /** 今日操作次数 */
    private Long todayOperationCount;

    /** 累计成交金额 */
    private BigDecimal totalDealAmount;

    /** 待跟进客户数（next_contact_time 非空且未流失） */
    private Long pendingFollowUpCount;

    public Long getUserCount() {
        return userCount;
    }

    public void setUserCount(Long userCount) {
        this.userCount = userCount;
    }

    public Long getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Long articleCount) {
        this.articleCount = articleCount;
    }

    public Long getPublishedArticleCount() {
        return publishedArticleCount;
    }

    public void setPublishedArticleCount(Long publishedArticleCount) {
        this.publishedArticleCount = publishedArticleCount;
    }

    public Long getCategoryCount() {
        return categoryCount;
    }

    public void setCategoryCount(Long categoryCount) {
        this.categoryCount = categoryCount;
    }

    public Long getCustomerCount() {
        return customerCount;
    }

    public void setCustomerCount(Long customerCount) {
        this.customerCount = customerCount;
    }

    public Long getDealCustomerCount() {
        return dealCustomerCount;
    }

    public void setDealCustomerCount(Long dealCustomerCount) {
        this.dealCustomerCount = dealCustomerCount;
    }

    public Long getTodayNewCustomerCount() {
        return todayNewCustomerCount;
    }

    public void setTodayNewCustomerCount(Long todayNewCustomerCount) {
        this.todayNewCustomerCount = todayNewCustomerCount;
    }

    public Long getTodayOperationCount() {
        return todayOperationCount;
    }

    public void setTodayOperationCount(Long todayOperationCount) {
        this.todayOperationCount = todayOperationCount;
    }

    public BigDecimal getTotalDealAmount() {
        return totalDealAmount;
    }

    public void setTotalDealAmount(BigDecimal totalDealAmount) {
        this.totalDealAmount = totalDealAmount;
    }

    public Long getPendingFollowUpCount() {
        return pendingFollowUpCount;
    }

    public void setPendingFollowUpCount(Long pendingFollowUpCount) {
        this.pendingFollowUpCount = pendingFollowUpCount;
    }
}
