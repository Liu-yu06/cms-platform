package com.cms.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.ResultCode;
import com.cms.common.UserContext;
import com.cms.entity.Article;
import com.cms.entity.ArticleHistory;
import com.cms.mapper.ArticleHistoryMapper;
import com.cms.mapper.ArticleMapper;
import com.cms.mapper.CategoryMapper;
import com.cms.service.ArticleHistoryService;
import com.cms.vo.ArticleHistoryVO;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 文章历史版本服务实现。
 * <p>
 * 快照与回滚规则：
 * <ul>
 *   <li>快照在文章修改事务提交之后由切面触发，写入失败只记录日志，不影响已保存的修改。</li>
 *   <li>回滚仅允许作用于草稿与已驳回状态的文章，与文章编辑规则保持一致。</li>
 *   <li>回滚时先为当前内容存档，再写回目标版本的内容类字段；
 *       状态、浏览量、置顶等运营字段不随内容回滚。</li>
 * </ul>
 *
 * @author cms-content
 */
@Service
public class ArticleHistoryServiceImpl extends ServiceImpl<ArticleHistoryMapper, ArticleHistory>
        implements ArticleHistoryService {

    private static final Logger LOGGER = Logger.getLogger(ArticleHistoryServiceImpl.class);

    /** 版本产生方式：编辑保存 */
    private static final String CHANGE_TYPE_EDIT = ArticleHistory.CHANGE_TYPE_EDIT;

    /** 版本产生方式：回滚前存档 */
    private static final String CHANGE_TYPE_ROLLBACK = ArticleHistory.CHANGE_TYPE_ROLLBACK;

    private final ArticleMapper articleMapper;

    private final CategoryMapper categoryMapper;

    public ArticleHistoryServiceImpl(ArticleMapper articleMapper, CategoryMapper categoryMapper) {
        this.articleMapper = articleMapper;
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<ArticleHistoryVO> listHistory(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章 ID 不能为空");
        }
        List<ArticleHistoryVO> list = baseMapper.selectHistoryList(articleId);
        for (ArticleHistoryVO vo : list) {
            vo.setChangeTypeName(CHANGE_TYPE_ROLLBACK.equals(vo.getChangeType())
                    ? "回滚前存档" : "编辑保存");
        }
        return list;
    }

    @Override
    public void snapshotArticle(Long articleId) {
        if (articleId == null) {
            return;
        }
        String editorName = resolveEditorName();
        // XML 方式写入不经过审计字段自动填充，操作人信息显式传入
        int rows = baseMapper.insertSnapshot(articleId, UserContext.getUserId(), editorName,
                CHANGE_TYPE_EDIT);
        if (rows == 0) {
            LOGGER.warn("文章版本快照未写入，文章不存在或已删除：id=" + articleId);
        }
    }

    @Override
    public ArticleHistory getHistory(Long articleId, Long historyId) {
        ArticleHistory history = requireBelongingHistory(articleId, historyId);
        return history;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer rollbackArticle(Long articleId, Long historyId) {
        // 1. 文章必须存在且处于可编辑状态
        Article article = articleId == null ? null : articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在或已删除");
        }
        if (!ArticleServiceImpl.isEditable(article.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "当前文章状态不允许回滚，仅草稿与已驳回文章可回滚");
        }
        ArticleHistory target = requireBelongingHistory(articleId, historyId);

        // 2. 回滚前先把当前内容存档，保证被覆盖的内容仍可找回
        int before = baseMapper.countByArticleId(articleId);
        baseMapper.insertSnapshot(articleId, UserContext.getUserId(), resolveEditorName(),
                CHANGE_TYPE_ROLLBACK);

        // 3. 把目标版本的内容类字段写回文章，直接走 Mapper，避免再次触发编辑快照切面
        Article restore = new Article();
        restore.setId(articleId);
        restore.setTitle(target.getTitle());
        restore.setCategoryId(target.getCategoryId());
        restore.setSummary(target.getSummary());
        restore.setContent(target.getContent());
        restore.setCoverImage(target.getCoverImage());
        restore.setArticleType(target.getArticleType());
        restore.setSource(target.getSource());
        restore.setSourceUrl(target.getSourceUrl());
        articleMapper.updateById(restore);

        // 4. 回滚可能改变文章归属分类，刷新新旧分类的关联文章数
        Long oldCategoryId = article.getCategoryId();
        refreshCategoryCount(oldCategoryId);
        if (target.getCategoryId() != null && !target.getCategoryId().equals(oldCategoryId)) {
            refreshCategoryCount(target.getCategoryId());
        }

        LOGGER.info("文章回滚完成，id=" + articleId + "，回滚到版本 "
                + target.getVersionNo() + "，回滚前内容已存为版本 " + (before + 1));
        return before + 1;
    }

    /**
     * 重新统计分类直属文章数并回写冗余字段。
     *
     * @param categoryId 分类 ID，可为空
     */
    private void refreshCategoryCount(Long categoryId) {
        if (categoryId == null) {
            return;
        }
        Long count = articleMapper.countByCategoryId(categoryId);
        categoryMapper.updateArticleCount(categoryId, count == null ? 0 : count.intValue());
    }

    /**
     * 校验版本存在且属于指定文章，防止跨文章越权回滚。
     */
    private ArticleHistory requireBelongingHistory(Long articleId, Long historyId) {
        if (articleId == null || historyId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章 ID 与版本 ID 不能为空");
        }
        ArticleHistory history = baseMapper.selectById(historyId);
        if (history == null || !articleId.equals(history.getArticleId())) {
            throw new BusinessException(ResultCode.NOT_FOUND, "历史版本不存在或不属于该文章");
        }
        return history;
    }

    /**
     * 解析当前操作人姓名，无登录上下文时记为系统。
     */
    private String resolveEditorName() {
        if (UserContext.getContext() != null && UserContext.getUsername() != null) {
            return UserContext.getUsername();
        }
        return "system";
    }
}
