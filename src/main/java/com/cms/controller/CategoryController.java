package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RepeatSubmit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.CategoryCreateDTO;
import com.cms.dto.CategoryQueryDTO;
import com.cms.dto.CategoryUpdateDTO;
import com.cms.entity.Category;
import com.cms.service.CategoryService;
import com.cms.vo.CategoryTreeVO;
import com.cms.vo.CategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 文章分类控制器。
 * <p>
 * 严格按契约 8.7 提供分类树、分页查询与增改删启停接口。
 *
 * @author cms-content
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 查询分类树。
     */
    @GetMapping("/tree")
    @RequiresPermission("content:category:list")
    public Result<List<CategoryTreeVO>> tree() {
        return Result.success(categoryService.treeCategories());
    }

    /**
     * 分页查询扁平分类列表。
     */
    @GetMapping
    @RequiresPermission("content:category:list")
    public Result<PageResult<CategoryVO>> page(CategoryQueryDTO query) {
        return Result.success(categoryService.pageCategories(query));
    }

    /**
     * 查询分类详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("content:category:list")
    public Result<Category> detail(@PathVariable("id") Long id) {
        return Result.success(categoryService.getById(id));
    }

    /**
     * 新增分类。
     */
    @PostMapping
    @Log(title = "分类管理", businessType = LogBusinessTypeEnum.INSERT)
    @RequiresPermission("content:category:add")
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody CategoryCreateDTO dto) {
        return Result.success("分类创建成功", categoryService.createCategory(dto));
    }

    /**
     * 修改分类。
     */
    @PutMapping
    @Log(title = "分类管理", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission("content:category:edit")
    public Result<Void> update(@Valid @RequestBody CategoryUpdateDTO dto) {
        categoryService.updateCategory(dto);
        return Result.success();
    }

    /**
     * 删除分类。
     */
    @DeleteMapping("/{id}")
    @Log(title = "分类管理", businessType = LogBusinessTypeEnum.DELETE)
    @RequiresPermission("content:category:delete")
    public Result<Void> delete(@PathVariable("id") Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }

    /**
     * 启用/停用分类。
     */
    @PutMapping("/{id}/status")
    @Log(title = "分类状态变更", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission("content:category:edit")
    public Result<Void> updateStatus(@PathVariable("id") Long id,
                                    @RequestParam("status") Integer status) {
        categoryService.updateStatus(id, status);
        return Result.success();
    }
}
