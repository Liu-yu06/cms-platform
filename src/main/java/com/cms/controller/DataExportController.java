package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RequiresPermission;
import com.cms.common.export.CsvDocument;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.ArticleQueryDTO;
import com.cms.dto.CustomerQueryDTO;
import com.cms.dto.LoginLogQueryDTO;
import com.cms.dto.OperationLogQueryDTO;
import com.cms.dto.UserQueryDTO;
import com.cms.service.DataExportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 数据导出控制器。
 * <p>
 * 以 GET 方式触发各模块 CSV 导出，统一设置下载响应头并写入文档字节流。
 * 文件名同时提供兼容写法与 UTF-8 编码写法，避免中文文件名在不同浏览器下乱码。
 *
 * @author cms-controller
 */
@RestController
@RequestMapping("/api/export")
public class DataExportController {

    private final DataExportService dataExportService;

    /**
     * 构造器注入导出服务。
     *
     * @param dataExportService 导出服务
     */
    public DataExportController(DataExportService dataExportService) {
        this.dataExportService = dataExportService;
    }

    /**
     * 导出用户。
     *
     * @param query    查询条件
     * @param response 响应对象
     * @throws Exception 写入响应失败时抛出
     */
    @GetMapping("/users")
    @RequiresPermission("system:user:list")
    @Log(title = "用户导出", businessType = LogBusinessTypeEnum.EXPORT)
    public void exportUsers(UserQueryDTO query, HttpServletResponse response) throws Exception {
        writeCsv(response, "用户数据", dataExportService.exportUsers(query));
    }

    /**
     * 导出文章。
     *
     * @param query    查询条件
     * @param response 响应对象
     * @throws Exception 写入响应失败时抛出
     */
    @GetMapping("/articles")
    @RequiresPermission("content:article:list")
    @Log(title = "文章导出", businessType = LogBusinessTypeEnum.EXPORT)
    public void exportArticles(ArticleQueryDTO query, HttpServletResponse response) throws Exception {
        writeCsv(response, "文章数据", dataExportService.exportArticles(query));
    }

    /**
     * 导出客户。
     *
     * @param query    查询条件
     * @param response 响应对象
     * @throws Exception 写入响应失败时抛出
     */
    @GetMapping("/customers")
    @RequiresPermission("customer:customer:list")
    @Log(title = "客户导出", businessType = LogBusinessTypeEnum.EXPORT)
    public void exportCustomers(CustomerQueryDTO query, HttpServletResponse response) throws Exception {
        writeCsv(response, "客户数据", dataExportService.exportCustomers(query));
    }

    /**
     * 导出操作日志。
     *
     * @param query    查询条件
     * @param response 响应对象
     * @throws Exception 写入响应失败时抛出
     */
    @GetMapping("/operation-logs")
    @RequiresPermission("monitor:operlog:list")
    @Log(title = "操作日志导出", businessType = LogBusinessTypeEnum.EXPORT)
    public void exportOperationLogs(OperationLogQueryDTO query,
                                    HttpServletResponse response) throws Exception {
        writeCsv(response, "操作日志", dataExportService.exportOperationLogs(query));
    }

    /**
     * 导出登录日志。
     *
     * @param query    查询条件
     * @param response 响应对象
     * @throws Exception 写入响应失败时抛出
     */
    @GetMapping("/login-logs")
    @RequiresPermission("monitor:loginlog:list")
    @Log(title = "登录日志导出", businessType = LogBusinessTypeEnum.EXPORT)
    public void exportLoginLogs(LoginLogQueryDTO query,
                                HttpServletResponse response) throws Exception {
        writeCsv(response, "登录日志", dataExportService.exportLoginLogs(query));
    }

    /**
     * 统一设置下载响应头并写出 CSV 字节。
     *
     * @param response 响应对象
     * @param fileBase 文件名（不含扩展名）
     * @param document CSV 文档
     * @throws Exception 构建字节或写入失败时抛出
     */
    private void writeCsv(HttpServletResponse response, String fileBase,
                          CsvDocument document) throws Exception {
        String encodedName = URLEncoder.encode(fileBase + ".csv", StandardCharsets.UTF_8.name())
                .replace("+", "%20");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment;filename=" + encodedName + ";filename*=UTF-8''" + encodedName);
        byte[] bytes = document.buildBytes();
        response.setContentLength(bytes.length);
        OutputStream outputStream = response.getOutputStream();
        outputStream.write(bytes);
        outputStream.flush();
    }
}
