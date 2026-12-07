package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cms.dto.CustomerQueryDTO;
import com.cms.entity.Customer;
import com.cms.vo.CustomerLevelStatVO;
import com.cms.vo.CustomerOptionVO;
import com.cms.vo.CustomerVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 客户 Mapper。
 * <p>
 * 除 BaseMapper 提供的单表能力外，XML 中扩展：
 * 多条件分页（JOIN sys_user 带出负责人姓名）、
 * 编号唯一性校验、等级 / 来源 / 状态分组统计、成交金额汇总。
 *
 * @author cms-customer-domain
 */
public interface CustomerMapper extends BaseMapper<Customer> {

    /**
     * 客户多条件分页查询。
     *
     * @param page  MP 分页对象
     * @param query 查询条件
     * @return 当前页客户列表（含负责人姓名）
     */
    IPage<CustomerVO> selectCustomerPage(IPage<CustomerVO> page,
                                          @Param("query") CustomerQueryDTO query,
                                          @Param("orderByColumn") String orderByColumn,
                                          @Param("orderByDirection") String orderByDirection);

    /**
     * 统计指定客户编号的数量（用于唯一性校验）。
     *
     * @param customerCode 客户编号
     * @param excludeId    编辑时排除的客户 ID，新增传 null
     * @return 数量
     */
    Long countByCustomerCode(@Param("customerCode") String customerCode, @Param("excludeId") Long excludeId);

    /**
     * 校验目标用户存在且状态正常（负责人分配前置检查）。
     * 只读查询 sys_user，不创建该表的实体与完整 Mapper。
     *
     * @param userId 用户 ID
     * @return 存在且正常返回 1，否则 0
     */
    Long countNormalUserById(@Param("userId") Long userId);

    /**
     * 统计同一手机号的客户数量（创建 / 编辑时校验）。
     *
     * @param phone    手机号
     * @param excludeId 编辑时排除的客户 ID，新增传 null
     * @return 数量
     */
    Long countByPhone(@Param("phone") String phone, @Param("excludeId") Long excludeId);

    /**
     * 按客户等级分组统计数量。
     *
     * @return 等级分布
     */
    List<CustomerLevelStatVO> countGroupByLevel();

    /**
     * 按客户来源分组统计数量。
     *
     * @return 来源分布
     */
    List<CustomerLevelStatVO> countGroupBySource();

    /**
     * 按客户状态分组统计数量。
     *
     * @return 状态分布
     */
    List<CustomerLevelStatVO> countGroupByStatus();

    /**
     * 汇总全部成交客户的累计成交金额。
     *
     * @return 成交金额合计
     */
    BigDecimal sumDealAmount();

    /**
     * 客户下拉选项列表（未删除）。
     *
     * @return 选项集合
     */
    List<CustomerOptionVO> selectCustomerOptions();

    /**
     * 按 ID 查询客户详情（JOIN sys_user 带出负责人姓名）。
     *
     * @param id 客户 ID
     * @return 详情 VO，不存在返回 null
     */
    com.cms.vo.CustomerDetailVO selectCustomerDetailById(@Param("id") Long id);
}
