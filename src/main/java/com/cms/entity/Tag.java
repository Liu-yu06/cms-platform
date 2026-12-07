package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 文章标签实体。
 * <p>
 * 对应物理表 cms_tag，标签名称在全库范围内唯一，
 * 与文章通过 cms_article_tag 维护多对多关系。
 *
 * @author cms-content
 */
@TableName("cms_tag")
public class Tag extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 标签名称，唯一键 */
    @TableField("tag_name")
    private String tagName;

    /** 标签展示颜色，十六进制色值 */
    @TableField("tag_color")
    private String tagColor;

    /** 关联文章数量的冗余统计值 */
    @TableField("article_count")
    private Integer articleCount;

    /** 备注说明 */
    @TableField("remark")
    private String remark;

    /**
     * 遮蔽父类 status 映射：cms_tag 表没有 status 物理列，标签本身也不区分
     * 启停状态。exist=false 使该字段不参与任何 SQL 列映射，避免生成不存在的列。
     */
    @TableField(exist = false)
    private Integer status;

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getTagColor() {
        return tagColor;
    }

    public void setTagColor(String tagColor) {
        this.tagColor = tagColor;
    }

    public Integer getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Integer articleCount) {
        this.articleCount = articleCount;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
