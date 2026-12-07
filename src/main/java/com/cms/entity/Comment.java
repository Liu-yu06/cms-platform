package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 文章评论实体。
 * <p>
 * 对应物理表 cms_comment，支持楼中楼结构：parent_id 为 0 表示一级评论，
 * 否则指向被回复的父评论；reply_to_user_id 记录被回复人。
 * 评论状态复用父类 status：0 待审核 1 已通过 2 已驳回。
 *
 * @author cms-content
 */
@TableName("cms_comment")
public class Comment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 所属文章 ID */
    @TableField("article_id")
    private Long articleId;

    /** 评论用户 ID */
    @TableField("user_id")
    private Long userId;

    /** 父评论 ID，0 表示一级评论 */
    @TableField("parent_id")
    private Long parentId;

    /** 被回复用户 ID */
    @TableField("reply_to_user_id")
    private Long replyToUserId;

    /** 评论人昵称冗余 */
    @TableField("nickname")
    private String nickname;

    /** 评论内容 */
    @TableField("content")
    private String content;

    /** 评论点赞数 */
    @TableField("like_count")
    private Integer likeCount;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public Long getReplyToUserId() {
        return replyToUserId;
    }

    public void setReplyToUserId(Long replyToUserId) {
        this.replyToUserId = replyToUserId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }
}
