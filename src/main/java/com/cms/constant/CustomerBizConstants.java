package com.cms.constant;

/**
 * 客户运维域业务常量。
 * <p>
 * 集中管理客户编号前缀、状态流转白名单、排序白名单 key、
 * 跟进结果编码等，避免散落在服务实现中的魔法值。
 *
 * @author cms-customer-domain
 */
public final class CustomerBizConstants {

    private CustomerBizConstants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }

    /** 客户编号前缀 */
    public static final String CUSTOMER_CODE_PREFIX = "KH";

    /** 客户编号日期格式：KH + yyyyMMddHHmmss */
    public static final String CUSTOMER_CODE_DATE_PATTERN = "yyyyMMddHHmmss";

    /** 列表场景跟进详情摘要截断长度 */
    public static final int CONTENT_SUMMARY_LENGTH = 60;

    /** 客户下拉选项上限 */
    public static final int OPTION_LIMIT = 500;

    /** 仪表盘最近列表默认条数 */
    public static final int RECENT_DEFAULT_LIMIT = 5;

    /** 仪表盘最近列表上限 */
    public static final int RECENT_MAX_LIMIT = 20;

    /** 趋势天数：7 天 */
    public static final int TREND_DAYS_SHORT = 7;

    /** 趋势天数：30 天 */
    public static final int TREND_DAYS_LONG = 30;

    /** 跟进结果：有效 */
    public static final int RESULT_VALID = 1;

    /** 跟进结果：无效 */
    public static final int RESULT_INVALID = 2;

    /** 跟进结果：待跟进 */
    public static final int RESULT_PENDING = 3;

    /** 操作日志：执行结果正常 */
    public static final int LOG_STATUS_SUCCESS = 0;

    /** 操作日志：执行结果异常 */
    public static final int LOG_STATUS_FAIL = 1;
}
