package com.cms.vo;

import java.io.Serializable;

/**
 * 文章下拉选项 VO。
 * <p>
 * 供表单选择文章等轻量场景使用，仅返回必要字段。
 *
 * @author cms-content
 */
public class ArticleOptionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 文章 ID */
    private Long id;

    /** 文章标题 */
    private String title;

    /** 所属分类 ID */
    private Long categoryId;

    /** 文章状态 */
    private Integer status;

    public ArticleOptionVO() {
    }

    public ArticleOptionVO(Long id, String title, Long categoryId, Integer status) {
        this.id = id;
        this.title = title;
        this.categoryId = categoryId;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
