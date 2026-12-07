package com.cms.service.impl;

import com.cms.vo.TrendStatVO;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 趋势序列合并工具。
 * <p>
 * 把「客户新增 / 文章发布 / 操作日志」三条独立的按日聚合序列
 * 合并到同一张日期表上，并补齐区间内没有数据的自然日（补 0），
 * 保证前端折线图连续。该类为纯函数，便于单元测试覆盖。
 *
 * @author cms-customer-domain
 */
final class TrendMergeSupport {

    /** 日期格式：横轴 */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private TrendMergeSupport() {
    }

    /**
     * 合并三条序列并按自然日补齐。
     *
     * @param startTime 起始日期（含当日）
     * @param span      天数
     * @param customer  客户新增序列（可能为 null）
     * @param article   文章发布序列（可能为 null）
     * @param operation 操作日志序列（可能为 null）
     * @return 连续日期的趋势序列
     */
    static List<TrendStatVO> merge(Date startTime, int span,
                                    List<TrendStatVO> customer,
                                    List<TrendStatVO> article,
                                    List<TrendStatVO> operation) {
        Map<String, TrendStatVO> merged = new HashMap<>();
        fill(merged, customer, Metric.CUSTOMER);
        fill(merged, article, Metric.ARTICLE);
        fill(merged, operation, Metric.OPERATION);

        Calendar calendar = Calendar.getInstance();
        calendar.setTime(startTime);
        trimToDayStart(calendar);
        SimpleDateFormat sdf = new SimpleDateFormat(DATE_PATTERN);
        List<TrendStatVO> result = new ArrayList<>(span);
        for (int i = 0; i < span; i++) {
            String date = sdf.format(calendar.getTime());
            TrendStatVO day = merged.get(date);
            if (day == null) {
                day = new TrendStatVO(date, 0L, 0L, 0L);
            }
            result.add(day);
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }
        return result;
    }

    /**
     * 单序列填充进 map。
     */
    private static void fill(Map<String, TrendStatVO> merged,
                             List<TrendStatVO> series,
                             Metric metric) {
        if (series == null) {
            return;
        }
        for (TrendStatVO row : series) {
            if (row == null || row.getDate() == null) {
                continue;
            }
            TrendStatVO exist = merged.get(row.getDate());
            if (exist == null) {
                exist = new TrendStatVO(row.getDate(), 0L, 0L, 0L);
                merged.put(row.getDate(), exist);
            }
            long value = zeroIfNull(metric.extract(row));
            metric.assign(exist, value);
        }
    }

    /**
     * 空 Long 归零。
     */
    private static long zeroIfNull(Long value) {
        return value == null ? 0L : value;
    }

    /**
     * 把日历截到当天 00:00:00。
     */
    private static void trimToDayStart(Calendar calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
    }

    /**
     * 指标列枚举，避免在合并代码中写三处 if 分支。
     */
    private enum Metric {

        CUSTOMER {
            @Override
            Long extract(TrendStatVO row) {
                return row.getCustomerCount();
            }

            @Override
            void assign(TrendStatVO target, long value) {
                target.setCustomerCount(value);
            }
        },
        ARTICLE {
            @Override
            Long extract(TrendStatVO row) {
                return row.getArticleCount();
            }

            @Override
            void assign(TrendStatVO target, long value) {
                target.setArticleCount(value);
            }
        },
        OPERATION {
            @Override
            Long extract(TrendStatVO row) {
                return row.getOperationCount();
            }

            @Override
            void assign(TrendStatVO target, long value) {
                target.setOperationCount(value);
            }
        };

        /** 从序列行取值。 */
        abstract Long extract(TrendStatVO row);

        /** 把值写入合并后的行。 */
        abstract void assign(TrendStatVO target, long value);
    }
}
