package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cms.dto.ArticleQueryDTO;
import com.cms.entity.Article;
import com.cms.vo.ArticleDetailVO;
import com.cms.vo.ArticleListVO;
import com.cms.vo.ArticleStatusStatVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 文章 Mapper。
 * <p>
 * 列表分页查询通过 XML LEFT JOIN cms_category、sys_user 并以
 * &lt;collection&gt; 一次查出标签集合，杜绝 N+1 循环单查。
 *
 * @author cms-content
 */
public interface ArticleMapper extends BaseMapper<Article> {

    /**
     * 多条件分页查询文章列表（带分类名与标签集合）。
     *
     * @param page        MP 分页对象
     * @param query       查询条件
     * @param categoryIds 分类 ID 集合（含子分类展开结果），可为空
     * @param orderBySql  白名单校验后的排序片段
     * @return 分页结果
     */
    IPage<ArticleListVO> selectArticlePage(IPage<ArticleListVO> page,
                                           @Param("query") ArticleQueryDTO query,
                                           @Param("categoryIds") List<Long> categoryIds,
                                           @Param("orderBySql") String orderBySql);

    /**
     * 查询文章详情（含正文与标签集合）。
     *
     * @param id 文章 ID
     * @return 文章详情 VO
     */
    ArticleDetailVO selectArticleDetailById(@Param("id") Long id);

    /**
     * 文章浏览量原子自增。
     *
     * @param id 文章 ID
     * @return 影响行数
     */
    int incrementViewCount(@Param("id") Long id);

    /**
     * 文章点赞数原子自增。
     *
     * @param id 文章 ID
     * @return 影响行数
     */
    int incrementLikeCount(@Param("id") Long id);

    /**
     * 按标签集合查询相关文章（排除自身，仅已发布）。
     *
     * @param excludeArticleId 排除的文章 ID
     * @param tagIds           标签 ID 集合
     * @param limit            返回条数
     * @return 相关文章列表
     */
    List<ArticleListVO> selectRelatedByTagIds(@Param("excludeArticleId") Long excludeArticleId,
                                              @Param("tagIds") List<Long> tagIds,
                                              @Param("limit") int limit);

    /**
     * 文章评论数按增量刷新。
     *
     * @param id    文章 ID
     * @param delta 增量（可为负）
     * @return 影响行数
     */
    int refreshCommentCount(@Param("id") Long id, @Param("delta") int delta);

    /**
     * 按分类统计文章数量（仪表盘与分类文章数统计用）。
     *
     * @return 分类 ID、分类名称与文章数
     */
    List<Map<String, Object>> countArticleGroupByCategory();

    /**
     * 统计指定分类下未删除文章数量。
     *
     * @param categoryId 分类 ID
     * @return 文章数量
     */
    Long countByCategoryId(@Param("categoryId") Long categoryId);

    /**
     * 按文章状态分组统计数量。
     *
     * @return 状态统计列表
     */
    List<ArticleStatusStatVO> countGroupByStatus();

    /**
     * 一次关联查询取回文章及分类名称（N+1 对照接口的“优化后”写法）。
     *
     * @param limit 返回条数
     * @return 文章 ID、标题、分类 ID 与分类名称
     */
    List<ArticleListVO> selectArticleCategoryList(@Param("limit") int limit);
}
