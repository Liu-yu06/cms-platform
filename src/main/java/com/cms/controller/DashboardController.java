package com.cms.controller;

import com.cms.annotation.RequiresPermission;
import com.cms.common.Result;
import com.cms.service.DashboardService;
import com.cms.vo.ArticleStatusStatVO;
import com.cms.vo.CategoryArticleStatVO;
import com.cms.vo.CustomerLevelStatVO;
import com.cms.vo.DashboardRecentArticleVO;
import com.cms.vo.DashboardRecentLogVO;
import com.cms.vo.DashboardSummaryVO;
import com.cms.vo.TrendStatVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 仪表盘控制器。
 * <p>
 * 路径遵循 CONTRACT 8.14，全部为只读查询，统一需要 monitor:dashboard:list 权限。
 *
 * @author cms-customer-domain
 */
@RestController
@RequestMapping("/api/dashboard")
@RequiresPermission("monitor:dashboard:list")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 首页汇总卡片。
     */
    @GetMapping("/summary")
    public Result<DashboardSummaryVO> summary() {
        return Result.success(dashboardService.summary());
    }

    /**
     * 文章状态分布。
     */
    @GetMapping("/article-status")
    public Result<List<ArticleStatusStatVO>> articleStatus() {
        return Result.success(dashboardService.articleStatusDistribution());
    }

    /**
     * 按分类统计文章数。
     */
    @GetMapping("/category-articles")
    public Result<List<CategoryArticleStatVO>> categoryArticles() {
        return Result.success(dashboardService.categoryArticleDistribution());
    }

    /**
     * 按等级统计客户数。
     */
    @GetMapping("/customer-level")
    public Result<List<CustomerLevelStatVO>> customerLevel() {
        return Result.success(dashboardService.customerLevelDistribution());
    }

    /**
     * 趋势数据（7 / 30 天）。
     */
    @GetMapping("/trend")
    public Result<List<TrendStatVO>> trend(@RequestParam(value = "days", required = false) Integer days) {
        return Result.success(dashboardService.trend(days));
    }

    /**
     * 最新文章。
     */
    @GetMapping("/recent-articles")
    public Result<List<DashboardRecentArticleVO>> recentArticles(
            @RequestParam(value = "limit", required = false) Integer limit) {
        return Result.success(dashboardService.recentArticles(limit));
    }

    /**
     * 最新操作。
     */
    @GetMapping("/recent-logs")
    public Result<List<DashboardRecentLogVO>> recentLogs(
            @RequestParam(value = "limit", required = false) Integer limit) {
        return Result.success(dashboardService.recentLogs(limit));
    }
}
