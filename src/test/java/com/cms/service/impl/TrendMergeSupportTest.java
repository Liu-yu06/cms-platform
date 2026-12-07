package com.cms.service.impl;

import com.cms.vo.TrendStatVO;
import org.junit.Assert;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * 趋势序列合并工具测试。
 * <p>
 * 验证三条独立聚合序列能按日期合并，缺失日期补零。
 *
 * @author cms-customer-domain
 */
public class TrendMergeSupportTest {

    @Test
    public void testMergeEmptySeriesFillsZero() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date start = sdf.parse("2026-11-01");
        List<TrendStatVO> result = TrendMergeSupport.merge(start, 3, null, null, null);
        Assert.assertEquals(3, result.size());
        Assert.assertEquals("2026-11-01", result.get(0).getDate());
        Assert.assertEquals("2026-11-03", result.get(2).getDate());
        Assert.assertEquals(Long.valueOf(0L), result.get(1).getCustomerCount());
    }

    @Test
    public void testMergeThreeSeries() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date start = sdf.parse("2026-11-01");
        List<TrendStatVO> customer = Arrays.asList(new TrendStatVO("2026-11-01", 2L, null, null));
        List<TrendStatVO> article = Arrays.asList(new TrendStatVO("2026-11-02", null, 3L, null));
        List<TrendStatVO> operation = Arrays.asList(new TrendStatVO("2026-11-03", null, null, 5L));
        List<TrendStatVO> result = TrendMergeSupport.merge(start, 3, customer, article, operation);
        Assert.assertEquals(Long.valueOf(2L), result.get(0).getCustomerCount());
        Assert.assertEquals(Long.valueOf(3L), result.get(1).getArticleCount());
        Assert.assertEquals(Long.valueOf(5L), result.get(2).getOperationCount());
    }

    @Test
    public void testMergeMissingDayZero() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date start = sdf.parse("2026-11-01");
        List<TrendStatVO> customer = new ArrayList<>();
        customer.add(new TrendStatVO("2026-11-01", 4L, null, null));
        List<TrendStatVO> result = TrendMergeSupport.merge(start, 3, customer, null, null);
        Assert.assertEquals(Long.valueOf(4L), result.get(0).getCustomerCount());
        Assert.assertEquals(Long.valueOf(0L), result.get(1).getCustomerCount());
        Assert.assertEquals(Long.valueOf(0L), result.get(2).getArticleCount());
    }

    @Test
    public void testMergeSameDayAllMetrics() throws Exception {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        Date start = sdf.parse("2026-11-01");
        TrendStatVO c = new TrendStatVO("2026-11-01", 1L, null, null);
        TrendStatVO a = new TrendStatVO("2026-11-01", null, 2L, null);
        TrendStatVO o = new TrendStatVO("2026-11-01", null, null, 3L);
        List<TrendStatVO> result = TrendMergeSupport.merge(start, 1,
                new ArrayList<>(Arrays.asList(c)),
                new ArrayList<>(Arrays.asList(a)),
                new ArrayList<>(Arrays.asList(o)));
        Assert.assertEquals(1, result.size());
        Assert.assertEquals(Long.valueOf(1L), result.get(0).getCustomerCount());
        Assert.assertEquals(Long.valueOf(2L), result.get(0).getArticleCount());
        Assert.assertEquals(Long.valueOf(3L), result.get(0).getOperationCount());
    }
}
