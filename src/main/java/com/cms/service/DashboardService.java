package com.cms.service;

import com.cms.vo.ArticleStatusStatVO;
import com.cms.vo.CategoryArticleStatVO;
import com.cms.vo.CustomerLevelStatVO;
import com.cms.vo.DashboardRecentArticleVO;
import com.cms.vo.DashboardRecentLogVO;
import com.cms.vo.DashboardSummaryVO;
import com.cms.vo.TrendStatVO;

import java.util.List;

/**
 * 仪表盘统计服务接口。
 * <p>
 * 所有数字均来自 Mapper 聚合 SQL，服务层只做组装与
 * 趋势日期补零，不允许在 Java 中伪造统计值。
 *
 * @author cms-customer-domain
 */
public interface DashboardService {

    /**
     * 首页汇总卡片。
     *
     * @return 汇总数据
     */
    DashboardSummaryVO summary();

    /**
     * 文章状态分布。
     *
     * @return 分布列表
     */
    List<ArticleStatusStatVO> articleStatusDistribution();

    /**
     * 按分类统计文章数。
     *
     * @return 分布列表
     */
    List<CategoryArticleStatVO> categoryArticleDistribution();

    /**
     * 按等级统计客户数。
     *
     * @return 分布列表
     */
    List<CustomerLevelStatVO> customerLevelDistribution();

    /**
     * 趋势数据。
     *
     * @param days 天数：7 或 30，非法值默认 7
     * @return 按天补齐的趋势序列
     */
    List<TrendStatVO> trend(Integer days);

    /**
     * 最新文章列表。
     *
     * @param limit 条数，默认 5，上限 20
     * @return 最新文章
     */
    List<DashboardRecentArticleVO> recentArticles(Integer limit);

    /**
     * 最新操作列表。
     *
     * @param limit 条数，默认 5，上限 20
     * @return 最新操作
     */
    List<DashboardRecentLogVO> recentLogs(Integer limit);
}
