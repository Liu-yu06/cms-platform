package com.cms.service.impl;

import com.cms.common.BusinessException;
import com.cms.common.ResultCode;
import com.cms.mapper.DashboardMapper;
import com.cms.service.DashboardService;
import com.cms.vo.ArticleStatusStatVO;
import com.cms.vo.CategoryArticleStatVO;
import com.cms.vo.CustomerLevelStatVO;
import com.cms.vo.DashboardRecentArticleVO;
import com.cms.vo.DashboardRecentLogVO;
import com.cms.vo.DashboardSummaryVO;
import com.cms.vo.TrendStatVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘统计服务实现。
 * <p>
 * 汇总数字全部由 DashboardMapper 的聚合 SQL 真实计算；
 * 趋势数据按天合并三条 SQL 结果，并补齐区间内无数据的日期（补 0），
 * 不缓存、不伪造任何统计值。
 *
 * @author cms-customer-domain
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    /** 日期格式：趋势横轴 */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    /** 趋势天数白名单：7 天或 30 天 */
    private static final int TREND_DAYS_DEFAULT = 7;

    private static final int TREND_DAYS_30 = 30;

    private final DashboardMapper dashboardMapper;

    public DashboardServiceImpl(DashboardMapper dashboardMapper) {
        this.dashboardMapper = dashboardMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryVO summary() {
        DashboardSummaryVO vo = new DashboardSummaryVO();
        // 用户总数：sys_user 未删除记录
        vo.setUserCount(zeroIfNull(dashboardMapper.countUsers()));
        // 文章总数：cms_article 未删除记录
        vo.setArticleCount(zeroIfNull(dashboardMapper.countArticles()));
        // 已发布文章数：状态 = 2
        vo.setPublishedArticleCount(zeroIfNull(dashboardMapper.countPublishedArticles()));
        // 分类总数：cms_category 未删除记录
        vo.setCategoryCount(zeroIfNull(dashboardMapper.countCategories()));
        // 客户总数：cms_customer 未删除记录
        vo.setCustomerCount(zeroIfNull(dashboardMapper.countCustomers()));
        // 成交客户数：状态 = 3
        vo.setDealCustomerCount(zeroIfNull(dashboardMapper.countDealCustomers()));
        // 今日新增客户数：create_time 为当天
        vo.setTodayNewCustomerCount(zeroIfNull(dashboardMapper.countTodayNewCustomers()));
        // 今日操作次数：sys_operation_log 当天记录
        vo.setTodayOperationCount(zeroIfNull(dashboardMapper.countTodayOperations()));
        // 累计成交金额：SUM(deal_amount)
        BigDecimal amount = dashboardMapper.sumDealAmount();
        vo.setTotalDealAmount(amount == null ? BigDecimal.ZERO : amount);
        // 待跟进客户数：未流失且已排下次联系时间
        vo.setPendingFollowUpCount(zeroIfNull(dashboardMapper.countPendingFollowUp()));
        return vo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ArticleStatusStatVO> articleStatusDistribution() {
        return dashboardMapper.countArticleGroupByStatus();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryArticleStatVO> categoryArticleDistribution() {
        return dashboardMapper.countArticleGroupByCategory();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CustomerLevelStatVO> customerLevelDistribution() {
        return dashboardMapper.countCustomerGroupByLevel();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrendStatVO> trend(Integer days) {
        int span = normalizeDays(days == null ? TREND_DAYS_DEFAULT : days);
        // 起始时间：span-1 天前的 00:00:00，覆盖完整自然日区间
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        calendar.add(Calendar.DAY_OF_MONTH, -(span - 1));
        Date startTime = calendar.getTime();

        // 三条独立聚合序列：客户数 / 文章数 / 操作日志数
        // 各自 SQL 按 DATE(create_time) 分组，Java 不伪造任何数字
        List<TrendStatVO> customerTrend = dashboardMapper.selectCustomerTrend(startTime);
        List<TrendStatVO> articleTrend = dashboardMapper.selectArticleTrend(startTime);
        List<TrendStatVO> operationTrend = dashboardMapper.selectOperationTrend(startTime);

        // 合并三条序列并按自然日补齐缺失日，纯函数逻辑见 TrendMergeSupport
        return TrendMergeSupport.merge(startTime, span, customerTrend, articleTrend, operationTrend);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DashboardRecentArticleVO> recentArticles(Integer limit) {
        return dashboardMapper.selectRecentArticles(normalizeLimit(limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DashboardRecentLogVO> recentLogs(Integer limit) {
        return dashboardMapper.selectRecentLogs(normalizeLimit(limit));
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 空 Long 归零。
     */
    private Long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }

    /**
     * 趋势天数归一：仅允许 7 或 30，其余非法值抛业务异常，便于单测覆盖。
     */
    static int normalizeDays(Integer days) {
        if (days == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "趋势天数仅支持 7 或 30");
        }
        if (days == TREND_DAYS_30) {
            return TREND_DAYS_30;
        }
        if (days == TREND_DAYS_DEFAULT) {
            return TREND_DAYS_DEFAULT;
        }
        throw new BusinessException(ResultCode.PARAM_ERROR, "趋势天数仅支持 7 或 30");
    }

    /**
     * 列表条数归一：默认 5，区间 1-20。
     */
    private int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return 5;
        }
        return Math.min(limit, 20);
    }
}
