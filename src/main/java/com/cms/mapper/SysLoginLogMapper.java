package com.cms.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.SysLoginLog;
import org.apache.ibatis.annotations.Param;

/**
 * 登录日志 Mapper。
 *
 * @author cms-auth
 */
public interface SysLoginLogMapper extends BaseMapper<SysLoginLog> {

    /**
     * 按条件分页查询登录日志。
     *
     * @param page       分页对象（MP 自动拼接 limit）
     * @param username   登录账号（模糊，可空）
     * @param status     登录结果（0 成功 1 失败，可空）
     * @param loginIp    登录 IP（模糊，可空）
     * @param beginTime  起始时间（可空）
     * @param endTime    结束时间（可空）
     * @return 分页结果
     */
    IPage<SysLoginLog> selectLoginLogPage(IPage<SysLoginLog> page,
                                          @Param("username") String username,
                                          @Param("status") Integer status,
                                          @Param("loginIp") String loginIp,
                                          @Param("beginTime") String beginTime,
                                          @Param("endTime") String endTime);

    /**
     * 物理清空全部登录日志（管理端 clean 操作）。
     *
     * @return 受影响行数
     */
    int physicallyClearAll();
}
