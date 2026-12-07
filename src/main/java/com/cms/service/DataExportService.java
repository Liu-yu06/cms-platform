package com.cms.service;

import com.cms.common.export.CsvDocument;
import com.cms.dto.ArticleQueryDTO;
import com.cms.dto.CustomerQueryDTO;
import com.cms.dto.LoginLogQueryDTO;
import com.cms.dto.OperationLogQueryDTO;
import com.cms.dto.UserQueryDTO;

/**
 * 数据导出服务接口。
 * <p>
 * 面向后台各业务模块提供 CSV 导出能力，导出沿用对应列表的查询条件，
 * 通过分页循环拉取全部命中数据，保证数据范围与权限过滤仍然生效。
 *
 * @author cms-service
 */
public interface DataExportService {

    /**
     * 导出用户数据。
     *
     * @param query 用户查询条件
     * @return CSV 文档
     */
    CsvDocument exportUsers(UserQueryDTO query);

    /**
     * 导出文章数据。
     *
     * @param query 文章查询条件
     * @return CSV 文档
     */
    CsvDocument exportArticles(ArticleQueryDTO query);

    /**
     * 导出客户数据。
     *
     * @param query 客户查询条件
     * @return CSV 文档
     */
    CsvDocument exportCustomers(CustomerQueryDTO query);

    /**
     * 导出操作日志。
     *
     * @param query 操作日志查询条件
     * @return CSV 文档
     */
    CsvDocument exportOperationLogs(OperationLogQueryDTO query);

    /**
     * 导出登录日志。
     *
     * @param query 登录日志查询条件
     * @return CSV 文档
     */
    CsvDocument exportLoginLogs(LoginLogQueryDTO query);
}
