package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RequiresPermission;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.OperationLogQueryDTO;
import com.cms.service.OperationLogService;
import com.cms.vo.OperationLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 操作日志控制器。
 * <p>
 * 路径与权限标识遵循 CONTRACT 8.13：分页查询、单条删除、批量删除、清空。
 *
 * @author cms-customer-domain
 */
@RestController
@RequestMapping("/api/operation-logs")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 操作日志条件分页。
     */
    @GetMapping
    @RequiresPermission("monitor:operlog:list")
    public Result<PageResult<OperationLogVO>> list(OperationLogQueryDTO query) {
        return Result.success(operationLogService.pageLogs(query));
    }

    /**
     * 删除单条日志。
     */
    @DeleteMapping("/{id}")
    @RequiresPermission("monitor:operlog:delete")
    @Log(title = "操作日志", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Void> delete(@PathVariable("id") Long id) {
        operationLogService.deleteLog(id);
        return Result.success();
    }

    /**
     * 批量删除日志。
     */
    @DeleteMapping("/batch")
    @RequiresPermission("monitor:operlog:delete")
    @Log(title = "操作日志", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Integer> batchDelete(@RequestBody List<Long> ids) {
        return Result.success("批量删除成功", operationLogService.batchDeleteLogs(ids));
    }

    /**
     * 清空全部日志（逻辑删除）。
     */
    @DeleteMapping("/clean")
    @RequiresPermission("monitor:operlog:delete")
    @Log(title = "操作日志", businessType = LogBusinessTypeEnum.DELETE)
    public Result<Integer> clean() {
        return Result.success("日志清理完成", operationLogService.cleanAllLogs());
    }
}
