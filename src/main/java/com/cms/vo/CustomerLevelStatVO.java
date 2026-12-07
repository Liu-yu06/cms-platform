package com.cms.vo;

import java.io.Serializable;

/**
 * 客户等级分布统计视图对象。
 * <p>
 * 结构为「编码 + 中文名 + 数量」，来源分布与状态分布复用该结构。
 *
 * @author cms-customer-domain
 */
public class CustomerLevelStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分组编码（等级 / 来源 / 状态） */
    private Integer code;

    /** 分组中文名 */
    private String name;

    /** 该分组下客户数量 */
    private Long count;

    public CustomerLevelStatVO() {
    }

    public CustomerLevelStatVO(Integer code, String name, Long count) {
        this.code = code;
        this.name = name;
        this.count = count;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
