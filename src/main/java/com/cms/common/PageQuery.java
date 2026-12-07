package com.cms.common;

import java.io.Serializable;

/**
 * 分页查询通用基类。
 * <p>
 * 承载页码、页长与排序参数，提供参数归一化与 MyBatis-Plus 分页对象构建，
 * 新增查询对象可继承本类复用分页能力；对页长做上限保护，防止一次拉取过多数据。
 *
 * @author cms-team
 */
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页码，默认第一页 */
    private Integer pageNum;

    /** 每页条数，默认 10 条 */
    private Integer pageSize;

    /** 排序字段（须命中具体业务白名单，基类不直接拼接 SQL） */
    private String orderByColumn;

    /** 排序方向：asc 升序 / desc 降序 */
    private String isAsc;

    /**
     * 获取归一化后的页码。
     */
    public long safePageNum() {
        if (pageNum == null || pageNum <= 0) {
            return Constants.DEFAULT_PAGE_NUM;
        }
        return pageNum;
    }

    /**
     * 获取归一化并受上限保护的页长。
     */
    public long safePageSize() {
        if (pageSize == null || pageSize <= 0) {
            return Constants.DEFAULT_PAGE_SIZE;
        }
        if (pageSize > Constants.MAX_PAGE_SIZE) {
            return Constants.MAX_PAGE_SIZE;
        }
        return pageSize;
    }

    /**
     * 构建 MyBatis-Plus 分页对象。
     *
     * @param <T> 实体类型
     * @return MP 分页对象
     */
    public <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> toPage() {
        return new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                safePageNum(), safePageSize());
    }

    /**
     * 判断是否请求升序。
     */
    public boolean isAscending() {
        return !"desc".equalsIgnoreCase(isAsc);
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public String getOrderByColumn() {
        return orderByColumn;
    }

    public void setOrderByColumn(String orderByColumn) {
        this.orderByColumn = orderByColumn;
    }

    public String getIsAsc() {
        return isAsc;
    }

    public void setIsAsc(String isAsc) {
        this.isAsc = isAsc;
    }
}
