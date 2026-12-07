package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 文章标签多对多关联实体。
 * <p>
 * 对应物理表 cms_article_tag。该表没有独立的业务状态列，
 * 因此对父类继承来的 status 字段做存在性遮蔽，
 * 避免 MyBatis-Plus 生成不存在的 status 列 SQL。
 *
 * @author cms-content
 */
@TableName("cms_article_tag")
public class ArticleTag extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 文章 ID */
    @TableField("article_id")
    private Long articleId;

    /** 标签 ID */
    @TableField("tag_id")
    private Long tagId;

    /**
     * 遮蔽父类 status 映射：cms_article_tag 表无 status 列。
     * 字段隐藏（field hiding）后，MyBatis-Plus 反射取字段时
     * 以子类声明为准，exist=false 表示不参与数据库映射。
     */
    @TableField(exist = false)
    private Integer status;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    @Override
    public Integer getStatus() {
        return status;
    }

    @Override
    public void setStatus(Integer status) {
        this.status = status;
    }
}
