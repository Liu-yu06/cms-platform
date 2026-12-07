package com.cms.dto;

import com.cms.common.PageQuery;

/**
 * 分类条件查询入参，继承分页基类获得页码与页长参数。
 *
 * @author cms-content
 */
public class CategoryQueryDTO extends PageQuery {

    private static final long serialVersionUID = 1L;

    /** 分类名称（模糊匹配） */
    private String categoryName;

    /** 分类编码（精确匹配） */
    private String categoryCode;

    /** 状态：0 停用 1 启用 */
    private Integer status;

    /** 父分类 ID */
    private Long parentId;

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }
}
