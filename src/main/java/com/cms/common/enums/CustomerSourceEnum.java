package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户来源渠道枚举，用于营销渠道效果分析。
 *
 * @author cms-team
 */
public enum CustomerSourceEnum {

    /** 官网自主注册 */
    WEBSITE(1, "官网注册"),

    /** 付费广告投放 */
    ADVERTISEMENT(2, "广告投放"),

    /** 电话呼入咨询 */
    PHONE(3, "电话咨询"),

    /** 线下市场活动 */
    OFFLINE_ACTIVITY(4, "线下活动"),

    /** 老客户转介绍 */
    REFERRAL(5, "客户转介绍"),

    /** 行业展会获取 */
    EXHIBITION(6, "展会渠道"),

    /** 其他来源 */
    OTHER(7, "其他渠道");

    private final int code;
    private final String label;

    private static final Map<Integer, CustomerSourceEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (CustomerSourceEnum source : values()) {
            CODE_LOOKUP.put(source.code, source);
        }
    }

    CustomerSourceEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static CustomerSourceEnum fromCode(Integer code) {
        return code == null ? null : CODE_LOOKUP.get(code);
    }

    public static boolean isValidCode(Integer code) {
        return code != null && CODE_LOOKUP.containsKey(code);
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }
}
