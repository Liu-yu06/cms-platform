package com.cms.common;

/**
 * 数据范围上下文持有器。
 * <p>
 * 基于 ThreadLocal 在同一请求线程内传递 {@link DataScopeParam}，
 * Mapper 动态 SQL 可通过本类读取当前数据范围片段并拼接；
 * 请求结束时必须清理，避免线程池复用造成范围串用。
 *
 * @author cms-team
 */
public final class DataScopeHolder {

    private static final ThreadLocal<DataScopeParam> HOLDER = new ThreadLocal<>();

    private DataScopeHolder() {
    }

    /**
     * 设置当前线程的数据范围参数。
     */
    public static void set(DataScopeParam param) {
        HOLDER.set(param);
    }

    /**
     * 获取当前线程的数据范围参数，未设置返回 null。
     */
    public static DataScopeParam get() {
        return HOLDER.get();
    }

    /**
     * 直接获取当前数据范围的 SQL 片段，未设置时返回空串。
     */
    public static String sqlFragment() {
        DataScopeParam param = HOLDER.get();
        return param == null ? "" : param.buildSqlFragment();
    }

    /**
     * 判断当前是否存在数据范围限制。
     */
    public static boolean hasScope() {
        DataScopeParam param = HOLDER.get();
        return param != null && param.getScopeType() != DataScopeParam.ScopeType.ALL;
    }

    /**
     * 清理线程本地变量。
     */
    public static void clear() {
        HOLDER.remove();
    }
}
