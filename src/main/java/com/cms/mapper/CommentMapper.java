package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cms.dto.CommentQueryDTO;
import com.cms.entity.Comment;
import com.cms.vo.CommentTreeVO;
import com.cms.vo.CommentVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评论 Mapper。
 *
 * @author cms-content
 */
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 后台分页查询评论（带文章标题）。
     *
     * @param page       MP 分页对象
     * @param query      查询条件
     * @param orderBySql 白名单校验后的排序片段
     * @return 分页结果
     */
    IPage<CommentVO> selectCommentPage(IPage<CommentVO> page,
                                      @Param("query") CommentQueryDTO query,
                                      @Param("orderBySql") String orderBySql);

    /**
     * 楼中楼查询：按文章查出一级评论及其直接回复（服务端再组装成树）。
     *
     * @param articleId 文章 ID
     * @param status    评论状态过滤，可为 null
     * @return 评论扁平列表（一级评论与二级回复混合，按时间排序）
     */
    List<CommentTreeVO> selectCommentTreeByArticleId(@Param("articleId") Long articleId,
                                                     @Param("status") Integer status);

    /**
     * 统计某篇文章已通过的评论数量。
     *
     * @param articleId 文章 ID
     * @return 评论数量
     */
    Long countApprovedByArticleId(@Param("articleId") Long articleId);
}
