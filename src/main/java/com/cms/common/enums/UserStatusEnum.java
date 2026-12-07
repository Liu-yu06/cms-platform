package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户账号状态枚举。
 *
 * @author cms-team
 */
public enum UserStatusEnum {

    /** 停用：禁止登录 */
    DISABLED(0, "停用"),

    /** 正常：允许登录 */
    NORMAL(1, "正常"),

    /** 锁定：连续失败等原因临时锁定 */
    LOCKED(2, "锁定");

    private final int code;
    private final String label;

    private static final Map<Integer, UserStatusEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (UserStatusEnum status : values()) {
            CODE_LOOKUP.put(status.code, status);
        }
    }

    UserStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static UserStatusEnum fromCode(Integer code) {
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
