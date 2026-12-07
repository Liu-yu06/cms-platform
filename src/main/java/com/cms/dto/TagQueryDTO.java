package com.cms.dto;

import java.io.Serializable;

/**
 * 标签条件查询入参。
 *
 * @author cms-content
 */
public class TagQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页码 */
    private Long pageNum;

    /** 每页条数 */
    private Long pageSize;

    /** 标签名称（模糊匹配） */
    private String tagName;

    /** 排序字段，须命中白名单 */
    private String sortFields;

    /** 排序方向 */
    private String sortOrder;

    public Long getPageNum() {
        return pageNum;
    }

    public void setPageNum(Long pageNum) {
        this.pageNum = pageNum;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public void setPageSize(Long pageSize) {
        this.pageSize = pageSize;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getSortFields() {
        return sortFields;
    }

    public void setSortFields(String sortFields) {
        this.sortFields = sortFields;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }
}
