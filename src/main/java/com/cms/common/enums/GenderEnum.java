package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 性别枚举。
 *
 * @author cms-team
 */
public enum GenderEnum {

    /** 未知 / 未填写 */
    UNKNOWN(0, "未知"),

    /** 男 */
    MALE(1, "男"),

    /** 女 */
    FEMALE(2, "女");

    private final int code;
    private final String label;

    private static final Map<Integer, GenderEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (GenderEnum gender : values()) {
            CODE_LOOKUP.put(gender.code, gender);
        }
    }

    GenderEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static GenderEnum fromCode(Integer code) {
        return code == null ? null : CODE_LOOKUP.get(code);
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }
}
