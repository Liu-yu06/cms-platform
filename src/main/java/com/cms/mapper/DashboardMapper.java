package com.cms.mapper;

import com.cms.vo.ArticleStatusStatVO;
import com.cms.vo.CategoryArticleStatVO;
import com.cms.vo.CustomerLevelStatVO;
import com.cms.vo.DashboardRecentArticleVO;
import com.cms.vo.DashboardRecentLogVO;
import com.cms.vo.TrendStatVO;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 仪表盘统计 Mapper。
 * <p>
 * 全部为只读聚合查询，跨域读取 sys_user / cms_article / cms_category /
 * cms_customer / sys_operation_log 的统计值，不创建这些表的实体与完整 Mapper，
 * 数字一律由 SQL 聚合产生，服务层禁止伪造。
 *
 * @author cms-customer-domain
 */
public interface DashboardMapper {

    /**
     * 注册用户数（未删除）。
     *
     * @return 用户数
     */
    Long countUsers();

    /**
     * 文章总数（未删除）。
     *
     * @return 文章数
     */
    Long countArticles();

    /**
     * 已发布文章数。
     *
     * @return 已发布文章数
     */
    Long countPublishedArticles();

    /**
     * 分类总数（未删除）。
     *
     * @return 分类数
     */
    Long countCategories();

    /**
     * 客户总数（未删除）。
     *
     * @return 客户数
     */
    Long countCustomers();

    /**
     * 成交客户数。
     *
     * @return 成交客户数
     */
    Long countDealCustomers();

    /**
     * 今日新增客户数。
     *
     * @return 今日新增客户数
     */
    Long countTodayNewCustomers();

    /**
     * 今日操作日志条数。
     *
     * @return 今日操作数
     */
    Long countTodayOperations();

    /**
     * 累计成交金额。
     *
     * @return 成交金额合计
     */
    java.math.BigDecimal sumDealAmount();

    /**
     * 待跟进客户数：未流失且下次联系时间非空。
     *
     * @return 待跟进客户数
     */
    Long countPendingFollowUp();

    /**
     * 按文章状态分组统计。
     *
     * @return 文章状态分布
     */
    List<ArticleStatusStatVO> countArticleGroupByStatus();

    /**
     * 按分类分组统计文章数。
     *
     * @return 分类文章分布
     */
    List<CategoryArticleStatVO> countArticleGroupByCategory();

    /**
     * 按客户等级分组统计。
     *
     * @return 客户等级分布
     */
    List<CustomerLevelStatVO> countCustomerGroupByLevel();

    /**
     * 指定起始时间之后的客户新增趋势（按日期分组）。
     *
     * @param startTime 起始时间
     * @return 每日客户数，仅填充 date 与 customerCount
     */
    List<TrendStatVO> selectCustomerTrend(@Param("startTime") Date startTime);

    /**
     * 指定起始时间之后的文章发布趋势（按日期分组）。
     *
     * @param startTime 起始时间
     * @return 每日文章数，仅填充 date 与 articleCount
     */
    List<TrendStatVO> selectArticleTrend(@Param("startTime") Date startTime);

    /**
     * 指定起始时间之后的操作日志趋势（按日期分组）。
     *
     * @param startTime 起始时间
     * @return 每日操作数，仅填充 date 与 operationCount
     */
    List<TrendStatVO> selectOperationTrend(@Param("startTime") Date startTime);

    /**
     * 最新文章列表（按创建时间倒序）。
     *
     * @param limit 条数上限
     * @return 最新文章
     */
    List<DashboardRecentArticleVO> selectRecentArticles(@Param("limit") int limit);

    /**
     * 最新操作日志列表（按创建时间倒序）。
     *
     * @param limit 条数上限
     * @return 最新操作
     */
    List<DashboardRecentLogVO> selectRecentLogs(@Param("limit") int limit);
}
