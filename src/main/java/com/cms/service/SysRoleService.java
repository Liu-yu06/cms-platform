package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.RoleCreateDTO;
import com.cms.dto.RolePermissionAssignDTO;
import com.cms.dto.RoleQueryDTO;
import com.cms.dto.RoleUpdateDTO;
import com.cms.entity.SysRole;
import com.cms.vo.RoleDetailVO;
import com.cms.vo.RoleOptionVO;
import com.cms.vo.RoleVO;

import java.util.List;

/**
 * 系统角色服务接口。
 *
 * @author cms-auth
 */
public interface SysRoleService extends IService<SysRole> {

    /**
     * 分页查询角色。
     *
     * @param query 查询条件
     * @return 分页角色视图
     */
    PageResult<RoleVO> pageRoles(RoleQueryDTO query);

    /**
     * 查询角色详情（含已授权权限 ID）。
     *
     * @param id 角色 ID
     * @return 角色详情
     */
    RoleDetailVO getRoleDetail(Long id);

    /**
     * 新增角色。
     *
     * @param dto 新增入参
     * @return 新角色 ID
     */
    Long createRole(RoleCreateDTO dto);

    /**
     * 修改角色。
     *
     * @param dto 修改入参
     */
    void updateRole(RoleUpdateDTO dto);

    /**
     * 删除单个角色。
     *
     * @param id 角色 ID
     */
    void deleteRole(Long id);

    /**
     * 批量删除角色。
     *
     * @param ids 角色 ID 集合
     */
    void deleteRoles(List<Long> ids);

    /**
     * 启用/停用角色。
     *
     * @param id     角色 ID
     * @param status 目标状态
     */
    void changeStatus(Long id, Integer status);

    /**
     * 为角色分配权限。
     *
     * @param dto 授权入参
     */
    void assignPermissions(RolePermissionAssignDTO dto);

    /**
     * 查询全部启用角色的下拉选项。
     *
     * @return 选项集合
     */
    List<RoleOptionVO> listRoleOptions();
}
