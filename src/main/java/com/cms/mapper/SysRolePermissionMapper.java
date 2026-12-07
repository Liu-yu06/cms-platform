package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.SysRolePermission;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 角色-权限关联 Mapper。
 *
 * @author cms-auth
 */
public interface SysRolePermissionMapper extends BaseMapper<SysRolePermission> {

    /**
     * 按角色 ID 查询其已关联的权限 ID。
     *
     * @param roleId 角色 ID
     * @return 权限 ID 集合
     */
    List<Long> selectPermissionIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 按角色 ID 物理删除其全部权限关联（重新授权前调用）。
     *
     * @param roleId 角色 ID
     * @return 受影响行数
     */
    int deleteByRoleId(@Param("roleId") Long roleId);
}
