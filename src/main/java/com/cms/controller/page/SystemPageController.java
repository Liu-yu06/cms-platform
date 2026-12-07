package com.cms.controller.page;

import com.cms.annotation.RequiresPermission;
import com.cms.dto.RoleQueryDTO;
import com.cms.dto.UserQueryDTO;
import com.cms.service.SysPermissionService;
import com.cms.service.SysRoleService;
import com.cms.service.SysUserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 系统管理模块（用户 / 角色 / 权限）页面控制器。
 * <p>
 * 全部依赖以 final 声明并通过构造器注入，JSP 通过 Model 读取分页与树数据。
 *
 * @author cms-team
 */
@Controller
public class SystemPageController {

    private final SysUserService userService;

    private final SysRoleService roleService;

    private final SysPermissionService permissionService;

    public SystemPageController(SysUserService userService,
                                SysRoleService roleService,
                                SysPermissionService permissionService) {
        this.userService = userService;
        this.roleService = roleService;
        this.permissionService = permissionService;
    }

    /**
     * 用户分页页。
     */
    @RequiresPermission("system:user:list")
    @GetMapping("/system/users")
    public String users(UserQueryDTO query, Model model) {
        model.addAttribute("page", userService.pageUsers(query));
        model.addAttribute("query", query);
        return "system/user";
    }

    /**
     * 角色分页页。
     */
    @RequiresPermission("system:role:list")
    @GetMapping("/system/roles")
    public String roles(RoleQueryDTO query, Model model) {
        model.addAttribute("page", roleService.pageRoles(query));
        model.addAttribute("query", query);
        return "system/role";
    }

    /**
     * 权限三级树页。
     */
    @RequiresPermission("system:permission:list")
    @GetMapping("/system/permissions")
    public String permissions(Model model) {
        model.addAttribute("permissionTree", permissionService.permissionTree());
        return "system/permission";
    }

    /**
     * 新增权限节点表单，可携带父级 ID 与类型。
     */
    @RequiresPermission("system:permission:add")
    @GetMapping("/system/permissions/new")
    public String newPermissionForm() {
        return "system/permission-form";
    }

    /**
     * 编辑权限节点表单，回显节点详情。
     */
    @RequiresPermission("system:permission:edit")
    @GetMapping("/system/permissions/{id}/edit")
    public String editPermissionForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("permissionDetail", permissionService.getPermission(id));
        return "system/permission-form";
    }

    /**
     * 新增用户表单。
     */
    @RequiresPermission("system:user:add")
    @GetMapping("/system/users/new")
    public String newUserForm() {
        return "system/user-form";
    }

    /**
     * 编辑用户表单，回显用户详情。
     */
    @RequiresPermission("system:user:edit")
    @GetMapping("/system/users/{id}/edit")
    public String editUserForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("userDetail", userService.getUserDetailForEdit(id));
        return "system/user-form";
    }

    /**
     * 用户详情页。
     */
    @RequiresPermission("system:user:list")
    @GetMapping("/system/users/{id}/detail")
    public String userDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("userDetail", userService.getUserDetail(id));
        return "system/user-detail";
    }

    /**
     * 新增角色表单。
     */
    @RequiresPermission("system:role:add")
    @GetMapping("/system/roles/new")
    public String newRoleForm() {
        return "system/role-form";
    }

    /**
     * 编辑角色表单。
     */
    @RequiresPermission("system:role:edit")
    @GetMapping("/system/roles/{id}/edit")
    public String editRoleForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("roleDetail", roleService.getRoleDetail(id));
        return "system/role-form";
    }

    /**
     * 角色详情页。
     */
    @RequiresPermission("system:role:list")
    @GetMapping("/system/roles/{id}/detail")
    public String roleDetail(@PathVariable("id") Long id, Model model) {
        model.addAttribute("roleDetail", roleService.getRoleDetail(id));
        return "system/role-detail";
    }
}
