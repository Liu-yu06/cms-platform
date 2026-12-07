package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.Category;
import org.apache.ibatis.annotations.Param;

/**
 * 文章分类 Mapper。
 *
 * @author cms-content
 */
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 统计某分类直属子分类数量。
     *
     * @param parentId 父分类 ID
     * @return 子分类数量
     */
    int countDirectChildren(@Param("parentId") Long parentId);

    /**
     * 按分类 ID 刷新文章数冗余字段。
     *
     * @param categoryId   分类 ID
     * @param articleCount 文章数量
     * @return 影响行数
     */
    int updateArticleCount(@Param("categoryId") Long categoryId,
                           @Param("articleCount") int articleCount);
}
