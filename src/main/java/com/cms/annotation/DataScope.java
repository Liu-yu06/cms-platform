package com.cms.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 数据范围（行级数据权限）注解。
 * <p>
 * 标注在 Service 方法上，由 {@code DataScopeAspect} 解析当前用户的数据权限，
 * 将过滤条件写入 {@code DataScopeHolder}，Mapper 动态 SQL 读取后拼接，
 * 实现“全部数据 / 本部门 / 仅本人”等不同可见范围，超级管理员不做限制。
 *
 * @author cms-team
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface DataScope {

    /**
     * 部门表别名，用于拼接部门过滤条件，为空时不拼接部门条件。
     */
    String deptAlias() default "";

    /**
     * 用户表别名，用于拼接负责人 / 创建人过滤条件。
     */
    String userAlias() default "u";

    /**
     * 部门 ID 字段名（含别名时由调用方保证一致）。
     */
    String deptField() default "dept_id";

    /**
     * 用户 ID 字段名。
     */
    String userField() default "id";

    /**
     * 是否启用“仅本人”兜底条件。
     */
    boolean enableSelf() default true;
}
