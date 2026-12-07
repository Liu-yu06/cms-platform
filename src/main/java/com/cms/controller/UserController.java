package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RepeatSubmit;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.UserCreateDTO;
import com.cms.dto.UserQueryDTO;
import com.cms.dto.UserResetPasswordDTO;
import com.cms.dto.UserRoleAssignDTO;
import com.cms.dto.UserUpdateDTO;
import com.cms.service.SysUserService;
import com.cms.vo.UserDetailVO;
import com.cms.vo.UserOptionVO;
import com.cms.vo.UserProfileVO;
import com.cms.vo.UserVO;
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
 * 系统用户控制器。
 * <p>
 * 权限标识前缀 system:user，覆盖用户分页、详情、增删改、状态、
 * 重置密码、角色分配、下拉选项与个人中心。
 *
 * @author cms-auth
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final SysUserService sysUserService;

    public UserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    /**
     * 分页查询用户。
     */
    @GetMapping
    @RequiresPermission("system:user:list")
    public Result<PageResult<UserVO>> page(UserQueryDTO query) {
        return Result.success(sysUserService.pageUsers(query));
    }

    /**
     * 用户下拉选项。
     */
    @GetMapping("/options")
    @RequiresPermission("system:user:list")
    public Result<List<UserOptionVO>> options() {
        return Result.success(sysUserService.listUserOptions());
    }

    /**
     * 当前登录人个人资料。
     */
    @GetMapping("/profile")
    public Result<UserProfileVO> profile() {
        return Result.success(sysUserService.getProfile());
    }

    /**
     * 修改当前登录人个人资料。
     */
    @PutMapping("/profile")
    @Log(title = "个人资料", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> updateProfile(@RequestBody UserProfileVO vo) {
        sysUserService.updateProfile(vo);
        return Result.success();
    }

    /**
     * 用户详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("system:user:list")
    public Result<UserDetailVO> detail(@PathVariable("id") Long id) {
        return Result.success(sysUserService.getUserDetail(id));
    }

    /**
     * 新增用户。
     */
    @PostMapping
    @RequiresPermission("system:user:add")
    @Log(title = "用户管理", businessType = LogBusinessTypeEnum.INSERT)
    @RepeatSubmit(interval = 5000L)
    public Result<Long> create(@Valid @RequestBody UserCreateDTO dto) {
        return Result.success(sysUserService.createUser(dto));
    }

    /**
     * 修改用户。
     */
    @PutMapping
    @RequiresPermission("system:user:edit")
    @Log(title = "用户管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> update(@Valid @RequestBody UserUpdateDTO dto) {
        sysUserService.updateUser(dto);
        return Result.success();
    }

    /**
     * 批量删除用户。
     */
    @DeleteMapping("/batch")
    @RequiresPermission("system:user:delete")
    @Log(title = "用户管理", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        sysUserService.deleteUsers(ids);
        return Result.success();
    }

    /**
     * 删除单个用户。
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("system:user:delete")
    @Log(title = "用户管理", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> delete(@PathVariable("id") Long id) {
        sysUserService.deleteUser(id);
        return Result.success();
    }

    /**
     * 启用/停用用户。
     */
    @PutMapping("/{id}/status")
    @RequiresPermission("system:user:edit")
    @Log(title = "用户管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> changeStatus(@PathVariable("id") Long id,
                                     @RequestBody Map<String, Integer> body) {
        sysUserService.changeStatus(id, body.get("status"));
        return Result.success();
    }

    /**
     * 重置用户密码。
     */
    @PostMapping("/{id}/reset-password")
    @RequiresPermission("system:user:reset")
    @Log(title = "用户管理", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> resetPassword(@PathVariable("id") Long id,
                                     @Valid @RequestBody UserResetPasswordDTO dto) {
        dto.setUserId(id);
        sysUserService.resetPassword(dto);
        return Result.success();
    }

    /**
     * 为用户分配角色。
     */
    @PutMapping("/{id}/roles")
    @RequiresPermission("system:user:grant")
    @Log(title = "用户授权", businessType = LogBusinessTypeEnum.GRANT)
    public Result<Void> assignRoles(@PathVariable("id") Long id,
                                    @Valid @RequestBody UserRoleAssignDTO dto) {
        dto.setUserId(id);
        sysUserService.assignRoles(dto);
        return Result.success();
    }
}
