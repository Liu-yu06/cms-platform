package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RepeatSubmit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.RoleCreateDTO;
import com.cms.dto.RolePermissionAssignDTO;
import com.cms.dto.RoleQueryDTO;
import com.cms.dto.RoleUpdateDTO;
import com.cms.service.SysRoleService;
import com.cms.vo.RoleDetailVO;
import com.cms.vo.RoleOptionVO;
import com.cms.vo.RoleVO;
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
import java.util.Map;

/**
 * 系统角色控制器。
 * <p>
 * 权限标识前缀 system:role，覆盖角色分页、详情、增删改、状态与权限分配。
 *
 * @author cms-auth
 */
@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final SysRoleService sysRoleService;

    public RoleController(SysRoleService sysRoleService) {
        this.sysRoleService = sysRoleService;
    }

    /**
     * 分页查询角色。
     */
    @GetMapping
    @RequiresPermission("system:role:list")
    public Result<PageResult<RoleVO>> page(RoleQueryDTO query) {
        return Result.success(sysRoleService.pageRoles(query));
    }

    /**
     * 角色下拉选项。
     */
    @GetMapping("/options")
    @RequiresPermission("system:role:list")
    public Result<List<RoleOptionVO>> options() {
        return Result.success(sysRoleService.listRoleOptions());
    }

    /**
     * 角色详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:role:list")
    public Result<RoleDetailVO> detail(@PathVariable("id") Long id) {
        return Result.success(sysRoleService.getRoleDetail(id));
    }

    /**
     * 新增角色。
     */
    @PostMapping
    @RequiresPermission("system:role:add")
    @Log(title = "角色管理", businessType = LogBusinessTypeEnum.INSERT)
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody RoleCreateDTO dto) {
        return Result.success(sysRoleService.createRole(dto));
    }

    /**
     * 修改角色。
     */
    @PutMapping
    @RequiresPermission("system:role:edit")
    @Log(title = "角色管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> update(@Valid @RequestBody RoleUpdateDTO dto) {
        sysRoleService.updateRole(dto);
        return Result.success();
    }

    /**
     * 批量删除角色。
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:role:delete")
    @Log(title = "角色管理", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        sysRoleService.deleteRoles(ids);
        return Result.success();
    }

    /**
     * 删除单个角色。
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:role:delete")
    @Log(title = "角色管理", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> delete(@PathVariable("id") Long id) {
        sysRoleService.deleteRole(id);
        return Result.success();
    }

    /**
     * 启用/停用角色。
     */
    @PutMapping("/{id}/status")
    @RequiresPermission("system:role:edit")
    @Log(title = "角色管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> changeStatus(@PathVariable("id") Long id,
                                     @RequestBody Map<String, Integer> body) {
        sysRoleService.changeStatus(id, body.get("status"));
        return Result.success();
    }

    /**
     * 为角色分配权限。
     */
    @PutMapping("/{id}/permissions")
    @RequiresPermission("system:role:grant")
    @Log(title = "角色授权", businessType = LogBusinessTypeEnum.GRANT)
    public Result<Void> assignPermissions(@PathVariable("id") Long id,
                                          @Valid @RequestBody RolePermissionAssignDTO dto) {
        dto.setRoleId(id);
        sysRoleService.assignPermissions(dto);
        return Result.success();
    }
}
