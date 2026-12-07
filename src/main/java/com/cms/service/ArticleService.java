package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.ArticleAuditDTO;
import com.cms.dto.ArticleCreateDTO;
import com.cms.dto.ArticleQueryDTO;
import com.cms.dto.ArticleUpdateDTO;
import com.cms.entity.Article;
import com.cms.vo.ArticleDetailVO;
import com.cms.vo.ArticleListVO;
import com.cms.vo.ArticleOptionVO;
import com.cms.vo.ArticleStatusStatVO;

import java.util.List;

/**
 * 文章服务接口。
 * <p>
 * 负责文章生命周期管理：创建、编辑、提交审核、审核、发布、下架、置顶与批量操作，
 * 并维护文章与标签的多对多关系。
 *
 * @author cms-content
 */
public interface ArticleService extends IService<Article> {

    /**
     * 多条件分页查询文章列表。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<ArticleListVO> pageArticles(ArticleQueryDTO query);

    /**
     * 查询文章详情并将浏览量自增一次。
     *
     * @param id 文章 ID
     * @return 文章详情
     */
    ArticleDetailVO viewArticle(Long id);

    /**
     * 新增文章，默认草稿状态。
     *
     * @param dto 新增入参
     * @return 新文章 ID
     */
    Long createArticle(ArticleCreateDTO dto);

    /**
     * 修改文章，仅草稿与审核驳回状态允许编辑。
     *
     * @param dto 修改入参
     */
    void updateArticle(ArticleUpdateDTO dto);

    /**
     * 删除单篇文章（逻辑删除并清理标签关联）。
     *
     * @param id 文章 ID
     */
    void deleteArticle(Long id);

    /**
     * 批量删除文章。
     *
     * @param ids 文章 ID 列表
     */
    void deleteArticles(List<Long> ids);

    /**
     * 提交审核：草稿/已驳回/已下架 → 待审核。
     *
     * @param id 文章 ID
     */
    void submitArticle(Long id);

    /**
     * 审核文章：待审核 → 已发布 或 已驳回。
     *
     * @param id  文章 ID
     * @param dto 审核入参
     */
    void auditArticle(Long id, ArticleAuditDTO dto);

    /**
     * 批量发布：仅待审核/已下架状态允许。
     *
     * @param ids 文章 ID 列表
     */
    void batchPublish(List<Long> ids);

    /**
     * 批量下架：仅已发布状态允许。
     *
     * @param ids 文章 ID 列表
     */
    void batchOffline(List<Long> ids);

    /**
     * 切换文章置顶状态。
     *
     * @param id    文章 ID
     * @param isTop 0 否 1 是
     */
    void toggleTop(Long id, Integer isTop);

    /**
     * 切换文章推荐状态。
     *
     * @param id          文章 ID
     * @param isRecommend 0 否 1 是
     */
    void toggleRecommend(Long id, Integer isRecommend);

    /**
     * 文章点赞：点赞数 +1。
     *
     * @param id 文章 ID
     */
    void likeArticle(Long id);

    /**
     * 查询与指定文章同标签的相关文章列表（前台推荐位）。
     *
     * @param articleId 文章 ID
     * @param limit     返回条数
     * @return 相关文章列表
     */
    List<ArticleListVO> listRelatedArticles(Long articleId, int limit);

    /**
     * 文章下拉选项列表。
     *
     * @return 选项列表
     */
    List<ArticleOptionVO> listOptions();

    /**
     * 文章状态分布统计。
     *
     * @return 统计列表
     */
    List<ArticleStatusStatVO> statusStat();
}
