package com.cms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.SecurityUtils;
import com.cms.common.SessionUser;
import com.cms.common.enums.ArticleStatusEnum;
import com.cms.common.utils.PageUtils;
import com.cms.common.utils.SortUtils;
import com.cms.dto.ArticleAuditDTO;
import com.cms.dto.ArticleCreateDTO;
import com.cms.dto.ArticleQueryDTO;
import com.cms.dto.ArticleUpdateDTO;
import com.cms.entity.Article;
import com.cms.entity.ArticleTag;
import com.cms.entity.Category;
import com.cms.entity.Tag;
import com.cms.mapper.ArticleMapper;
import com.cms.mapper.ArticleTagMapper;
import com.cms.mapper.CategoryMapper;
import com.cms.mapper.TagMapper;
import com.cms.service.ArticleService;
import com.cms.vo.ArticleDetailVO;
import com.cms.vo.ArticleListVO;
import com.cms.vo.ArticleOptionVO;
import com.cms.vo.ArticleStatusStatVO;
import com.cms.vo.TagVO;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 文章服务实现。
 * <p>
 * 核心规则：
 * <ul>
 *   <li>状态机：草稿(0)→待审核(1)→已发布(2)/已驳回(3)；已发布→已下架(4)；4/3 可重新提交。</li>
 *   <li>批量发布仅允许待审核/已下架；批量下架仅允许已发布。</li>
 *   <li>驳回必须填写审核意见；编辑仅限草稿与驳回状态。</li>
 *   <li>文章与标签经中间表全量覆盖维护。</li>
 * </ul>
 *
 * @author cms-content
 */
@Service
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {

    private static final Logger log = Logger.getLogger(ArticleServiceImpl.class);

    /** 文章列表排序字段白名单 */
    private static final Set<String> ARTICLE_SORT_WHITELIST = new HashSet<>();

    static {
        ARTICLE_SORT_WHITELIST.add("createTime");
        ARTICLE_SORT_WHITELIST.add("publishTime");
        ARTICLE_SORT_WHITELIST.add("viewCount");
        ARTICLE_SORT_WHITELIST.add("commentCount");
        ARTICLE_SORT_WHITELIST.add("sortNo");
        ARTICLE_SORT_WHITELIST.add("isTop");
        ARTICLE_SORT_WHITELIST.add("id");
    }

    /** 白名单字段到物理列的映射（仅服务端可生成，杜绝注入） */
    private static final Map<String, String> SORT_COLUMN_MAP = new HashMap<>();

    static {
        SORT_COLUMN_MAP.put("createTime", "a.create_time");
        SORT_COLUMN_MAP.put("publishTime", "a.publish_time");
        SORT_COLUMN_MAP.put("viewCount", "a.view_count");
        SORT_COLUMN_MAP.put("commentCount", "a.comment_count");
        SORT_COLUMN_MAP.put("sortNo", "a.sort_no");
        SORT_COLUMN_MAP.put("isTop", "a.is_top");
        SORT_COLUMN_MAP.put("id", "a.id");
    }

    private final CategoryMapper categoryMapper;

    private final ArticleTagMapper articleTagMapper;

    private final TagMapper tagMapper;

    /**
     * 构造器注入（推荐）：依赖以 final 声明，便于单测且保证不可变。
     */
    public ArticleServiceImpl(CategoryMapper categoryMapper,
                              ArticleTagMapper articleTagMapper,
                              TagMapper tagMapper) {
        this.categoryMapper = categoryMapper;
        this.articleTagMapper = articleTagMapper;
        this.tagMapper = tagMapper;
    }

    // ==================== 状态机纯逻辑（可独立单测） ====================

    /**
     * 校验当前状态是否允许提交审核。
     * 允许来源：草稿(0)、已驳回(3)、已下架(4)。
     *
     * @param currentStatus 当前文章状态
     */
    public static void checkSubmitable(Integer currentStatus) {
        ArticleStatusEnum status = ArticleStatusEnum.fromCode(currentStatus);
        if (status == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章状态非法，无法提交审核");
        }
        if (status != ArticleStatusEnum.DRAFT
                && status != ArticleStatusEnum.AUDIT_REJECTED
                && status != ArticleStatusEnum.OFFLINE) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "当前状态[" + status.getLabel() + "]不允许提交审核，仅草稿、已驳回、已下架可提交");
        }
    }

    /**
     * 校验当前状态是否允许执行审核动作。
     * 仅待审核(1) 可被审核。
     *
     * @param currentStatus 当前文章状态
     */
    public static void checkAuditable(Integer currentStatus) {
        ArticleStatusEnum status = ArticleStatusEnum.fromCode(currentStatus);
        if (status == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章状态非法，无法审核");
        }
        if (status != ArticleStatusEnum.PENDING_AUDIT) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "当前状态[" + status.getLabel() + "]不允许审核，仅待审核文章可审核");
        }
    }

    /**
     * 校验驳回动作必须携带审核意见。
     *
     * @param auditResult 审核结果
     * @param opinion     审核意见
     */
    public static void checkRejectOpinion(Integer auditResult, String opinion) {
        if (auditResult != null && auditResult == ArticleStatusEnum.AUDIT_REJECTED.getCode()) {
            if (opinion == null || opinion.trim().length() == 0) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "审核驳回时必须填写审核意见");
            }
        }
    }

    /**
     * 校验当前状态是否允许下架。仅已发布(2) 可下架。
     *
     * @param currentStatus 当前文章状态
     */
    public static void checkOfflineable(Integer currentStatus) {
        ArticleStatusEnum status = ArticleStatusEnum.fromCode(currentStatus);
        if (status == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章状态非法，无法下架");
        }
        if (status != ArticleStatusEnum.PUBLISHED) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "当前状态[" + status.getLabel() + "]不允许下架，仅已发布文章可下架");
        }
    }

    /**
     * 校验批量发布：仅待审核(1)/已下架(4) 可批量发布。
     *
     * @param currentStatus 当前文章状态
     */
    public static void checkBatchPublishable(Integer currentStatus) {
        ArticleStatusEnum status = ArticleStatusEnum.fromCode(currentStatus);
        if (status == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章状态非法，无法批量发布");
        }
        if (status != ArticleStatusEnum.PENDING_AUDIT
                && status != ArticleStatusEnum.OFFLINE) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "文章状态[" + status.getLabel() + "]不满足批量发布条件，仅待审核/已下架可发布");
        }
    }

    /**
     * 校验批量下架：仅已发布(2) 可批量下架。
     *
     * @param currentStatus 当前文章状态
     */
    public static void checkBatchOfflineable(Integer currentStatus) {
        ArticleStatusEnum status = ArticleStatusEnum.fromCode(currentStatus);
        if (status == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章状态非法，无法批量下架");
        }
        if (status != ArticleStatusEnum.PUBLISHED) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "文章状态[" + status.getLabel() + "]不满足批量下架条件，仅已发布文章可下架");
        }
    }

    /**
     * 校验文章是否允许编辑。仅草稿(0)/已驳回(3) 可编辑。
     *
     * @param currentStatus 当前文章状态
     * @return 允许编辑返回 true
     */
    public static boolean isEditable(Integer currentStatus) {
        ArticleStatusEnum status = ArticleStatusEnum.fromCode(currentStatus);
        return status == ArticleStatusEnum.DRAFT || status == ArticleStatusEnum.AUDIT_REJECTED;
    }

    // ==================== 业务实现 ====================

    @Override
    public PageResult<ArticleListVO> pageArticles(ArticleQueryDTO query) {
        Page<ArticleListVO> page = PageUtils.buildPage(query.getPageNum(), query.getPageSize());
        List<Long> categoryIds = expandCategoryIds(query.getCategoryId());
        String orderBySql = buildOrderBySql(query.getSortFields(), query.getSortOrder());
        IPage<ArticleListVO> resultPage = baseMapper.selectArticlePage(page, query, categoryIds, orderBySql);
        for (ArticleListVO vo : resultPage.getRecords()) {
            ArticleStatusEnum statusEnum = ArticleStatusEnum.fromCode(vo.getStatus());
            vo.setStatusLabel(statusEnum == null ? "未知" : statusEnum.getLabel());
        }
        return PageResult.of(resultPage);
    }

    @Override
    public ArticleDetailVO viewArticle(Long id) {
        ArticleDetailVO detail = baseMapper.selectArticleDetailById(id);
        if (detail == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在或已删除");
        }
        // 浏览量异步感不强，直接原子自增即可；未命中行不影响主流程
        baseMapper.incrementViewCount(id);
        detail.setViewCount(detail.getViewCount() == null ? 1 : detail.getViewCount() + 1);
        ArticleStatusEnum statusEnum = ArticleStatusEnum.fromCode(detail.getStatus());
        detail.setStatusLabel(statusEnum == null ? "未知" : statusEnum.getLabel());
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createArticle(ArticleCreateDTO dto) {
        checkCategoryEnabled(dto.getCategoryId());
        Article article = new Article();
        article.setTitle(dto.getTitle());
        article.setCategoryId(dto.getCategoryId());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setCoverImage(dto.getCoverImage());
        article.setArticleType(dto.getArticleType());
        article.setSource(dto.getSource());
        article.setSourceUrl(dto.getSourceUrl());
        article.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        article.setIsRecommend(dto.getIsRecommend() == null ? 0 : dto.getIsRecommend());
        article.setIsTop(0);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCommentCount(0);
        article.setFavoriteCount(0);
        article.setStatus(ArticleStatusEnum.DRAFT.getCode());
        // 作者信息取自当前登录人
        try {
            Long userId = SecurityUtils.requireUserId();
            article.setAuthorId(userId);
        } catch (BusinessException ignored) {
            // 未登录场景（如测试或开放接口）不填充作者
            article.setAuthorId(null);
        }
        if (article.getAuthorName() == null) {
            SessionUser currentUser = SecurityUtils.getLoginUser();
            String nickname = currentUser == null ? null : currentUser.getNickname();
            article.setAuthorName(nickname == null ? "佚名" : nickname);
        }
        save(article);
        // 维护标签关联
        bindTags(article.getId(), dto.getTagIds());
        refreshCategoryCount(article.getCategoryId());
        refreshTagCounts(dto.getTagIds());
        log.info("新增文章成功，id=" + article.getId() + "，标题=" + article.getTitle());
        return article.getId();
    }

    /**
     * 按分类重新统计直属文章数并回写冗余字段。
     *
     * @param categoryId 分类 ID，可为空
     */
    private void refreshCategoryCount(Long categoryId) {
        if (categoryId == null) {
            return;
        }
        Long count = baseMapper.countByCategoryId(categoryId);
        categoryMapper.updateArticleCount(categoryId, count == null ? 0 : count.intValue());
    }

    /**
     * 按标签重新统计关联文章数并回写冗余字段，重复 ID 只刷新一次。
     *
     * @param tagIds 标签 ID 列表，可为空
     */
    private void refreshTagCounts(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        for (Long tagId : new HashSet<>(tagIds)) {
            if (tagId == null) {
                continue;
            }
            Long count = articleTagMapper.countArticleRefByTagId(tagId);
            tagMapper.updateArticleCount(tagId, count == null ? 0 : count.intValue());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateArticle(ArticleUpdateDTO dto) {
        Article article = getExisting(dto.getId());
        if (!isEditable(article.getStatus())) {
            throw new BusinessException(ResultCode.CONFLICT,
                    "当前文章状态不允许编辑，仅草稿与已驳回文章可修改");
        }
        checkCategoryEnabled(dto.getCategoryId());
        Long oldCategoryId = article.getCategoryId();
        article.setTitle(dto.getTitle());
        article.setCategoryId(dto.getCategoryId());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setCoverImage(dto.getCoverImage());
        article.setArticleType(dto.getArticleType());
        article.setSource(dto.getSource());
        article.setSourceUrl(dto.getSourceUrl());
        article.setSortNo(dto.getSortNo() == null ? article.getSortNo() : dto.getSortNo());
        article.setIsRecommend(dto.getIsRecommend() == null ? article.getIsRecommend() : dto.getIsRecommend());
        updateById(article);
        // 全量覆盖标签关联
        List<Long> oldTagIds = articleTagMapper.selectTagIdsByArticleId(article.getId());
        articleTagMapper.deleteByArticleId(article.getId());
        bindTags(article.getId(), dto.getTagIds());
        // 文章归属与标签可能变化，刷新新旧分类、标签的关联文章数
        refreshCategoryCount(oldCategoryId);
        refreshCategoryCount(article.getCategoryId());
        refreshTagCounts(oldTagIds);
        refreshTagCounts(dto.getTagIds());
        log.info("修改文章成功，id=" + article.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticle(Long id) {
        Article article = getExisting(id);
        Long categoryId = article.getCategoryId();
        List<Long> tagIds = articleTagMapper.selectTagIdsByArticleId(article.getId());
        removeById(article.getId());
        articleTagMapper.deleteByArticleId(article.getId());
        refreshCategoryCount(categoryId);
        refreshTagCounts(tagIds);
        log.info("删除文章成功，id=" + id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArticles(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "批量删除的文章 ID 列表不能为空");
        }
        List<Article> articles = listByIds(ids);
        Set<Long> categoryIds = new HashSet<>();
        Set<Long> tagIds = new HashSet<>();
        for (Article article : articles) {
            categoryIds.add(article.getCategoryId());
            tagIds.addAll(articleTagMapper.selectTagIdsByArticleId(article.getId()));
        }
        removeByIds(ids);
        for (Long id : ids) {
            articleTagMapper.deleteByArticleId(id);
        }
        for (Long categoryId : categoryIds) {
            refreshCategoryCount(categoryId);
        }
        refreshTagCounts(new ArrayList<>(tagIds));
        log.info("批量删除文章完成，数量=" + ids.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitArticle(Long id) {
        Article article = getExisting(id);
        checkSubmitable(article.getStatus());
        article.setStatus(ArticleStatusEnum.PENDING_AUDIT.getCode());
        updateById(article);
        log.info("文章提交审核，id=" + id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditArticle(Long id, ArticleAuditDTO dto) {
        Article article = getExisting(id);
        checkAuditable(article.getStatus());
        Integer result = dto.getAuditResult();
        checkRejectOpinion(result, dto.getOpinion());
        Long auditorId;
        try {
            auditorId = SecurityUtils.requireUserId();
        } catch (BusinessException e) {
            auditorId = 0L;
        }
        article.setAuditUserId(auditorId);
        article.setAuditTime(new Date());
        article.setAuditOpinion(dto.getOpinion());
        if (result == ArticleStatusEnum.PUBLISHED.getCode()) {
            article.setStatus(ArticleStatusEnum.PUBLISHED.getCode());
            article.setPublishTime(new Date());
        } else if (result == ArticleStatusEnum.AUDIT_REJECTED.getCode()) {
            article.setStatus(ArticleStatusEnum.AUDIT_REJECTED.getCode());
        } else {
            throw new BusinessException(ResultCode.PARAM_ERROR, "审核结果只支持 2 通过或 3 驳回");
        }
        updateById(article);
        log.info("文章审核完成，id=" + id + "，结果=" + result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchPublish(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "批量发布的文章 ID 列表不能为空");
        }
        List<Article> toUpdate = new ArrayList<>();
        Date now = new Date();
        for (Long id : ids) {
            Article article = getExisting(id);
            checkBatchPublishable(article.getStatus());
            article.setStatus(ArticleStatusEnum.PUBLISHED.getCode());
            article.setPublishTime(now);
            toUpdate.add(article);
        }
        updateBatchById(toUpdate);
        log.info("批量发布完成，数量=" + toUpdate.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchOffline(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "批量下架的文章 ID 列表不能为空");
        }
        List<Article> toUpdate = new ArrayList<>();
        Date now = new Date();
        for (Long id : ids) {
            Article article = getExisting(id);
            checkBatchOfflineable(article.getStatus());
            article.setStatus(ArticleStatusEnum.OFFLINE.getCode());
            article.setOffTime(now);
            toUpdate.add(article);
        }
        updateBatchById(toUpdate);
        log.info("批量下架完成，数量=" + toUpdate.size());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleTop(Long id, Integer isTop) {
        Article article = getExisting(id);
        if (isTop == null || (isTop != 0 && isTop != 1)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "置顶标记只能是 0 或 1");
        }
        article.setIsTop(isTop);
        updateById(article);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleRecommend(Long id, Integer isRecommend) {
        Article article = getExisting(id);
        if (isRecommend == null || (isRecommend != 0 && isRecommend != 1)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "推荐标记只能是 0 或 1");
        }
        article.setIsRecommend(isRecommend);
        updateById(article);
        log.info("文章推荐状态变更，id=" + id + "，recommend=" + isRecommend);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeArticle(Long id) {
        Article article = getExisting(id);
        // 仅已发布文章允许前台点赞
        if (article.getStatus() == null
                || article.getStatus() != ArticleStatusEnum.PUBLISHED.getCode()) {
            throw new BusinessException(ResultCode.CONFLICT, "仅已发布文章可点赞");
        }
        baseMapper.incrementLikeCount(id);
    }

    @Override
    public List<ArticleListVO> listRelatedArticles(Long articleId, int limit) {
        if (articleId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章 ID 不能为空");
        }
        int size = limit <= 0 ? 5 : Math.min(limit, 20);
        List<Long> tagIds = articleTagMapper.selectTagIdsByArticleId(articleId);
        if (tagIds.isEmpty()) {
            return new ArrayList<>();
        }
        return baseMapper.selectRelatedByTagIds(articleId, tagIds, size);
    }

    /**
     * 从正文自动截取摘要：去除空白与 HTML 标签后截断到指定长度。
     * 纯字符串处理逻辑，可独立单测。
     *
     * @param content 正文
     * @param maxLen  最大长度
     * @return 摘要文本
     */
    public static String extractSummary(String content, int maxLen) {
        if (content == null || content.trim().length() == 0) {
            return "";
        }
        // 粗略去除 HTML 标签
        String plain = content.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        if (plain.length() <= maxLen) {
            return plain;
        }
        return plain.substring(0, maxLen) + "……";
    }

    @Override
    public List<ArticleOptionVO> listOptions() {
        List<Article> articles = list();
        List<ArticleOptionVO> options = new ArrayList<>();
        for (Article article : articles) {
            options.add(new ArticleOptionVO(article.getId(), article.getTitle(),
                    article.getCategoryId(), article.getStatus()));
        }
        return options;
    }

    @Override
    public List<ArticleStatusStatVO> statusStat() {
        return baseMapper.countGroupByStatus();
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 获取文章实体，不存在则抛业务异常。
     */
    private Article getExisting(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章 ID 不能为空");
        }
        Article article = getById(id);
        if (article == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在或已删除");
        }
        return article;
    }

    /**
     * 校验分类存在且启用。
     */
    private void checkCategoryEnabled(Long categoryId) {
        if (categoryId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "所属分类不能为空");
        }
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "所选分类不存在");
        }
        if (category.getStatus() == null || category.getStatus() != 1) {
            throw new BusinessException(ResultCode.CONFLICT, "所选分类已停用，不能发布文章");
        }
    }

    /**
     * 绑定文章标签：一次性查出全部标签并校验存在后写入中间表。
     * 逐个标签单查属于典型的 N+1 写法，标签数量越多查询次数越多；
     * 改为一次 IN 查询后，查询次数固定为“1 次校验 + 标签数条插入”。
     */
    private void bindTags(Long articleId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        Set<Long> distinct = new HashSet<>(tagIds);
        // 一次查出所有存在的标签，替代循环 selectById
        List<Tag> existingTags = tagMapper.selectBatchIds(distinct);
        Set<Long> existingIds = new HashSet<>();
        for (Tag tag : existingTags) {
            existingIds.add(tag.getId());
        }
        for (Long tagId : distinct) {
            if (!existingIds.contains(tagId)) {
                throw new BusinessException(ResultCode.NOT_FOUND, "标签不存在：id=" + tagId);
            }
            ArticleTag relation = new ArticleTag();
            relation.setArticleId(articleId);
            relation.setTagId(tagId);
            articleTagMapper.insert(relation);
        }
    }

    /**
     * 展开分类及其全部子孙分类的 ID（逐层按 parent_id 查询，带层数保护）。
     * 父分类的文章页需要连同子分类下的文章一起展示。
     *
     * @param categoryId 分类 ID
     * @return 包含自身与全部后代分类的 ID 列表；入参为空时返回 null 表示不过滤
     */
    private List<Long> expandCategoryIds(Long categoryId) {
        if (categoryId == null) {
            return null;
        }
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Category::getId, Category::getParentId);
        return expandSubtreeIds(categoryMapper.selectList(wrapper), categoryId);
    }

    /**
     * 在全量分类中展开指定分类及其全部后代的 ID（纯逻辑，可单测）。
     * <p>
     * 一次加载全部分类后仅在内存中遍历；用 visited 集合防止脏数据成环导致死循环。
     *
     * @param allCategories 全量分类（至少包含 ID 与父 ID）
     * @param rootId        起始分类 ID
     * @return 包含起始分类与全部后代分类的 ID 列表，按广度优先顺序
     */
    public static List<Long> expandSubtreeIds(List<Category> allCategories, Long rootId) {
        List<Long> result = new ArrayList<>();
        if (rootId == null || allCategories == null || allCategories.isEmpty()) {
            return result;
        }
        Map<Long, List<Long>> childrenMap = new HashMap<>();
        for (Category category : allCategories) {
            Long parentId = category.getParentId() == null ? 0L : category.getParentId();
            List<Long> children = childrenMap.get(parentId);
            if (children == null) {
                children = new ArrayList<>();
                childrenMap.put(parentId, children);
            }
            children.add(category.getId());
        }
        Set<Long> visited = new HashSet<>();
        List<Long> current = new ArrayList<>();
        current.add(rootId);
        while (!current.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (Long id : current) {
                if (id == null || !visited.add(id)) {
                    continue;
                }
                result.add(id);
                List<Long> children = childrenMap.get(id);
                if (children != null) {
                    next.addAll(children);
                }
            }
            current = next;
        }
        return result;
    }

    /**
     * 基于白名单解析排序参数，生成物理列排序 SQL 片段。
     * 排序字段经 SortUtils 白名单校验后才会进入拼接，杜绝注入。
     */
    private String buildOrderBySql(String sortFields, String sortOrder) {
        List<SortUtils.OrderItem> items = SortUtils.resolve(sortFields, sortOrder, ARTICLE_SORT_WHITELIST);
        if (items.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (SortUtils.OrderItem item : items) {
            String column = SORT_COLUMN_MAP.get(item.getField());
            if (column == null) {
                // 白名单命中即必有映射，防御性兜底
                continue;
            }
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(column).append(item.isAsc() ? " ASC" : " DESC");
        }
        return builder.length() == 0 ? null : builder.toString();
    }
}
