package com.cms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.OperationLogQueryDTO;
import com.cms.entity.OperationLog;
import com.cms.vo.OperationLogVO;

import java.util.List;

/**
 * 操作日志查询与清理服务接口。
 * <p>
 * 日志写入由操作日志切面完成，本服务只负责展示侧查询、
 * 手机号等敏感信息脱敏、单条 / 批量 / 清空的逻辑删除。
 *
 * @author cms-customer-domain
 */
public interface OperationLogService extends IService<OperationLog> {

    /**
     * 条件分页查询日志。
     *
     * @param query 查询条件
     * @return 分页结果（手机号已脱敏）
     */
    PageResult<OperationLogVO> pageLogs(OperationLogQueryDTO query);

    /**
     * 单条逻辑删除。
     *
     * @param id 日志 ID
     */
    void deleteLog(Long id);

    /**
     * 批量逻辑删除。
     *
     * @param ids 日志 ID 列表
     * @return 删除条数
     */
    int batchDeleteLogs(List<Long> ids);

    /**
     * 清空全部日志（逻辑删除）。
     *
     * @return 清理条数
     */
    int cleanAllLogs();

    /**
     * 构建 MP 分页对象。
     *
     * @param query 查询条件
     * @return 分页对象
     */
    Page<OperationLogVO> buildPage(OperationLogQueryDTO query);
}
