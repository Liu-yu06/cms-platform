package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.SysPermission;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统权限 Mapper。
 *
 * @author cms-auth
 */
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    /**
     * 查询全部未删除的启用权限节点（用于构建权限管理树）。
     *
     * @return 扁平权限列表
     */
    List<SysPermission> selectAllMenuList();

    /**
     * 按用户 ID 经 用户→角色→权限 关联查询其可见的菜单与权限节点。
     * <p>
     * 超级管理员由服务层兜底返回全部，这里只做普通用户的关联过滤。
     *
     * @param userId 用户 ID
     * @return 去重后的权限节点列表
     */
    List<SysPermission> selectMenuListByUserId(@Param("userId") Long userId);

    /**
     * 按角色 ID 集合查询这些角色共同拥有的权限 ID 集合。
     *
     * @param roleIds 角色 ID 集合
     * @return 权限 ID 集合
     */
    List<Long> selectPermissionIdsByRoleIds(@Param("roleIds") List<Long> roleIds);
}
