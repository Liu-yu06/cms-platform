package com.cms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.CustomerAssignOwnerDTO;
import com.cms.dto.CustomerBatchDTO;
import com.cms.dto.CustomerCreateDTO;
import com.cms.dto.CustomerLevelUpdateDTO;
import com.cms.dto.CustomerQueryDTO;
import com.cms.dto.CustomerStatusUpdateDTO;
import com.cms.dto.CustomerUpdateDTO;
import com.cms.entity.Customer;
import com.cms.vo.CustomerDetailVO;
import com.cms.vo.CustomerOptionVO;
import com.cms.vo.CustomerStatsVO;
import com.cms.vo.CustomerVO;

import java.util.List;

/**
 * 客户管理服务接口。
 * <p>
 * 承载客户全生命周期：新增、编辑、删除、分页查询、负责人分配、
 * 状态流转、等级调整与统计口径。
 *
 * @author cms-customer-domain
 */
public interface CustomerService extends IService<Customer> {

    /**
     * 客户多条件分页查询。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<CustomerVO> pageCustomers(CustomerQueryDTO query);

    /**
     * 客户详情（含最近跟进记录）。
     *
     * @param id 客户 ID
     * @return 详情
     */
    CustomerDetailVO getCustomerDetail(Long id);

    /**
     * 新增客户。
     *
     * @param dto 新增入参
     * @return 新客户 ID
     */
    Long createCustomer(CustomerCreateDTO dto);

    /**
     * 编辑客户基础信息。
     *
     * @param dto 编辑入参
     */
    void updateCustomer(CustomerUpdateDTO dto);

    /**
     * 单条逻辑删除。
     *
     * @param id 客户 ID
     */
    void deleteCustomer(Long id);

    /**
     * 批量逻辑删除。
     *
     * @param dto 批量入参
     * @return 删除条数
     */
    int batchDeleteCustomers(CustomerBatchDTO dto);

    /**
     * 分配负责人：校验目标用户存在且状态正常。
     *
     * @param id  客户 ID
     * @param dto 分配入参
     */
    void assignOwner(Long id, CustomerAssignOwnerDTO dto);

    /**
     * 客户状态流转：1 潜在 → 2 意向 → 3 成交，任意状态可标记 4 流失。
     *
     * @param id  客户 ID
     * @param dto 状态流转入参
     */
    void changeStatus(Long id, CustomerStatusUpdateDTO dto);

    /**
     * 调整客户等级。
     *
     * @param id  客户 ID
     * @param dto 等级入参
     */
    void changeLevel(Long id, CustomerLevelUpdateDTO dto);

    /**
     * 客户下拉选项。
     *
     * @return 选项集合
     */
    List<CustomerOptionVO> listOptions();

    /**
     * 客户统计：漏斗各阶段数量、等级 / 来源分布、成交金额。
     *
     * @return 统计结果
     */
    CustomerStatsVO getStats();

    /**
     * 构建 MP 分页对象（供 controller 与测试复用）。
     *
     * @param query 查询条件
     * @return 分页对象
     */
    Page<CustomerVO> buildPage(CustomerQueryDTO query);
}
