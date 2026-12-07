package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.CategoryCreateDTO;
import com.cms.dto.CategoryQueryDTO;
import com.cms.dto.CategoryUpdateDTO;
import com.cms.entity.Category;
import com.cms.vo.CategoryTreeVO;
import com.cms.vo.CategoryVO;

import java.util.List;

/**
 * 文章分类服务接口。
 *
 * @author cms-content
 */
public interface CategoryService extends IService<Category> {

    /**
     * 查询分类树。
     *
     * @return 树形分类列表
     */
    List<CategoryTreeVO> treeCategories();

    /**
     * 分页查询扁平分类列表。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<CategoryVO> pageCategories(CategoryQueryDTO query);

    /**
     * 新增分类。
     *
     * @param dto 新增入参
     * @return 新分类 ID
     */
    Long createCategory(CategoryCreateDTO dto);

    /**
     * 修改分类。
     *
     * @param dto 修改入参
     */
    void updateCategory(CategoryUpdateDTO dto);

    /**
     * 删除分类：存在子分类或关联文章时拒绝。
     *
     * @param id 分类 ID
     */
    void deleteCategory(Long id);

    /**
     * 启用/停用分类。
     *
     * @param id     分类 ID
     * @param status 0 停用 1 启用
     */
    void updateStatus(Long id, Integer status);

    /**
     * 刷新分类文章数冗余统计。
     *
     * @param id 分类 ID
     */
    void refreshArticleCount(Long id);
}
