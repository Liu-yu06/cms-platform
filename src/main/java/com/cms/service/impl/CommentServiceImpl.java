package com.cms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.SecurityUtils;
import com.cms.common.SessionUser;
import com.cms.common.enums.CommentStatusEnum;
import com.cms.common.utils.PageUtils;
import com.cms.common.utils.SortUtils;
import com.cms.dto.CommentAuditDTO;
import com.cms.dto.CommentCreateDTO;
import com.cms.dto.CommentQueryDTO;
import com.cms.entity.Article;
import com.cms.entity.Comment;
import com.cms.mapper.ArticleMapper;
import com.cms.mapper.CommentMapper;
import com.cms.service.CommentService;
import com.cms.vo.CommentTreeVO;
import com.cms.vo.CommentVO;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 评论服务实现。
 * <p>
 * 规则：
 * <ul>
 *   <li>新评论默认待审核状态；</li>
 *   <li>评论支持楼中楼，parent_id=0 为一级评论；</li>
 *   <li>审核通过同步为文章评论数 +1，驳回 -1；</li>
 *   <li>楼中楼树在服务端组装，避免前端多轮请求。</li>
 * </ul>
 *
 * @author cms-content
 */
@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    private static final Logger log = Logger.getLogger(CommentServiceImpl.class);

    /** 评论排序字段白名单 */
    private static final Set<String> COMMENT_SORT_WHITELIST = new HashSet<>();

    static {
        COMMENT_SORT_WHITELIST.add("createTime");
        COMMENT_SORT_WHITELIST.add("likeCount");
        COMMENT_SORT_WHITELIST.add("id");
    }

    private final ArticleMapper articleMapper;

    public CommentServiceImpl(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    /**
     * 把扁平评论列表组装为两级楼中楼树。
     * 纯内存组装逻辑，不依赖数据库，可独立单元测试。
     *
     * @param flatList 扁平评论列表（一级评论与回复混合）
     * @return 一级评论及其 replies
     */
    public static List<CommentTreeVO> buildCommentTree(List<CommentTreeVO> flatList) {
        List<CommentTreeVO> roots = new ArrayList<>();
        if (flatList == null || flatList.isEmpty()) {
            return roots;
        }
        // 以全部评论 ID 建立索引，支持多级嵌套回复的挂载
        Map<Long, CommentTreeVO> commentIndex = new HashMap<>();
        for (CommentTreeVO comment : flatList) {
            commentIndex.put(comment.getId(), comment);
        }
        for (CommentTreeVO comment : flatList) {
            Long parentId = comment.getParentId();
            if (parentId == null || parentId == 0L) {
                roots.add(comment);
            } else {
                CommentTreeVO parent = commentIndex.get(parentId);
                if (parent != null) {
                    parent.getReplies().add(comment);
                } else {
                    // 父评论不在本批结果中时作为根兜底，避免评论丢失
                    roots.add(comment);
                }
            }
        }
        return roots;
    }

    @Override
    public PageResult<CommentVO> pageComments(CommentQueryDTO query) {
        Page<CommentVO> page = PageUtils.buildPage(query.getPageNum(), query.getPageSize());
        String orderBySql = buildOrderBySql(query);
        IPage<CommentVO> resultPage = baseMapper.selectCommentPage(page, query, orderBySql);
        for (CommentVO vo : resultPage.getRecords()) {
            CommentStatusEnum statusEnum = CommentStatusEnum.fromCode(vo.getStatus());
            vo.setStatusLabel(statusEnum == null ? "未知" : statusEnum.getLabel());
        }
        return PageResult.of(resultPage);
    }

    @Override
    public List<CommentTreeVO> commentTree(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章 ID 不能为空");
        }
        List<CommentTreeVO> flat = baseMapper.selectCommentTreeByArticleId(articleId,
                CommentStatusEnum.APPROVED.getCode());
        return buildCommentTree(flat);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createComment(CommentCreateDTO dto) {
        Article article = articleMapper.selectById(dto.getArticleId());
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论所属文章不存在");
        }
        // 回复评论时校验父评论存在且属于同一文章
        if (dto.getParentId() != null && dto.getParentId() > 0) {
            Comment parent = getById(dto.getParentId());
            if (parent == null || !parent.getArticleId().equals(dto.getArticleId())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "被回复的评论不存在或与文章不匹配");
            }
        }
        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setParentId(dto.getParentId() == null ? 0L : dto.getParentId());
        comment.setReplyToUserId(dto.getReplyToUserId());
        comment.setContent(dto.getContent().trim());
        comment.setLikeCount(0);
        comment.setStatus(CommentStatusEnum.PENDING.getCode());
        SessionUser user = SecurityUtils.getLoginUser();
        if (user != null) {
            comment.setUserId(user.getUserId());
            comment.setNickname(user.getNickname() == null ? user.getUsername() : user.getNickname());
        } else {
            comment.setUserId(null);
            comment.setNickname("访客");
        }
        save(comment);
        log.info("发表评论成功，id=" + comment.getId() + "，文章=" + dto.getArticleId());
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditComment(Long id, CommentAuditDTO dto) {
        Comment comment = getExisting(id);
        if (comment.getStatus() == null
                || comment.getStatus() != CommentStatusEnum.PENDING.getCode()) {
            throw new BusinessException(ResultCode.CONFLICT, "仅待审核评论可执行审核操作");
        }
        Integer result = dto.getAuditResult();
        if (result == null
                || (result != CommentStatusEnum.APPROVED.getCode()
                && result != CommentStatusEnum.REJECTED.getCode())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "评论审核结果只能是 1（通过）或 2（驳回）");
        }
        comment.setStatus(result);
        updateById(comment);
        // 文章评论数联动：通过 +1，驳回不计入
        if (result == CommentStatusEnum.APPROVED.getCode()) {
            articleMapper.refreshCommentCount(comment.getArticleId(), 1);
        }
        log.info("评论审核完成，id=" + id + "，结果=" + result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        Comment comment = getExisting(id);
        // 已通过的评论删除时同步扣减文章评论数
        if (comment.getStatus() != null && comment.getStatus() == CommentStatusEnum.APPROVED.getCode()) {
            articleMapper.refreshCommentCount(comment.getArticleId(), -1);
        }
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComments(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "批量删除的评论 ID 列表不能为空");
        }
        for (Long id : ids) {
            deleteComment(id);
        }
        log.info("批量删除评论完成，数量=" + ids.size());
    }

    // ==================== 内部辅助 ====================

    private Comment getExisting(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "评论 ID 不能为空");
        }
        Comment comment = getById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在或已删除");
        }
        return comment;
    }

    /**
     * 白名单排序后生成排序 SQL 片段。
     */
    private String buildOrderBySql(CommentQueryDTO query) {
        List<SortUtils.OrderItem> items = SortUtils.resolve(
                query.getSortFields(), query.getSortOrder(), COMMENT_SORT_WHITELIST);
        if (items.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (SortUtils.OrderItem item : items) {
            String column;
            if ("likeCount".equals(item.getField())) {
                column = "c.like_count";
            } else if ("id".equals(item.getField())) {
                column = "c.id";
            } else {
                column = "c.create_time";
            }
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(column).append(item.isAsc() ? " ASC" : " DESC");
        }
        return builder.toString();
    }
}
