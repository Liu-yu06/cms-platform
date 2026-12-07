package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 通用启停状态枚举，适用于分类、角色等二元状态场景。
 *
 * @author cms-team
 */
public enum CommonStatusEnum {

    /** 停用 / 关闭 */
    DISABLED(0, "停用"),

    /** 启用 / 开启 */
    ENABLED(1, "启用");

    private final int code;
    private final String label;

    private static final Map<Integer, CommonStatusEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (CommonStatusEnum status : values()) {
            CODE_LOOKUP.put(status.code, status);
        }
    }

    CommonStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static CommonStatusEnum fromCode(Integer code) {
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
