package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 评论审核状态枚举。
 *
 * @author cms-team
 */
public enum CommentStatusEnum {

    /** 待审核：新发表评论默认状态 */
    PENDING(0, "待审核"),

    /** 已通过：审核通过后前台展示 */
    APPROVED(1, "已通过"),

    /** 已驳回：违规或垃圾评论 */
    REJECTED(2, "已驳回");

    private final int code;
    private final String label;

    private static final Map<Integer, CommentStatusEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (CommentStatusEnum status : values()) {
            CODE_LOOKUP.put(status.code, status);
        }
    }

    CommentStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static CommentStatusEnum fromCode(Integer code) {
        return code == null ? null : CODE_LOOKUP.get(code);
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }
}
