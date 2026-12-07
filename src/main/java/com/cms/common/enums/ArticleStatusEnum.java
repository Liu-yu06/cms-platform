package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 文章状态枚举。
 * <p>
 * 覆盖文章从草稿到下架的完整生命周期，与审核流程联动。
 *
 * @author cms-team
 */
public enum ArticleStatusEnum {

    /** 草稿：新建后未提交审核 */
    DRAFT(0, "草稿"),

    /** 待审核：已提交，等待审核人处理 */
    PENDING_AUDIT(1, "待审核"),

    /** 已发布：审核通过，前台可见 */
    PUBLISHED(2, "已发布"),

    /** 审核驳回：审核未通过，退回作者修改 */
    AUDIT_REJECTED(3, "审核驳回"),

    /** 已下架：发布后被手动或定时下架 */
    OFFLINE(4, "已下架");

    private final int code;
    private final String label;

    /** 索引缓存，避免每次遍历 */
    private static final Map<Integer, ArticleStatusEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (ArticleStatusEnum status : values()) {
            CODE_LOOKUP.put(status.code, status);
        }
    }

    ArticleStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    /**
     * 根据编码获取枚举，未匹配返回 null。
     */
    public static ArticleStatusEnum fromCode(Integer code) {
        return code == null ? null : CODE_LOOKUP.get(code);
    }

    /**
     * 判断编码是否为合法文章状态。
     */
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
