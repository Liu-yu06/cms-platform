package com.cms.common;

import com.cms.common.utils.StringUtils;

import java.io.Serializable;

/**
 * 数据范围参数。
 * <p>
 * 由 {@code DataScopeAspect} 根据当前用户与 {@code @DataScope} 注解组装，
 * 描述当前请求可见数据的范围类型，并负责生成可直接拼接到动态 SQL 的
 * 安全过滤片段。别名与字段名均经过字符校验，防止借数据范围注入 SQL。
 *
 * @author cms-team
 */
public class DataScopeParam implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 数据范围类型 */
    private ScopeType scopeType;

    /** 当前用户部门 ID，当前模型无部门表时为 null */
    private Long deptId;

    /** 当前用户 ID，用于“仅本人”条件 */
    private Long userId;

    /** 部门表别名 */
    private String deptAlias;

    /** 用户表别名 */
    private String userAlias;

    /** 部门字段名 */
    private String deptField;

    /** 用户字段名 */
    private String userField;

    /** 是否启用本人兜底 */
    private boolean enableSelf;

    /**
     * 数据范围类型枚举。
     */
    public enum ScopeType {
        /** 全部数据 */
        ALL,
        /** 本部门数据 */
        DEPT,
        /** 本部门及下级部门 */
        DEPT_AND_CHILD,
        /** 仅本人数据 */
        SELF
    }

    /**
     * 生成数据范围 SQL 片段，全部数据返回空字符串。
     *
     * @return 以 AND 开头的过滤条件，无限制时返回空串
     */
    public String buildSqlFragment() {
        if (scopeType == ScopeType.ALL) {
            return "";
        }
        if (scopeType == ScopeType.SELF) {
            return selfCondition();
        }
        // 部门类范围：有部门 ID 时按部门过滤，否则回退到本人
        if (deptId != null && StringUtils.isNotBlank(deptAlias)) {
            return deptCondition();
        }
        return enableSelf ? selfCondition() : "";
    }

    /**
     * 部门过滤条件。
     */
    private String deptCondition() {
        String alias = safeIdentifier(deptAlias);
        String field = safeIdentifier(deptField);
        return " AND " + alias + "." + field + " = " + deptId;
    }

    /**
     * 本人过滤条件。
     */
    private String selfCondition() {
        if (!enableSelf || userId == null) {
            return "";
        }
        String alias = StringUtils.isBlank(userAlias) ? "" : safeIdentifier(userAlias) + ".";
        return " AND " + alias + safeIdentifier(userField) + " = " + userId;
    }

    /**
     * 校验标识符只含字母、数字、下划线，防止注入。
     */
    private String safeIdentifier(String identifier) {
        if (StringUtils.isBlank(identifier)) {
            return "";
        }
        for (int i = 0; i < identifier.length(); i++) {
            char current = identifier.charAt(i);
            boolean valid = Character.isLetterOrDigit(current) || current == '_';
            if (!valid) {
                throw new BusinessException(ResultCode.ILLEGAL_SORT_FIELD,
                        "数据范围别名或字段含非法字符：" + identifier);
            }
        }
        return identifier;
    }

    public ScopeType getScopeType() {
        return scopeType;
    }

    public void setScopeType(ScopeType scopeType) {
        this.scopeType = scopeType;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getDeptAlias() {
        return deptAlias;
    }

    public void setDeptAlias(String deptAlias) {
        this.deptAlias = deptAlias;
    }

    public String getUserAlias() {
        return userAlias;
    }

    public void setUserAlias(String userAlias) {
        this.userAlias = userAlias;
    }

    public String getDeptField() {
        return deptField;
    }

    public void setDeptField(String deptField) {
        this.deptField = deptField;
    }

    public String getUserField() {
        return userField;
    }

    public void setUserField(String userField) {
        this.userField = userField;
    }

    public boolean isEnableSelf() {
        return enableSelf;
    }

    public void setEnableSelf(boolean enableSelf) {
        this.enableSelf = enableSelf;
    }
}
