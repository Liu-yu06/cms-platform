package com.cms.vo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 文章分页列表行 VO。
 * <p>
 * 由 ArticleMapper.xml 通过 LEFT JOIN cms_category、sys_user 一次性查出，
 * 标签集合经 cms_article_tag/cms_tag 以 &lt;collection&gt; 嵌套结果填充，
 * 避免列表渲染时逐行单查分类与标签造成的 N+1 问题。
 *
 * @author cms-content
 */
public class ArticleListVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 文章 ID */
    private Long id;

    /** 文章标题 */
    private String title;

    /** 所属分类 ID */
    private Long categoryId;

    /** 所属分类名称（JOIN 带出） */
    private String categoryName;

    /** 作者用户 ID */
    private Long authorId;

    /** 作者姓名 */
    private String authorName;

    /** 摘要 */
    private String summary;

    /** 封面图 */
    private String coverImage;

    /** 文章类型：1 原创 2 转载 3 翻译 */
    private Integer articleType;

    /** 浏览量 */
    private Integer viewCount;

    /** 评论数 */
    private Integer commentCount;

    /** 点赞数 */
    private Integer likeCount;

    /** 是否置顶 */
    private Integer isTop;

    /** 是否推荐 */
    private Integer isRecommend;

    /** 文章状态：0 草稿 1 待审核 2 已发布 3 驳回 4 已下架 */
    private Integer status;

    /** 文章状态中文描述 */
    private String statusLabel;

    /** 发布时间 */
    private Date publishTime;

    /** 创建时间 */
    private Date createTime;

    /** 标签集合（嵌套结果填充） */
    private List<TagVO> tags;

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

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Long getAuthorId() {
        return authorId;
    }

    public void setAuthorId(Long authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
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

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getIsTop() {
        return isTop;
    }

    public void setIsTop(Integer isTop) {
        this.isTop = isTop;
    }

    public Integer getIsRecommend() {
        return isRecommend;
    }

    public void setIsRecommend(Integer isRecommend) {
        this.isRecommend = isRecommend;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public void setStatusLabel(String statusLabel) {
        this.statusLabel = statusLabel;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public List<TagVO> getTags() {
        return tags;
    }

    public void setTags(List<TagVO> tags) {
        this.tags = tags;
    }
}
