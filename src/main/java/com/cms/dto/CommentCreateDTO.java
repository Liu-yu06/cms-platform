package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 前台发表评论入参。
 * <p>
 * 新评论默认进入待审核状态，审核通过后前台可见。
 *
 * @author cms-content
 */
public class CommentCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 所属文章 ID */
    @NotNull(message = "评论所属文章不能为空")
    private Long articleId;

    /** 父评论 ID，0 或不传表示一级评论 */
    private Long parentId;

    /** 被回复用户 ID */
    private Long replyToUserId;

    /** 评论内容 */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容长度不能超过 1000 个字符")
    private String content;

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
