package com.cms.common.enums;

import java.util.HashMap;
import java.util.Map;

/**
 * 角色数据范围枚举，对应 sys_role.data_scope 字段。
 * <p>
 * 描述角色可见数据的范围，配合数据范围切面与动态 SQL 实现行级权限，
 * 引入部门表后可在本枚举基础上扩展本部门及以下、自定义等范围。
 *
 * @author cms-team
 */
public enum DataScopeEnum {

    /** 全部数据，不做行级过滤 */
    ALL(1, "全部数据"),

    /** 本部门数据 */
    DEPT(2, "本部门数据"),

    /** 仅本人数据 */
    SELF(3, "仅本人数据");

    private final int code;

    private final String label;

    private static final Map<Integer, DataScopeEnum> CODE_LOOKUP = new HashMap<>();

    static {
        for (DataScopeEnum scope : values()) {
            CODE_LOOKUP.put(scope.code, scope);
        }
    }

    DataScopeEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    /**
     * 按编码解析枚举。
     */
    public static DataScopeEnum fromCode(Integer code) {
        return code == null ? null : CODE_LOOKUP.get(code);
    }

    /**
     * 判断编码是否合法。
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
