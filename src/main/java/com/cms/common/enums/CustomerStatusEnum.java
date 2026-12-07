package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户业务状态枚举，反映客户在销售漏斗中的阶段。
 *
 * @author cms-team
 */
public enum CustomerStatusEnum {

    /** 潜在客户：刚获取线索，尚未深度沟通 */
    POTENTIAL(1, "潜在客户"),

    /** 意向客户：已建立沟通，存在采购意向 */
    INTENTION(2, "意向客户"),

    /** 成交客户：已完成签约转化 */
    DEAL(3, "成交客户"),

    /** 流失客户：长期无跟进或明确放弃 */
    LOST(4, "流失客户");

    private final int code;
    private final String label;

    private static final Map<Integer, CustomerStatusEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (CustomerStatusEnum status : values()) {
            CODE_LOOKUP.put(status.code, status);
        }
    }

    CustomerStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static CustomerStatusEnum fromCode(Integer code) {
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
