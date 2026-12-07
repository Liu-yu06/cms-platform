package com.cms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.UserContext;
import com.cms.common.BusinessException;
import com.cms.dto.LoginLogQueryDTO;
import com.cms.entity.SysLoginLog;
import com.cms.mapper.SysLoginLogMapper;
import com.cms.service.LogWriterService;
import com.cms.service.SysLoginLogService;
import com.cms.vo.LoginLogVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 登录日志服务实现。
 *
 * @author cms-auth
 */
@Service
public class SysLoginLogServiceImpl extends ServiceImpl<SysLoginLogMapper, SysLoginLog>
        implements SysLoginLogService {

    /** 登录结果中文名映射 */
    private static final String STATUS_SUCCESS_NAME = "成功";
    private static final String STATUS_FAIL_NAME = "失败";

    private final LogWriterService logWriterService;

    /**
     * 构造器注入日志异步落库服务。
     *
     * @param logWriterService 日志异步落库服务
     */
    public SysLoginLogServiceImpl(LogWriterService logWriterService) {
        this.logWriterService = logWriterService;
    }

    @Override
    public PageResult<LoginLogVO> pageLogs(LoginLogQueryDTO query) {
        Page<SysLoginLog> page = new Page<>(
                query.getPageNum() == null ? 1L : query.getPageNum(),
                query.getPageSize() == null ? 10L : query.getPageSize());
        IPage<SysLoginLog> resultPage = baseMapper.selectLoginLogPage(page,
                query.getUsername(), query.getStatus(), query.getLoginIp(),
                query.getBeginTime(), query.getEndTime());
        List<LoginLogVO> voList = new ArrayList<>();
        for (SysLoginLog log : resultPage.getRecords()) {
            voList.add(convertToVO(log));
        }
        return PageResult.of(resultPage, voList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLog(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "日志 ID 不能为空");
        }
        SysLoginLog exist = baseMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "登录日志不存在或已删除");
        }
        baseMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteLogs(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "待删除日志 ID 集合不能为空");
        }
        baseMapper.deleteBatchIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cleanAll() {
        baseMapper.physicallyClearAll();
    }

    @Override
    public void recordLoginLog(String username, String ip, String browser, String os,
                               Integer status, String message) {
        SysLoginLog loginLog = new SysLoginLog();
        loginLog.setUsername(username);
        loginLog.setLoginIp(ip);
        loginLog.setBrowser(browser);
        loginLog.setOs(os);
        loginLog.setStatus(status);
        loginLog.setMessage(message);
        loginLog.setLoginTime(new Date());
        // 异步线程不持有 UserContext，审计人在此先行确定：有登录上下文取本人，否则记系统账号
        Long operatorId = UserContext.getUserId();
        loginLog.setCreateBy(operatorId == null ? 0L : operatorId);
        loginLog.setUpdateBy(loginLog.getCreateBy());
        // 异步落库：登录接口无需等待日志写盘
        logWriterService.saveLoginLog(loginLog);
    }

    /**
     * 实体转视图。
     */
    private LoginLogVO convertToVO(SysLoginLog log) {
        LoginLogVO vo = new LoginLogVO();
        vo.setId(log.getId());
        vo.setUsername(log.getUsername());
        vo.setLoginIp(log.getLoginIp());
        vo.setLoginLocation(log.getLoginLocation());
        vo.setBrowser(log.getBrowser());
        vo.setOs(log.getOs());
        vo.setStatus(log.getStatus());
        vo.setStatusName(Integer.valueOf(1).equals(log.getStatus())
                ? STATUS_FAIL_NAME : STATUS_SUCCESS_NAME);
        vo.setMessage(log.getMessage());
        vo.setLoginTime(log.getLoginTime());
        return vo;
    }
}
