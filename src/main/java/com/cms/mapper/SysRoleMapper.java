package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.SysRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统角色 Mapper。
 *
 * @author cms-auth
 */
public interface SysRoleMapper extends BaseMapper<SysRole> {

    /**
     * 按用户 ID 经用户-角色关联查询其拥有的全部启用角色。
     *
     * @param userId 用户 ID
     * @return 角色集合
     */
    List<SysRole> selectRolesByUserId(@Param("userId") Long userId);

    /**
     * 按角色 ID 经角色-权限关联查询其直接关联的权限 ID。
     *
     * @param roleId 角色 ID
     * @return 权限 ID 集合
     */
    List<Long> selectPermissionIdsByRoleId(@Param("roleId") Long roleId);
}
