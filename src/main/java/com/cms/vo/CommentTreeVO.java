package com.cms.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 评论树 VO（楼中楼）。
 * <p>
 * 由服务端把扁平评论列表按 parent_id 组装为两级结构：
 * 一级评论挂 replies 子列表，直接回复不超过两级以控制层级深度。
 *
 * @author cms-content
 */
public class CommentTreeVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 评论 ID */
    private Long id;

    /** 所属文章 ID */
    private Long articleId;

    /** 父评论 ID */
    private Long parentId;

    /** 被回复用户 ID */
    private Long replyToUserId;

    /** 评论人昵称 */
    private String nickname;

    /** 评论内容 */
    private String content;

    /** 点赞数 */
    private Integer likeCount;

    /** 状态 */
    private Integer status;

    /** 创建时间 */
    private Date createTime;

    /** 子回复列表 */
    private List<CommentTreeVO> replies = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public List<CommentTreeVO> getReplies() {
        return replies;
    }

    public void setReplies(List<CommentTreeVO> replies) {
        this.replies = replies == null ? new ArrayList<>() : replies;
    }
}
