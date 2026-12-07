package com.cms.vo;

import java.io.Serializable;

/**
 * 按日期分组的趋势统计视图对象。
 * <p>
 * 一条记录代表一天：新增客户数、发布文章数、操作日志数。
 * 服务层会补齐区间内没有数据的日期（数量补 0），保证折线图连续。
 *
 * @author cms-customer-domain
 */
public class TrendStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 统计日期，格式 yyyy-MM-dd */
    private String date;

    /** 当日新增客户数 */
    private Long customerCount;

    /** 当日发布文章数 */
    private Long articleCount;

    /** 当日操作日志数 */
    private Long operationCount;

    public TrendStatVO() {
    }

    public TrendStatVO(String date, Long customerCount, Long articleCount, Long operationCount) {
        this.date = date;
        this.customerCount = customerCount;
        this.articleCount = articleCount;
        this.operationCount = operationCount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Long getCustomerCount() {
        return customerCount;
    }

    public void setCustomerCount(Long customerCount) {
        this.customerCount = customerCount;
    }

    public Long getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Long articleCount) {
        this.articleCount = articleCount;
    }

    public Long getOperationCount() {
        return operationCount;
    }

    public void setOperationCount(Long operationCount) {
        this.operationCount = operationCount;
    }
}
