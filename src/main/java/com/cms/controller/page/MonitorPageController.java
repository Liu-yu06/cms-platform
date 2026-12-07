package com.cms.controller.page;

import com.cms.annotation.RequiresPermission;
import com.cms.dto.LoginLogQueryDTO;
import com.cms.dto.OperationLogQueryDTO;
import com.cms.service.OperationLogService;
import com.cms.service.SysLoginLogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 运维监控模块（操作日志 / 登录日志）页面控制器。
 * <p>
 * 构造器注入两个日志服务，JSP 以表格展示分页记录。
 *
 * @author cms-team
 */
@Controller
public class MonitorPageController {

    private final OperationLogService operationLogService;

    private final SysLoginLogService loginLogService;

    public MonitorPageController(OperationLogService operationLogService,
                                 SysLoginLogService loginLogService) {
        this.operationLogService = operationLogService;
        this.loginLogService = loginLogService;
    }

    /**
     * 操作日志分页页。
     */
    @RequiresPermission("monitor:operlog:list")
    @GetMapping("/monitor/operation-logs")
    public String operationLogs(OperationLogQueryDTO query, Model model) {
        model.addAttribute("page", operationLogService.pageLogs(query));
        model.addAttribute("query", query);
        return "monitor/operation-log";
    }

    /**
     * 登录日志分页页。
     */
    @RequiresPermission("monitor:loginlog:list")
    @GetMapping("/monitor/login-logs")
    public String loginLogs(LoginLogQueryDTO query, Model model) {
        model.addAttribute("page", loginLogService.pageLogs(query));
        model.addAttribute("query", query);
        return "monitor/login-log";
    }
}
