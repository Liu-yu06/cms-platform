package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户等级枚举，等级越高服务优先级越高。
 *
 * @author cms-team
 */
public enum CustomerLevelEnum {

    /** 普通客户 */
    NORMAL(1, "普通客户"),

    /** 银卡客户 */
    SILVER(2, "银卡客户"),

    /** 金卡客户 */
    GOLD(3, "金卡客户"),

    /** 铂金客户 */
    PLATINUM(4, "铂金客户"),

    /** 钻石客户 */
    DIAMOND(5, "钻石客户");

    private final int code;
    private final String label;

    private static final Map<Integer, CustomerLevelEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (CustomerLevelEnum level : values()) {
            CODE_LOOKUP.put(level.code, level);
        }
    }

    CustomerLevelEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static CustomerLevelEnum fromCode(Integer code) {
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
