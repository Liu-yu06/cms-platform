package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 操作日志业务类型枚举，归类用户的操作行为。
 *
 * @author cms-team
 */
public enum LogBusinessTypeEnum {

    /** 其它操作 */
    OTHER(0, "其它"),

    /** 新增 */
    INSERT(1, "新增"),

    /** 修改 */
    UPDATE(2, "修改"),

    /** 删除 */
    DELETE(3, "删除"),

    /** 查询 */
    SELECT(4, "查询"),

    /** 导出 */
    EXPORT(5, "导出"),

    /** 审核 */
    AUDIT(6, "审核"),

    /** 登录 */
    LOGIN(7, "登录"),

    /** 退出 */
    LOGOUT(8, "退出"),

    /** 授权分配 */
    GRANT(9, "授权");

    private final int code;
    private final String label;

    private static final Map<Integer, LogBusinessTypeEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (LogBusinessTypeEnum type : values()) {
            CODE_LOOKUP.put(type.code, type);
        }
    }

    LogBusinessTypeEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static LogBusinessTypeEnum fromCode(Integer code) {
        return code == null ? null : CODE_LOOKUP.get(code);
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }
}
