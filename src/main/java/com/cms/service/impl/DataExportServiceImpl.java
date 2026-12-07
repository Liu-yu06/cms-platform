package com.cms.service.impl;

import com.cms.common.PageResult;
import com.cms.common.export.CsvDocument;
import com.cms.common.export.ExportColumn;
import com.cms.common.export.TableExportHelper;
import com.cms.dto.ArticleQueryDTO;
import com.cms.dto.CustomerQueryDTO;
import com.cms.dto.LoginLogQueryDTO;
import com.cms.dto.OperationLogQueryDTO;
import com.cms.dto.UserQueryDTO;
import com.cms.service.ArticleService;
import com.cms.service.CustomerService;
import com.cms.service.DataExportService;
import com.cms.service.OperationLogService;
import com.cms.service.SysLoginLogService;
import com.cms.service.SysUserService;
import com.cms.vo.ArticleListVO;
import com.cms.vo.CustomerVO;
import com.cms.vo.LoginLogVO;
import com.cms.vo.OperationLogVO;
import com.cms.vo.UserVO;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 数据导出服务实现。
 * <p>
 * 以构造器注入各业务服务，导出时复用列表查询与数据范围过滤；通过分页
 * 循环拉取全部命中记录，再用声明式列定义组装为 CSV 文档。日期字段统一
 * 格式化为 yyyy-MM-dd HH:mm:ss，避免输出原始 Date 文本。
 *
 * @author cms-service
 */
@Service
public class DataExportServiceImpl implements DataExportService {

    /** 单页拉取条数，与系统最大页长保持一致 */
    private static final long FETCH_PAGE_SIZE = 100L;

    /** 导出日期时间格式 */
    private static final String TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    private final SysUserService userService;

    private final ArticleService articleService;

    private final OperationLogService operationLogService;

    private final SysLoginLogService loginLogService;

    private final CustomerService customerService;

    /**
     * 构造器注入导出所需的业务服务。
     *
     * @param userService          用户服务
     * @param articleService       文章服务
     * @param operationLogService  操作日志服务
     * @param loginLogService      登录日志服务
     * @param customerService      客户服务
     */
    public DataExportServiceImpl(SysUserService userService,
                                 ArticleService articleService,
                                 OperationLogService operationLogService,
                                 SysLoginLogService loginLogService,
                                 CustomerService customerService) {
        this.userService = userService;
        this.articleService = articleService;
        this.operationLogService = operationLogService;
        this.loginLogService = loginLogService;
        this.customerService = customerService;
    }

    /**
     * 分页取数回调，屏蔽不同查询 DTO 的差异。
     *
     * @param <T> 行数据类型
     */
    private interface PageFetcher<T> {

        /**
         * 拉取指定页。
         *
         * @param pageNum  页码
         * @param pageSize 页长
         * @return 分页结果
         */
        PageResult<T> fetch(long pageNum, long pageSize);
    }

    /**
     * 循环分页拉取全部命中数据。
     *
     * @param fetcher 分页取数回调
     * @param <T>     行数据类型
     * @return 全量数据集合
     */
    private <T> List<T> fetchAll(PageFetcher<T> fetcher) {
        List<T> all = new ArrayList<>();
        long pageNum = 1L;
        while (true) {
            PageResult<T> result = fetcher.fetch(pageNum, FETCH_PAGE_SIZE);
            if (result.getList() != null) {
                all.addAll(result.getList());
            }
            if (result.getList() == null || result.getList().isEmpty()
                    || all.size() >= result.getTotal()) {
                break;
            }
            pageNum++;
        }
        return all;
    }

    /**
     * 格式化日期，null 安全。
     *
     * @param time 日期对象
     * @return 格式化文本，null 返回空串
     */
    private String formatTime(Date time) {
        if (time == null) {
            return "";
        }
        return new SimpleDateFormat(TIME_PATTERN).format(time);
    }

    @Override
    public CsvDocument exportUsers(UserQueryDTO query) {
        UserQueryDTO condition = query == null ? new UserQueryDTO() : query;
        List<UserVO> data = fetchAll((pageNum, pageSize) -> {
            condition.setPageNum(pageNum);
            condition.setPageSize(pageSize);
            return userService.pageUsers(condition);
        });
        List<ExportColumn<UserVO>> columns = new ArrayList<>();
        columns.add(ExportColumn.of("用户ID", UserVO::getId));
        columns.add(ExportColumn.of("登录账号", UserVO::getUsername));
        columns.add(ExportColumn.of("昵称", UserVO::getNickname));
        columns.add(ExportColumn.of("真实姓名", UserVO::getRealName));
        columns.add(ExportColumn.of("性别", UserVO::getGenderName));
        columns.add(ExportColumn.of("手机号", UserVO::getPhone));
        columns.add(ExportColumn.of("邮箱", UserVO::getEmail));
        columns.add(ExportColumn.of("所属部门", UserVO::getDepartment));
        columns.add(ExportColumn.of("岗位", UserVO::getPosition));
        columns.add(ExportColumn.of("账号状态", UserVO::getStatusName));
        return TableExportHelper.build(columns, data);
    }

    @Override
    public CsvDocument exportArticles(ArticleQueryDTO query) {
        ArticleQueryDTO condition = query == null ? new ArticleQueryDTO() : query;
        List<ArticleListVO> data = fetchAll((pageNum, pageSize) -> {
            condition.setPageNum(pageNum);
            condition.setPageSize(pageSize);
            return articleService.pageArticles(condition);
        });
        List<ExportColumn<ArticleListVO>> columns = new ArrayList<>();
        columns.add(ExportColumn.of("文章ID", ArticleListVO::getId));
        columns.add(ExportColumn.of("标题", ArticleListVO::getTitle));
        columns.add(ExportColumn.of("所属分类", ArticleListVO::getCategoryName));
        columns.add(ExportColumn.of("作者", ArticleListVO::getAuthorName));
        columns.add(ExportColumn.of("浏览量", ArticleListVO::getViewCount));
        columns.add(ExportColumn.of("评论数", ArticleListVO::getCommentCount));
        columns.add(ExportColumn.of("点赞数", ArticleListVO::getLikeCount));
        columns.add(ExportColumn.of("文章状态", ArticleListVO::getStatusLabel));
        columns.add(ExportColumn.of("发布时间", vo -> formatTime(vo.getPublishTime())));
        return TableExportHelper.build(columns, data);
    }

    @Override
    public CsvDocument exportCustomers(CustomerQueryDTO query) {
        CustomerQueryDTO condition = query == null ? new CustomerQueryDTO() : query;
        List<CustomerVO> data = fetchAll((pageNum, pageSize) -> {
            condition.setPageNum(pageNum);
            condition.setPageSize(pageSize);
            return customerServicePage(condition);
        });
        List<ExportColumn<CustomerVO>> columns = new ArrayList<>();
        columns.add(ExportColumn.of("客户ID", CustomerVO::getId));
        columns.add(ExportColumn.of("客户名称", CustomerVO::getCustomerName));
        columns.add(ExportColumn.of("所属公司", CustomerVO::getCompanyName));
        columns.add(ExportColumn.of("联系人", CustomerVO::getContactPerson));
        columns.add(ExportColumn.of("联系电话", CustomerVO::getPhone));
        columns.add(ExportColumn.of("客户等级", CustomerVO::getLevelName));
        columns.add(ExportColumn.of("客户来源", CustomerVO::getSourceName));
        columns.add(ExportColumn.of("负责人", CustomerVO::getOwnerName));
        columns.add(ExportColumn.of("客户状态", CustomerVO::getStatusName));
        columns.add(ExportColumn.of("成交金额", CustomerVO::getDealAmount));
        return TableExportHelper.build(columns, data);
    }

    /**
     * 客户分页取数的薄封装，便于在 lambda 中保持类型清晰。
     *
     * @param condition 查询条件
     * @return 客户分页结果
     */
    private PageResult<CustomerVO> customerServicePage(CustomerQueryDTO condition) {
        return customerService.pageCustomers(condition);
    }

    @Override
    public CsvDocument exportOperationLogs(OperationLogQueryDTO query) {
        OperationLogQueryDTO condition = query == null ? new OperationLogQueryDTO() : query;
        List<OperationLogVO> data = fetchAll((pageNum, pageSize) -> {
            condition.setPageNum(pageNum);
            condition.setPageSize(pageSize);
            return operationLogService.pageLogs(condition);
        });
        List<ExportColumn<OperationLogVO>> columns = new ArrayList<>();
        columns.add(ExportColumn.of("日志ID", OperationLogVO::getId));
        columns.add(ExportColumn.of("功能模块", OperationLogVO::getTitle));
        columns.add(ExportColumn.of("业务类型", OperationLogVO::getBusinessTypeName));
        columns.add(ExportColumn.of("请求方式", OperationLogVO::getRequestMethod));
        columns.add(ExportColumn.of("请求地址", OperationLogVO::getRequestUrl));
        columns.add(ExportColumn.of("操作人", OperationLogVO::getOperUserName));
        columns.add(ExportColumn.of("操作IP", OperationLogVO::getOperIp));
        columns.add(ExportColumn.of("耗时(ms)", OperationLogVO::getCostTime));
        columns.add(ExportColumn.of("执行状态", OperationLogVO::getStatusName));
        columns.add(ExportColumn.of("记录时间", vo -> formatTime(vo.getCreateTime())));
        return TableExportHelper.build(columns, data);
    }

    @Override
    public CsvDocument exportLoginLogs(LoginLogQueryDTO query) {
        LoginLogQueryDTO condition = query == null ? new LoginLogQueryDTO() : query;
        List<LoginLogVO> data = fetchAll((pageNum, pageSize) -> {
            condition.setPageNum(pageNum);
            condition.setPageSize(pageSize);
            return loginLogService.pageLogs(condition);
        });
        List<ExportColumn<LoginLogVO>> columns = new ArrayList<>();
        columns.add(ExportColumn.of("日志ID", LoginLogVO::getId));
        columns.add(ExportColumn.of("登录账号", LoginLogVO::getUsername));
        columns.add(ExportColumn.of("登录IP", LoginLogVO::getLoginIp));
        columns.add(ExportColumn.of("归属地", LoginLogVO::getLoginLocation));
        columns.add(ExportColumn.of("浏览器", LoginLogVO::getBrowser));
        columns.add(ExportColumn.of("操作系统", LoginLogVO::getOs));
        columns.add(ExportColumn.of("登录状态", LoginLogVO::getStatusName));
        columns.add(ExportColumn.of("提示信息", LoginLogVO::getMessage));
        columns.add(ExportColumn.of("登录时间", vo -> formatTime(vo.getLoginTime())));
        return TableExportHelper.build(columns, data);
    }
}
