package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * 文章修改入参。
 * <p>
 * 仅草稿与审核驳回状态的文章允许编辑；
 * 已发布文章如需修改，应先下架或驳回后再编辑。
 *
 * @author cms-content
 */
public class ArticleUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 文章主键 */
    @NotNull(message = "文章 ID 不能为空")
    private Long id;

    /** 文章标题 */
    @NotBlank(message = "文章标题不能为空")
    @Size(max = 200, message = "文章标题长度不能超过 200 个字符")
    private String title;

    /** 所属分类 ID */
    @NotNull(message = "所属分类不能为空")
    private Long categoryId;

    /** 文章摘要 */
    @Size(max = 500, message = "文章摘要长度不能超过 500 个字符")
    private String summary;

    /** 正文内容 */
    private String content;

    /** 封面图地址 */
    @Size(max = 255, message = "封面图地址长度不能超过 255 个字符")
    private String coverImage;

    /** 文章类型：1 原创 2 转载 3 翻译 */
    @NotNull(message = "文章类型不能为空")
    private Integer articleType;

    /** 转载来源名称 */
    @Size(max = 100, message = "转载来源长度不能超过 100 个字符")
    private String source;

    /** 转载原文链接 */
    @Size(max = 255, message = "原文链接长度不能超过 255 个字符")
    private String sourceUrl;

    /** 后台排序号 */
    private Integer sortNo;

    /** 是否推荐：0 否 1 是 */
    private Integer isRecommend;

    /** 最新关联标签 ID 列表，全量覆盖 */
    private List<Long> tagIds;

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

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public Integer getArticleType() {
        return articleType;
    }

    public void setArticleType(Integer articleType) {
        this.articleType = articleType;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public Integer getIsRecommend() {
        return isRecommend;
    }

    public void setIsRecommend(Integer isRecommend) {
        this.isRecommend = isRecommend;
    }

    public List<Long> getTagIds() {
        return tagIds;
    }

    public void setTagIds(List<Long> tagIds) {
        this.tagIds = tagIds;
    }
}
