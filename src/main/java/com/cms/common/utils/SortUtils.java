package com.cms.common.utils;

import com.cms.common.BusinessException;
import com.cms.common.ResultCode;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 排序字段安全工具。
 * <p>
 * 前端传入的排序字段必须命中服务端白名单，且只允许字母、数字、下划线，
 * 杜绝通过 ORDER BY 注入恶意 SQL；同时统一升降序方向。
 *
 * @author cms-team
 */
public final class SortUtils {

    /** 升序关键字 */
    public static final String ASC = "asc";

    /** 降序关键字 */
    public static final String DESC = "desc";

    private SortUtils() {
    }

    /**
     * 单个排序项描述。
     */
    public static class OrderItem {

        /** 实体字段名（白名单内） */
        private final String field;

        /** 是否升序 */
        private final boolean asc;

        public OrderItem(String field, boolean asc) {
            this.field = field;
            this.asc = asc;
        }

        public String getField() {
            return field;
        }

        public boolean isAsc() {
            return asc;
        }
    }

    /**
     * 解析并校验排序参数。
     *
     * @param sortFields 前端排序字段，多个以逗号分隔
     * @param sortOrder  排序方向，多个以逗号分隔
     * @param whitelist  允许排序的字段白名单
     * @return 安全排序项列表
     */
    public static List<OrderItem> resolve(String sortFields, String sortOrder, Set<String> whitelist) {
        List<OrderItem> result = new ArrayList<>();
        if (StringUtils.isBlank(sortFields)) {
            return result;
        }
        List<String> fields = StringUtils.split(sortFields, ',');
        List<String> orders = StringUtils.isBlank(sortOrder)
                ? new ArrayList<>() : StringUtils.split(sortOrder, ',');

        for (int i = 0; i < fields.size(); i++) {
            String field = fields.get(i).trim();
            validateFieldName(field);
            if (!whitelist.contains(field)) {
                throw new BusinessException(ResultCode.ILLEGAL_SORT_FIELD,
                        "字段[" + field + "]不在允许排序范围内");
            }
            boolean asc = true;
            if (i < orders.size()) {
                String direction = orders.get(i).trim().toLowerCase();
                if (DESC.equals(direction)) {
                    asc = false;
                } else if (!ASC.equals(direction)) {
                    throw new BusinessException(ResultCode.ILLEGAL_SORT_FIELD,
                            "排序方向仅支持 asc 或 desc");
                }
            }
            result.add(new OrderItem(field, asc));
        }
        return result;
    }

    /**
     * 字段名只能包含字母、数字、下划线，且必须以字母开头。
     */
    private static void validateFieldName(String field) {
        if (StringUtils.isBlank(field) || !Character.isLetter(field.charAt(0))) {
            throw new BusinessException(ResultCode.ILLEGAL_SORT_FIELD);
        }
        for (int i = 0; i < field.length(); i++) {
            char current = field.charAt(i);
            boolean valid = Character.isLetterOrDigit(current) || current == '_';
            if (!valid) {
                throw new BusinessException(ResultCode.ILLEGAL_SORT_FIELD,
                        "排序字段含非法字符：" + field);
            }
        }
    }
}
