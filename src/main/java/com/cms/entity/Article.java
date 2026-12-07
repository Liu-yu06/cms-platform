package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/**
 * 文章实体。
 * <p>
 * 对应物理表 cms_article，是内容管理域的核心聚合根。
 * 文章遵循 {@code ArticleStatusEnum} 定义的状态机：草稿→待审核→已发布/已驳回，
 * 已发布可下架，已下架与已驳回可重新提交审核。
 *
 * @author cms-content
 */
@TableName("cms_article")
public class Article extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 文章标题 */
    @TableField("title")
    private String title;

    /** 所属分类 ID */
    @TableField("category_id")
    private Long categoryId;

    /** 作者用户 ID */
    @TableField("author_id")
    private Long authorId;

    /** 作者姓名冗余，避免列表查询频繁关联 sys_user */
    @TableField("author_name")
    private String authorName;

    /** 文章摘要，列表页展示 */
    @TableField("summary")
    private String summary;

    /** 正文内容，长文本 */
    @TableField("content")
    private String content;

    /** 封面图地址 */
    @TableField("cover_image")
    private String coverImage;

    /** 文章类型：1 原创 2 转载 3 翻译 */
    @TableField("article_type")
    private Integer articleType;

    /** 转载来源名称 */
    @TableField("source")
    private String source;

    /** 转载原文链接 */
    @TableField("source_url")
    private String sourceUrl;

    /** 浏览量 */
    @TableField("view_count")
    private Integer viewCount;

    /** 点赞数 */
    @TableField("like_count")
    private Integer likeCount;

    /** 评论数冗余统计 */
    @TableField("comment_count")
    private Integer commentCount;

    /** 收藏数 */
    @TableField("favorite_count")
    private Integer favoriteCount;

    /** 后台排序号 */
    @TableField("sort_no")
    private Integer sortNo;

    /** 是否置顶：0 否 1 是 */
    @TableField("is_top")
    private Integer isTop;

    /** 是否推荐：0 否 1 是 */
    @TableField("is_recommend")
    private Integer isRecommend;

    /** 审核人用户 ID */
    @TableField("audit_user_id")
    private Long auditUserId;

    /** 审核时间 */
    @TableField("audit_time")
    private Date auditTime;

    /** 审核意见，驳回时必填 */
    @TableField("audit_opinion")
    private String auditOpinion;

    /** 发布时间，审核通过时写入 */
    @TableField("publish_time")
    private Date publishTime;

    /** 下架时间 */
    @TableField("off_time")
    private Date offTime;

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

    public Integer getViewCount() {
        return viewCount;
    }

    public void setViewCount(Integer viewCount) {
        this.viewCount = viewCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getFavoriteCount() {
        return favoriteCount;
    }

    public void setFavoriteCount(Integer favoriteCount) {
        this.favoriteCount = favoriteCount;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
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

    public Long getAuditUserId() {
        return auditUserId;
    }

    public void setAuditUserId(Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    public Date getAuditTime() {
        return auditTime;
    }

    public void setAuditTime(Date auditTime) {
        this.auditTime = auditTime;
    }

    public String getAuditOpinion() {
        return auditOpinion;
    }

    public void setAuditOpinion(String auditOpinion) {
        this.auditOpinion = auditOpinion;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public Date getOffTime() {
        return offTime;
    }

    public void setOffTime(Date offTime) {
        this.offTime = offTime;
    }
}
