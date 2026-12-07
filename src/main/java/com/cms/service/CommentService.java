package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.CommentAuditDTO;
import com.cms.dto.CommentCreateDTO;
import com.cms.dto.CommentQueryDTO;
import com.cms.entity.Comment;
import com.cms.vo.CommentTreeVO;
import com.cms.vo.CommentVO;

import java.util.List;

/**
 * 评论服务接口。
 *
 * @author cms-content
 */
public interface CommentService extends IService<Comment> {

    /**
     * 后台分页查询评论。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<CommentVO> pageComments(CommentQueryDTO query);

    /**
     * 查询文章楼中楼评论树（仅已通过评论）。
     *
     * @param articleId 文章 ID
     * @return 一级评论树
     */
    List<CommentTreeVO> commentTree(Long articleId);

    /**
     * 发表评论，默认待审核。
     *
     * @param dto 评论入参
     * @return 新评论 ID
     */
    Long createComment(CommentCreateDTO dto);

    /**
     * 审核评论：通过或驳回。
     *
     * @param id  评论 ID
     * @param dto 审核入参
     */
    void auditComment(Long id, CommentAuditDTO dto);

    /**
     * 删除评论。
     *
     * @param id 评论 ID
     */
    void deleteComment(Long id);

    /**
     * 批量删除评论。
     *
     * @param ids 评论 ID 列表
     */
    void deleteComments(List<Long> ids);
}
