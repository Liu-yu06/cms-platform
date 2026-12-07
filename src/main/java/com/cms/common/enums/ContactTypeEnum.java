package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户跟进方式枚举。
 *
 * @author cms-team
 */
public enum ContactTypeEnum {

    /** 电话沟通 */
    PHONE(1, "电话沟通"),

    /** 邮件往来 */
    EMAIL(2, "邮件往来"),

    /** 上门拜访 */
    VISIT(3, "上门拜访"),

    /** 线上会议 */
    ONLINE_MEETING(4, "线上会议"),

    /** 即时通讯（微信等） */
    INSTANT_MESSAGE(5, "即时通讯"),

    /** 其它方式 */
    OTHER(6, "其它方式");

    private final int code;
    private final String label;

    private static final Map<Integer, ContactTypeEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (ContactTypeEnum type : values()) {
            CODE_LOOKUP.put(type.code, type);
        }
    }

    ContactTypeEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static ContactTypeEnum fromCode(Integer code) {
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
