package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.SysUserRole;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户-角色关联 Mapper。
 *
 * @author cms-auth
 */
public interface SysUserRoleMapper extends BaseMapper<SysUserRole> {

    /**
     * 按用户 ID 查询其已分配的角色 ID。
     *
     * @param userId 用户 ID
     * @return 角色 ID 集合
     */
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 按用户 ID 物理删除其全部角色关联（重新分配前调用）。
     *
     * @param userId 用户 ID
     * @return 受影响行数
     */
    int deleteByUserId(@Param("userId") Long userId);
}
