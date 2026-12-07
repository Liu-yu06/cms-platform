package com.cms.service.impl;

import com.cms.entity.OperationLog;
import com.cms.entity.SysLoginLog;
import com.cms.mapper.OperationLogMapper;
import com.cms.mapper.SysLoginLogMapper;
import com.cms.service.LogWriterService;
import org.apache.log4j.Logger;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 日志异步落库实现。
 * <p>
 * 方法标注 {@code @Async("logExecutor")}，经 Spring 代理后在独立线程池中执行，
 * 因此写入时机在业务事务提交之后，天然不会随业务回滚；
 * 且异步线程不持有请求上下文，审计字段须由调用方在派发前填充完毕。
 * 线程池队列饱和时由调用线程执行（CallerRunsPolicy），保证日志不丢。
 *
 * @author cms-team
 */
@Service
public class LogWriterServiceImpl implements LogWriterService {

    private static final Logger LOGGER = Logger.getLogger(LogWriterServiceImpl.class);

    private final OperationLogMapper operationLogMapper;

    private final SysLoginLogMapper sysLoginLogMapper;

    public LogWriterServiceImpl(OperationLogMapper operationLogMapper,
                                SysLoginLogMapper sysLoginLogMapper) {
        this.operationLogMapper = operationLogMapper;
        this.sysLoginLogMapper = sysLoginLogMapper;
    }

    /**
     * 异步写入操作日志，失败仅记录错误日志。
     */
    @Override
    @Async("logExecutor")
    public void saveOperationLog(OperationLog operationLog) {
        try {
            operationLogMapper.insert(operationLog);
        } catch (Exception e) {
            LOGGER.error("操作日志异步落库失败：" + e.getMessage(), e);
        }
    }

    /**
     * 异步写入登录日志，失败仅记录错误日志。
     */
    @Override
    @Async("logExecutor")
    public void saveLoginLog(SysLoginLog loginLog) {
        try {
            sysLoginLogMapper.insert(loginLog);
        } catch (Exception e) {
            LOGGER.error("登录日志异步落库失败：" + e.getMessage(), e);
        }
    }
}
