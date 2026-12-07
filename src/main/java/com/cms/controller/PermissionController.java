package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RepeatSubmit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.PermissionCreateDTO;
import com.cms.dto.PermissionUpdateDTO;
import com.cms.service.SysPermissionService;
import com.cms.vo.PermissionTreeVO;
import com.cms.vo.PermissionVO;
import com.cms.vo.RouterVO;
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
 * 系统权限控制器。
 * <p>
 * 权限标识前缀 system:permission，覆盖权限树、扁平列表、节点增删改，
 * 以及登录后动态路由生成。
 *
 * @author cms-auth
 */
@RestController
@RequestMapping("/api/permissions")
public class PermissionController {

    private final SysPermissionService sysPermissionService;

    public PermissionController(SysPermissionService sysPermissionService) {
        this.sysPermissionService = sysPermissionService;
    }

    /**
     * 权限管理树。
     */
    @GetMapping("/tree")
    @RequiresPermission("system:permission:list")
    public Result<List<PermissionTreeVO>> tree() {
        return Result.success(sysPermissionService.permissionTree());
    }

    /**
     * 当前登录用户动态路由。
     */
    @GetMapping("/routers")
    public Result<List<RouterVO>> routers() {
        return Result.success(sysPermissionService.currentRouters());
    }

    /**
     * 全部权限扁平列表。
     */
    @GetMapping
    @RequiresPermission("system:permission:list")
    public Result<List<PermissionVO>> list() {
        return Result.success(sysPermissionService.listAll());
    }

    /**
     * 权限节点详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:permission:list")
    public Result<PermissionVO> detail(@PathVariable("id") Long id) {
        return Result.success(sysPermissionService.getPermission(id));
    }

    /**
     * 新增权限节点。
     */
    @PostMapping
    @RequiresPermission("system:permission:add")
    @Log(title = "权限管理", businessType = LogBusinessTypeEnum.INSERT)
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody PermissionCreateDTO dto) {
        return Result.success(sysPermissionService.createPermission(dto));
    }

    /**
     * 修改权限节点。
     */
    @PutMapping
    @RequiresPermission("system:permission:edit")
    @Log(title = "权限管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> update(@Valid @RequestBody PermissionUpdateDTO dto) {
        sysPermissionService.updatePermission(dto);
        return Result.success();
    }

    /**
     * 删除权限节点（含子节点）。
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:permission:delete")
    @Log(title = "权限管理", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> delete(@PathVariable("id") Long id) {
        sysPermissionService.deletePermission(id);
        return Result.success();
    }
}
