package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RequiresPermission;
import com.cms.annotation.RepeatSubmit;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.ArticleAuditDTO;
import com.cms.dto.ArticleBatchDTO;
import com.cms.dto.ArticleCreateDTO;
import com.cms.dto.ArticleQueryDTO;
import com.cms.dto.ArticleUpdateDTO;
import com.cms.service.ArticleService;
import com.cms.vo.ArticleDetailVO;
import com.cms.vo.ArticleListVO;
import com.cms.vo.ArticleOptionVO;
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
 * 文章管理控制器。
 * <p>
 * 严格按契约 8.6 提供 REST 接口与权限标识，写操作记录操作日志。
 *
 * @author cms-content
 */
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    /**
     * 文章下拉选项。
     */
    @GetMapping("/options")
    @RequiresPermission("content:article:list")
    public Result<List<ArticleOptionVO>> options() {
        return Result.success(articleService.listOptions());
    }

    /**
     * 分页查询文章列表。
     */
    @GetMapping
    @RequiresPermission("content:article:list")
    public Result<PageResult<ArticleListVO>> page(@Valid ArticleQueryDTO query) {
        return Result.success(articleService.pageArticles(query));
    }

    /**
     * 查询文章详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("content:article:list")
    public Result<ArticleDetailVO> detail(@PathVariable("id") Long id) {
        return Result.success(articleService.viewArticle(id));
    }

    /**
     * 新增文章。
     */
    @PostMapping
    @Log(title = "文章管理", businessType = LogBusinessTypeEnum.INSERT)
    @RequiresPermission("content:article:add")
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody ArticleCreateDTO dto) {
        return Result.success("文章创建成功", articleService.createArticle(dto));
    }

    /**
     * 修改文章。
     */
    @PutMapping
    @Log(title = "文章管理", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission("content:article:edit")
    public Result<Void> update(@Valid @RequestBody ArticleUpdateDTO dto) {
        articleService.updateArticle(dto);
        return Result.success();
    }

    /**
     * 删除单篇文章。
     */
    @DeleteMapping("/{id}")
    @Log(title = "文章管理", businessType = LogBusinessTypeEnum.DELETE)
    @RequiresPermission("content:article:delete")
    public Result<Void> delete(@PathVariable("id") Long id) {
        articleService.deleteArticle(id);
        return Result.success();
    }

    /**
     * 批量删除文章。
     */
    @DeleteMapping("/batch")
    @Log(title = "文章管理", businessType = LogBusinessTypeEnum.DELETE)
    @RequiresPermission("content:article:delete")
    public Result<Void> deleteBatch(@RequestBody ArticleBatchDTO dto) {
        articleService.deleteArticles(dto.getIds());
        return Result.success();
    }

    /**
     * 批量发布文章。
     */
    @PostMapping("/batch-publish")
    @Log(title = "文章发布", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission("content:article:publish")
    public Result<Void> batchPublish(@RequestBody ArticleBatchDTO dto) {
        articleService.batchPublish(dto.getIds());
        return Result.success();
    }

    /**
     * 批量下架文章。
     */
    @PostMapping("/batch-offline")
    @Log(title = "文章下架", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission("content:article:offline")
    public Result<Void> batchOffline(@RequestBody ArticleBatchDTO dto) {
        articleService.batchOffline(dto.getIds());
        return Result.success();
    }

    /**
     * 提交审核。
     */
    @PostMapping("/{id}/submit")
    @Log(title = "文章提交审核", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission("content:article:edit")
    public Result<Void> submit(@PathVariable("id") Long id) {
        articleService.submitArticle(id);
        return Result.success();
    }

    /**
     * 审核文章（通过/驳回）。
     */
    @PostMapping("/{id}/audit")
    @Log(title = "文章审核", businessType = LogBusinessTypeEnum.AUDIT)
    @RequiresPermission("content:article:audit")
    public Result<Void> audit(@PathVariable("id") Long id,
                              @Valid @RequestBody ArticleAuditDTO dto) {
        articleService.auditArticle(id, dto);
        return Result.success();
    }

    /**
     * 切换置顶。
     */
    @PutMapping("/{id}/top")
    @Log(title = "文章置顶", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission("content:article:edit")
    public Result<Void> toggleTop(@PathVariable("id") Long id,
                                 @RequestParam("isTop") Integer isTop) {
        articleService.toggleTop(id, isTop);
        return Result.success();
    }
}
