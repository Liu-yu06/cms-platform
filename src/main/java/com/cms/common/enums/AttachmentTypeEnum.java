package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 附件资源类型枚举。
 *
 * @author cms-team
 */
public enum AttachmentTypeEnum {

    /** 图片 */
    IMAGE(1, "图片"),

    /** 文档 */
    DOCUMENT(2, "文档"),

    /** 视频 */
    VIDEO(3, "视频"),

    /** 音频 */
    AUDIO(4, "音频"),

    /** 压缩包 */
    ARCHIVE(5, "压缩包"),

    /** 其它 */
    OTHER(6, "其它");

    private final int code;
    private final String label;

    private static final Map<Integer, AttachmentTypeEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (AttachmentTypeEnum type : values()) {
            CODE_LOOKUP.put(type.code, type);
        }
    }

    AttachmentTypeEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public static AttachmentTypeEnum fromCode(Integer code) {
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
