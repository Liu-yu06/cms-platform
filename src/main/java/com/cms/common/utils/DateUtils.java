package com.cms.common.utils;

import com.cms.common.SystemException;
import com.cms.common.ResultCode;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * 日期时间工具类，集中管理常用格式与运算。
 *
 * @author cms-team
 */
public final class DateUtils {

    /** 日期格式 */
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    /** 日期时间格式 */
    public static final String DATETIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /** 紧凑时间格式 */
    public static final String COMPACT_PATTERN = "yyyyMMddHHmmss";

    private DateUtils() {
    }

    /**
     * 按指定格式格式化日期。
     */
    public static String format(Date date, String pattern) {
        if (date == null) {
            return null;
        }
        return new SimpleDateFormat(pattern).format(date);
    }

    /**
     * 格式化为 yyyy-MM-dd。
     */
    public static String formatDate(Date date) {
        return format(date, DATE_PATTERN);
    }

    /**
     * 格式化为 yyyy-MM-dd HH:mm:ss。
     */
    public static String formatDateTime(Date date) {
        return format(date, DATETIME_PATTERN);
    }

    /**
     * 按指定格式解析字符串。
     */
    public static Date parse(String text, String pattern) {
        if (StringUtils.isBlank(text)) {
            return null;
        }
        try {
            return new SimpleDateFormat(pattern).parse(text);
        } catch (ParseException e) {
            throw new SystemException(ResultCode.PARAM_ERROR,
                    "日期格式不正确，要求：" + pattern + "，实际：" + text, e);
        }
    }

    /**
     * 解析日期时间字符串。
     */
    public static Date parseDateTime(String text) {
        return parse(text, DATETIME_PATTERN);
    }

    /**
     * 在给定日期上追加天数（负数表示向前）。
     */
    public static Date addDays(Date date, int days) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.DAY_OF_MONTH, days);
        return calendar.getTime();
    }

    /**
     * 在给定日期上追加分钟数。
     */
    public static Date addMinutes(Date date, int minutes) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.add(Calendar.MINUTE, minutes);
        return calendar.getTime();
    }

    /**
     * 获取当天起始时间（00:00:00）。
     */
    public static Date startOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /**
     * 获取当天结束时间（23:59:59.999）。
     */
    public static Date endOfDay(Date date) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(date);
        calendar.set(Calendar.HOUR_OF_DAY, 23);
        calendar.set(Calendar.MINUTE, 59);
        calendar.set(Calendar.SECOND, 59);
        calendar.set(Calendar.MILLISECOND, 999);
        return calendar.getTime();
    }

    /**
     * 计算两个日期相差的毫秒数。
     */
    public static long diffMillis(Date start, Date end) {
        return end.getTime() - start.getTime();
    }

    /**
     * 获取当前时间。
     */
    public static Date now() {
        return new Date();
    }
}
