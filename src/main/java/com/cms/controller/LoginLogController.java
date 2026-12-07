package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.LoginLogQueryDTO;
import com.cms.service.SysLoginLogService;
import com.cms.vo.LoginLogVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 登录日志控制器。
 * <p>
 * 权限标识前缀 monitor:loginlog，覆盖登录日志分页、删除与清空。
 *
 * @author cms-auth
 */
@RestController
@RequestMapping("/api/login-logs")
public class LoginLogController {

    private final SysLoginLogService sysLoginLogService;

    public LoginLogController(SysLoginLogService sysLoginLogService) {
        this.sysLoginLogService = sysLoginLogService;
    }

    /**
     * 分页查询登录日志。
     */
    @GetMapping
    @RequiresPermission("monitor:loginlog:list")
    public Result<PageResult<LoginLogVO>> page(LoginLogQueryDTO query) {
        return Result.success(sysLoginLogService.pageLogs(query));
    }

    /**
     * 批量删除登录日志。
     */
    @DeleteMapping("/batch")
    @RequiresPermission("monitor:loginlog:delete")
    @Log(title = "登录日志", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> deleteBatch(@RequestBody List<Long> ids) {
        sysLoginLogService.deleteLogs(ids);
        return Result.success();
    }

    /**
     * 清空全部登录日志。
     */
    @DeleteMapping("/clean")
    @RequiresPermission("monitor:loginlog:delete")
    @Log(title = "登录日志", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> clean() {
        sysLoginLogService.cleanAll();
        return Result.success();
    }

    /**
     * 删除单条登录日志。
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("monitor:loginlog:delete")
    @Log(title = "登录日志", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> delete(@PathVariable("id") Long id) {
        sysLoginLogService.deleteLog(id);
        return Result.success();
    }
}
