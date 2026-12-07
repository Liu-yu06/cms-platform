package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.LoginLogQueryDTO;
import com.cms.entity.SysLoginLog;
import com.cms.vo.LoginLogVO;

import java.util.List;

/**
 * 登录日志服务接口。
 *
 * @author cms-auth
 */
public interface SysLoginLogService extends IService<SysLoginLog> {

    /**
     * 分页查询登录日志。
     *
     * @param query 查询条件
     * @return 分页日志视图
     */
    PageResult<LoginLogVO> pageLogs(LoginLogQueryDTO query);

    /**
     * 删除单条登录日志。
     *
     * @param id 日志 ID
     */
    void deleteLog(Long id);

    /**
     * 批量删除登录日志。
     *
     * @param ids 日志 ID 集合
     */
    void deleteLogs(List<Long> ids);

    /**
     * 清空全部登录日志。
     */
    void cleanAll();

    /**
     * 记录一条登录日志（供认证服务在登录成功/失败时调用）。
     *
     * @param username 登录账号
     * @param ip       客户端 IP
     * @param browser  浏览器标识
     * @param os       操作系统标识
     * @param status   结果：0 成功 1 失败
     * @param message  提示信息
     */
    void recordLoginLog(String username, String ip, String browser, String os,
                        Integer status, String message);
}
