package com.cms.common.utils;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cms.common.Constants;

/**
 * 分页参数处理工具，负责页码与页长的归一化与上限保护。
 *
 * @author cms-team
 */
public final class PageUtils {

    private PageUtils() {
    }

    /**
     * 归一化页码：空值或非正数回到默认第一页。
     */
    public static long normalizePageNum(Long pageNum) {
        if (pageNum == null || pageNum <= 0) {
            return Constants.DEFAULT_PAGE_NUM;
        }
        return pageNum;
    }

    /**
     * 归一化每页条数：空值走默认值，超过上限强制截断。
     */
    public static long normalizePageSize(Long pageSize) {
        if (pageSize == null || pageSize <= 0) {
            return Constants.DEFAULT_PAGE_SIZE;
        }
        if (pageSize > Constants.MAX_PAGE_SIZE) {
            return Constants.MAX_PAGE_SIZE;
        }
        return pageSize;
    }

    /**
     * 构建 MP 分页对象。
     *
     * @param pageNum  原始页码
     * @param pageSize 原始页长
     * @param <T>      实体类型
     * @return MP Page
     */
    public static <T> Page<T> buildPage(Long pageNum, Long pageSize) {
        return new Page<>(normalizePageNum(pageNum), normalizePageSize(pageSize));
    }
}
