package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 系统用户 Mapper。
 * <p>
 * 基础 CRUD 由 {@link BaseMapper} 提供；本接口扩展登录鉴权所需的
 * 「用户→角色→权限」关联查询，避免服务层循环单查。
 *
 * @author cms-auth
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 按用户名查询未删除用户（登录鉴权入口）。
     *
     * @param username 登录账号
     * @return 匹配的用户，不存在返回 null
     */
    SysUser selectByUsername(@Param("username") String username);

    /**
     * 按用户 ID 经用户-角色关联查询全部角色编码。
     *
     * @param userId 用户 ID
     * @return 角色编码集合，无角色返回空集合
     */
    List<String> selectRoleCodesByUserId(@Param("userId") Long userId);

    /**
     * 按用户 ID 经 用户→角色→权限 关联查询全部权限标识。
     *
     * @param userId 用户 ID
     * @return 权限标识集合，无权限返回空集合
     */
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);

    /**
     * 记录一次密码错误：失败次数原子加一，达到阈值时写入锁定截止时间。
     * 使用数据库侧自增而非“先查后改”，避免并发猜测密码时丢失计数。
     *
     * @param userId   用户 ID
     * @param lockTime 锁定截止时间；本次未达到阈值时传 null，不改动原锁定时间
     * @return 影响行数
     */
    int recordLoginFailure(@Param("userId") Long userId, @Param("lockTime") Date lockTime);

    /**
     * 登录成功后清零失败次数与锁定时间。
     *
     * @param userId 用户 ID
     * @return 影响行数
     */
    int resetLoginFailure(@Param("userId") Long userId);
}
