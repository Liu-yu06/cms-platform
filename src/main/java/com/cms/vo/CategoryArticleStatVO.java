package com.cms.vo;

import java.io.Serializable;

/**
 * 按分类统计文章数量视图对象。
 * <p>
 * 用于仪表盘「内容分布」柱状图，只统计未删除文章。
 *
 * @author cms-customer-domain
 */
public class CategoryArticleStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类 ID */
    private Long categoryId;

    /** 分类名称 */
    private String categoryName;

    /** 该分类下文章数 */
    private Long articleCount;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Long articleCount) {
        this.articleCount = articleCount;
    }
}
