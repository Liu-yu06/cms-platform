package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 权限节点类型枚举，区分目录、菜单与按钮级权限。
 *
 * @author cms-team
 */
public enum PermissionTypeEnum {

    /** 目录：一级分组容器 */
    DIRECTORY(1, "目录"),

    /** 菜单：左侧导航可点击项 */
    MENU(2, "菜单"),

    /** 按钮：页面内操作权限点 */
    BUTTON(3, "按钮");

    private final int code;
    private final String label;

    private static final Map<Integer, PermissionTypeEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (PermissionTypeEnum type : values()) {
            CODE_LOOKUP.put(type.code, type);
        }
    }

    PermissionTypeEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static PermissionTypeEnum fromCode(Integer code) {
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
