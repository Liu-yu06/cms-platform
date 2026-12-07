package com.cms.common.utils;

/**
 * 数字工具类，提供安全的数值转换与范围判断，避免解析异常与空指针。
 *
 * @author cms-team
 */
public final class NumberUtils {

    private NumberUtils() {
    }

    /**
     * 安全转为 int，空值或非法值返回 0。
     */
    public static int toInt(Object value) {
        return toInt(value, 0);
    }

    /**
     * 安全转为 int，失败返回默认值。
     */
    public static int toInt(Object value, int defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 安全转为 long。
     */
    public static long toLong(Object value) {
        return toLong(value, 0L);
    }

    /**
     * 安全转为 long，失败返回默认值。
     */
    public static long toLong(Object value, long defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Long.parseLong(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 安全转为 double。
     */
    public static double toDouble(Object value, double defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 判断字符串是否为合法数字。
     */
    public static boolean isNumber(String text) {
        if (StringUtils.isBlank(text)) {
            return false;
        }
        try {
            Double.parseDouble(text.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * 判断数值是否落在闭区间内。
     */
    public static boolean between(long value, long min, long max) {
        return value >= min && value <= max;
    }

    /**
     * 空值返回默认值。
     */
    public static long defaultIfNull(Long value, long defaultValue) {
        return value == null ? defaultValue : value;
    }

    /**
     * 安全转为 float。
     */
    public static float toFloat(Object value, float defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        try {
            return Float.parseFloat(String.valueOf(value).trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * 返回两个 long 中的较大值。
     */
    public static long max(long a, long b) {
        return a >= b ? a : b;
    }

    /**
     * 返回两个 long 中的较小值。
     */
    public static long min(long a, long b) {
        return a <= b ? a : b;
    }

    /**
     * 取绝对值。
     */
    public static long abs(long value) {
        return value < 0 ? -value : value;
    }
}
