package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 文章分类实体。
 * <p>
 * 对应物理表 cms_category，分类以 parent_id 自关联形成多级树，
 * 支持排序、启停与分类文章数冗余统计。
 *
 * @author cms-content
 */
@TableName("cms_category")
public class Category extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 分类名称 */
    @TableField("category_name")
    private String categoryName;

    /** 父分类 ID，0 表示顶级分类 */
    @TableField("parent_id")
    private Long parentId;

    /** 分类编码，全局唯一，用于前端路由或静态资源定位 */
    @TableField("category_code")
    private String categoryCode;

    /** 显示排序号，数值越小越靠前 */
    @TableField("sort_no")
    private Integer sortNo;

    /** 分类图标标识 */
    @TableField("icon")
    private String icon;

    /** 分类描述说明 */
    @TableField("description")
    private String description;

    /** 该分类下已发布文章数量的冗余统计值 */
    @TableField("article_count")
    private Integer articleCount;

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Integer articleCount) {
        this.articleCount = articleCount;
    }
}
