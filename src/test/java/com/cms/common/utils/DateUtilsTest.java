package com.cms.common.utils;

import com.cms.common.SystemException;
import org.junit.Assert;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

/**
 * {@link DateUtils} 日期时间工具单元测试。
 * <p>
 * 覆盖格式化、解析、日期加减、当日起止时间与时间差计算，以及空值和
 * 非法格式等边界输入。
 *
 * @author cms-common
 */
public class DateUtilsTest {

    @Test
    public void testFormatWithPattern() {
        Date date = DateUtils.parseDateTime("2026-11-18 10:20:30");
        Assert.assertEquals("2026-11-18", DateUtils.format(date, DateUtils.DATE_PATTERN));
    }

    @Test
    public void testFormatDate() {
        Date date = DateUtils.parseDateTime("2026-11-18 10:20:30");
        Assert.assertEquals("2026-11-18", DateUtils.formatDate(date));
    }

    @Test
    public void testFormatDateTime() {
        Date date = DateUtils.parseDateTime("2026-11-18 10:20:30");
        Assert.assertEquals("2026-11-18 10:20:30", DateUtils.formatDateTime(date));
    }

    @Test
    public void testFormatNullReturnsNull() {
        Assert.assertNull(DateUtils.format(null, DateUtils.DATE_PATTERN));
    }

    @Test
    public void testParseDateTimeRoundTrip() {
        Date date = DateUtils.parseDateTime("2026-11-18 10:20:30");
        Assert.assertEquals("2026-11-18 10:20:30", DateUtils.formatDateTime(date));
    }

    @Test
    public void testParseBlankReturnsNull() {
        Assert.assertNull(DateUtils.parse("", DateUtils.DATE_PATTERN));
        Assert.assertNull(DateUtils.parse(null, DateUtils.DATE_PATTERN));
    }

    @Test(expected = SystemException.class)
    public void testParseInvalidThrowsSystemException() {
        DateUtils.parse("2026/11/18", DateUtils.DATE_PATTERN);
    }

    @Test
    public void testAddDaysPositive() {
        Date start = DateUtils.parseDateTime("2026-11-18 00:00:00");
        Date later = DateUtils.addDays(start, 5);
        Assert.assertEquals("2026-11-23 00:00:00", DateUtils.formatDateTime(later));
    }

    @Test
    public void testAddDaysNegative() {
        Date start = DateUtils.parseDateTime("2026-11-18 00:00:00");
        Date earlier = DateUtils.addDays(start, -3);
        Assert.assertEquals("2026-11-15 00:00:00", DateUtils.formatDateTime(earlier));
    }

    @Test
    public void testAddMinutes() {
        Date start = DateUtils.parseDateTime("2026-11-18 10:00:00");
        Date later = DateUtils.addMinutes(start, 90);
        Assert.assertEquals("2026-11-18 11:30:00", DateUtils.formatDateTime(later));
    }

    @Test
    public void testStartOfDay() {
        Date date = DateUtils.parseDateTime("2026-11-18 15:42:18");
        Date start = DateUtils.startOfDay(date);
        Assert.assertEquals("2026-11-18 00:00:00", DateUtils.formatDateTime(start));
    }

    @Test
    public void testEndOfDay() {
        Date date = DateUtils.parseDateTime("2026-11-18 08:00:00");
        Date end = DateUtils.endOfDay(date);
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(end);
        Assert.assertEquals(23, calendar.get(Calendar.HOUR_OF_DAY));
        Assert.assertEquals(59, calendar.get(Calendar.MINUTE));
        Assert.assertEquals(59, calendar.get(Calendar.SECOND));
        Assert.assertEquals(999, calendar.get(Calendar.MILLISECOND));
    }

    @Test
    public void testDiffMillis() {
        Date start = DateUtils.parseDateTime("2026-11-18 10:00:00");
        Date end = DateUtils.parseDateTime("2026-11-18 10:00:10");
        Assert.assertEquals(10000L, DateUtils.diffMillis(start, end));
    }

    @Test
    public void testNowReturnsNonNull() {
        Assert.assertNotNull(DateUtils.now());
    }
}
