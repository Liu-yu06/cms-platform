package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RepeatSubmit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.TagCreateDTO;
import com.cms.dto.TagQueryDTO;
import com.cms.dto.TagUpdateDTO;
import com.cms.service.TagService;
import com.cms.vo.TagVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 标签管理控制器。
 * <p>
 * 严格按契约 8.8 提供标签增删改查接口。
 *
 * @author cms-content
 */
@RestController
@RequestMapping("/api/tags")
public class TagController {

    @Autowired
    private TagService tagService;

    /**
     * 分页查询标签。
     */
    @GetMapping
    @RequiresPermission("content:tag:list")
    public Result<PageResult<TagVO>> page(TagQueryDTO query) {
        return Result.success(tagService.pageTags(query));
    }

    /**
     * 查询标签详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("content:tag:list")
    public Result<TagVO> detail(@PathVariable("id") Long id) {
        com.cms.entity.Tag tag = tagService.getById(id);
        TagVO vo = new TagVO();
        if (tag != null) {
            vo.setId(tag.getId());
            vo.setTagName(tag.getTagName());
            vo.setTagColor(tag.getTagColor());
            vo.setArticleCount(tag.getArticleCount());
            vo.setRemark(tag.getRemark());
        }
        return Result.success(vo);
    }

    /**
     * 新增标签。
     */
    @PostMapping
    @Log(title = "标签管理", businessType = LogBusinessTypeEnum.INSERT)
    @RequiresPermission("content:tag:add")
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody TagCreateDTO dto) {
        return Result.success("标签创建成功", tagService.createTag(dto));
    }

    /**
     * 修改标签。
     */
    @PutMapping
    @Log(title = "标签管理", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission("content:tag:edit")
    public Result<Void> update(@Valid @RequestBody TagUpdateDTO dto) {
        tagService.updateTag(dto);
        return Result.success();
    }

    /**
     * 删除单条标签。
     */
    @DeleteMapping("/{id}")
    @Log(title = "标签管理", businessType = LogBusinessTypeEnum.DELETE)
    @RequiresPermission("content:tag:delete")
    public Result<Void> delete(@PathVariable("id") Long id) {
        tagService.deleteTag(id);
        return Result.success();
    }

    /**
     * 批量删除标签。
     */
    @DeleteMapping("/batch")
    @Log(title = "标签管理", businessType = LogBusinessTypeEnum.DELETE)
    @RequiresPermission("content:tag:delete")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        tagService.deleteTags(ids);
        return Result.success();
    }
}
