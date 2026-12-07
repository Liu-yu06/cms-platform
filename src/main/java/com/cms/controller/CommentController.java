package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RepeatSubmit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.CommentAuditDTO;
import com.cms.dto.CommentCreateDTO;
import com.cms.dto.CommentQueryDTO;
import com.cms.service.CommentService;
import com.cms.vo.CommentTreeVO;
import com.cms.vo.CommentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

/**
 * 评论管理控制器。
 * <p>
 * 严格按契约 8.9 提供评论查询、发表、审核与删除接口；
 * 前台发表评论仅需登录，不挂细粒度权限。
 *
 * @author cms-content
 */
@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 后台分页查询评论。
     */
    @GetMapping
    @RequiresPermission("content:comment:list")
    public Result<PageResult<CommentVO>> page(CommentQueryDTO query) {
        return Result.success(commentService.pageComments(query));
    }

    /**
     * 查询某篇文章的楼中楼评论树。
     */
    @GetMapping("/{id}")
    @RequiresPermission("content:comment:list")
    public Result<List<CommentTreeVO>> tree(@PathVariable("id") Long id) {
        return Result.success(commentService.commentTree(id));
    }

    /**
     * 前台发表评论（登录即可）。
     */
    @PostMapping
    @Log(title = "评论发表", businessType = LogBusinessTypeEnum.INSERT)
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody CommentCreateDTO dto) {
        return Result.success("评论发表成功，等待审核", commentService.createComment(dto));
    }

    /**
     * 审核评论。
     */
    @PostMapping("/{id}/audit")
    @Log(title = "评论审核", businessType = LogBusinessTypeEnum.AUDIT)
    @RequiresPermission("content:comment:audit")
    public Result<Void> audit(@PathVariable("id") Long id,
                              @Valid @RequestBody CommentAuditDTO dto) {
        commentService.auditComment(id, dto);
        return Result.success();
    }

    /**
     * 删除单条评论。
     */
    @DeleteMapping("/{id}")
    @Log(title = "评论管理", businessType = LogBusinessTypeEnum.DELETE)
    @RequiresPermission("content:comment:delete")
    public Result<Void> delete(@PathVariable("id") Long id) {
        commentService.deleteComment(id);
        return Result.success();
    }

    /**
     * 批量删除评论。
     */
    @DeleteMapping("/batch")
    @Log(title = "评论管理", businessType = LogBusinessTypeEnum.DELETE)
    @RequiresPermission("content:comment:delete")
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        commentService.deleteComments(ids);
        return Result.success();
    }
}
