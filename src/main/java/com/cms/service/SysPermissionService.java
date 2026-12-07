package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.dto.PermissionCreateDTO;
import com.cms.dto.PermissionUpdateDTO;
import com.cms.entity.SysPermission;
import com.cms.vo.PermissionTreeVO;
import com.cms.vo.PermissionVO;
import com.cms.vo.RouterVO;

import java.util.List;

/**
 * 系统权限服务接口。
 *
 * @author cms-auth
 */
public interface SysPermissionService extends IService<SysPermission> {

    /**
     * 获取权限管理树（目录/菜单/按钮三级）。
     *
     * @return 权限树
     */
    List<PermissionTreeVO> permissionTree();

    /**
     * 查询全部权限节点（扁平列表）。
     *
     * @return 权限扁平列表
     */
    List<PermissionVO> listAll();

    /**
     * 查询单个权限节点。
     *
     * @param id 权限 ID
     * @return 权限视图
     */
    PermissionVO getPermission(Long id);

    /**
     * 新增权限节点。
     *
     * @param dto 新增入参
     * @return 新权限 ID
     */
    Long createPermission(PermissionCreateDTO dto);

    /**
     * 修改权限节点。
     *
     * @param dto 修改入参
     */
    void updatePermission(PermissionUpdateDTO dto);

    /**
     * 删除权限节点（含其子节点）。
     *
     * @param id 权限 ID
     */
    void deletePermission(Long id);

    /**
     * 构建当前登录用户的动态路由。
     *
     * @return 路由树
     */
    List<RouterVO> currentRouters();
}
