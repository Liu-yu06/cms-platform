package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RequiresPermission;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.entity.ArticleHistory;
import com.cms.service.ArticleHistoryService;
import com.cms.vo.ArticleHistoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 文章历史版本控制器。
 * <p>
 * 提供版本列表、版本预览与回滚三个接口；回滚同时要求版本查看与文章编辑权限。
 * 版本由切面在文章修改后自动生成，无需客户端显式提交。
 *
 * @author cms-content
 */
@RestController
@RequestMapping("/api/articles")
public class ArticleHistoryController {

    @Autowired
    private ArticleHistoryService articleHistoryService;

    /**
     * 查询文章的历史版本列表。
     */
    @GetMapping("/{id}/history")
    @RequiresPermission("content:article:history")
    public Result<List<ArticleHistoryVO>> listHistory(@PathVariable("id") Long id) {
        return Result.success(articleHistoryService.listHistory(id));
    }

    /**
     * 预览某个历史版本的完整内容。
     */
    @GetMapping("/{id}/history/{historyId}")
    @RequiresPermission("content:article:history")
    public Result<ArticleHistory> previewHistory(@PathVariable("id") Long id,
                                                 @PathVariable("historyId") Long historyId) {
        return Result.success(articleHistoryService.getHistory(id, historyId));
    }

    /**
     * 将文章回滚到指定历史版本。
     */
    @PostMapping("/{id}/history/{historyId}/rollback")
    @Log(title = "文章版本回滚", businessType = LogBusinessTypeEnum.UPDATE)
    @RequiresPermission({"content:article:history", "content:article:edit"})
    public Result<Integer> rollback(@PathVariable("id") Long id,
                                    @PathVariable("historyId") Long historyId) {
        return Result.success("回滚成功", articleHistoryService.rollbackArticle(id, historyId));
    }
}
