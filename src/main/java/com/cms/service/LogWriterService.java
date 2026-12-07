package com.cms.service;

import com.cms.entity.OperationLog;
import com.cms.entity.SysLoginLog;

/**
 * 日志异步落库服务。
 * <p>
 * 操作日志与登录日志均属于“旁路数据”：写入失败不应影响主业务，
 * 写入过程也不应占用请求线程等待磁盘 I/O。调用方在请求线程内完成
 * 日志实体的组装（含操作人等会话信息），再交由本服务异步写入。
 *
 * @author cms-team
 */
public interface LogWriterService {

    /**
     * 异步写入一条操作日志。
     *
     * @param operationLog 已组装完成的操作日志实体
     */
    void saveOperationLog(OperationLog operationLog);

    /**
     * 异步写入一条登录日志。
     *
     * @param loginLog 已组装完成的登录日志实体
     */
    void saveLoginLog(SysLoginLog loginLog);
}
