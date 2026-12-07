package com.cms.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.enums.CustomerLevelEnum;
import com.cms.common.enums.CustomerSourceEnum;
import com.cms.common.enums.CustomerStatusEnum;
import com.cms.common.utils.MaskUtils;
import com.cms.common.utils.PageUtils;
import com.cms.common.utils.SortUtils;
import com.cms.dto.CustomerAssignOwnerDTO;
import com.cms.dto.CustomerBatchDTO;
import com.cms.dto.CustomerCreateDTO;
import com.cms.dto.CustomerLevelUpdateDTO;
import com.cms.dto.CustomerQueryDTO;
import com.cms.dto.CustomerStatusUpdateDTO;
import com.cms.dto.CustomerUpdateDTO;
import com.cms.entity.ContactRecord;
import com.cms.entity.Customer;
import com.cms.mapper.ContactRecordMapper;
import com.cms.mapper.CustomerMapper;
import com.cms.service.CustomerService;
import com.cms.vo.CustomerDetailVO;
import com.cms.vo.CustomerLevelStatVO;
import com.cms.vo.CustomerOptionVO;
import com.cms.vo.CustomerStatsVO;
import com.cms.vo.CustomerVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 客户管理服务实现。
 * <p>
 * 集中实现：客户编号生成与唯一校验、负责人分配前置校验、
 * 客户生命周期状态流转规则（1→2→3，任意状态→4 流失）、
 * 列表手机号脱敏、统计口径聚合。
 *
 * @author cms-customer-domain
 */
@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, Customer>
        implements CustomerService {

    /** 排序字段白名单：实体字段名 -> 物理列名 */
    private static final Map<String, String> SORT_WHITELIST = new HashMap<>();

    static {
        SORT_WHITELIST.put("createTime", "c.create_time");
        SORT_WHITELIST.put("updateTime", "c.update_time");
        SORT_WHITELIST.put("nextContactTime", "c.next_contact_time");
        SORT_WHITELIST.put("level", "c.level");
        SORT_WHITELIST.put("dealTime", "c.deal_time");
    }

    /**
     * 状态机规则委托给纯规则类 {@link CustomerFlowRule}，
     * 保留本方法仅为兼容既有单测调用入口。
     */
    static boolean canTransition(Integer from, Integer to) {
        return CustomerFlowRule.canTransition(from, to);
    }

    private final ContactRecordMapper contactRecordMapper;

    public CustomerServiceImpl(ContactRecordMapper contactRecordMapper) {
        this.contactRecordMapper = contactRecordMapper;
    }

    @Override
    public PageResult<CustomerVO> pageCustomers(CustomerQueryDTO query) {
        Page<CustomerVO> page = buildPage(query);
        String orderByColumn = resolveOrderByColumn(query);
        String orderByDirection = resolveOrderByDirection(query);
        baseMapper.selectCustomerPage(page, query, orderByColumn, orderByDirection);
        List<CustomerVO> records = page.getRecords();
        for (CustomerVO vo : records) {
            applyDisplayNames(vo);
            applyMask(vo);
        }
        return PageResult.of(page, records);
    }

    @Override
    public CustomerDetailVO getCustomerDetail(Long id) {
        Customer customer = requireCustomer(id);
        CustomerDetailVO vo = new CustomerDetailVO();
        BeanUtils.copyProperties(customer, vo);
        vo.setLevelName(CustomerLevelEnum.fromCode(customer.getLevel()) == null
                ? null : CustomerLevelEnum.fromCode(customer.getLevel()).getLabel());
        vo.setSourceName(CustomerSourceEnum.fromCode(customer.getSource()) == null
                ? null : CustomerSourceEnum.fromCode(customer.getSource()).getLabel());
        vo.setStatusName(CustomerStatusEnum.fromCode(customer.getStatus()) == null
                ? null : CustomerStatusEnum.fromCode(customer.getStatus()).getLabel());
        Long recordCount = contactRecordMapper.countByCustomerId(id);
        vo.setContactRecordCount(recordCount == null ? 0L : recordCount);
        // 最近 5 条跟进记录，由 XML 一次查出，避免 N+1
        List<com.cms.vo.ContactRecordVO> recent = contactRecordMapper.selectByCustomerId(id);
        if (recent != null && recent.size() > 5) {
            recent = recent.subList(0, 5);
        }
        for (com.cms.vo.ContactRecordVO record : recent) {
            record.setContactPhone(MaskUtils.maskPhone(record.getContactPhone()));
        }
        vo.setRecentRecords(recent);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCustomer(CustomerCreateDTO dto) {
        // 等级与来源枚举合法性兜底校验
        CustomerFlowRule.validateLevel(dto.getLevel());
        CustomerFlowRule.validateSource(dto.getSource());
        // 手机号唯一性校验
        assertPhoneAvailable(dto.getPhone(), null);
        // 负责人分配前置校验
        if (dto.getOwnerUserId() != null) {
            requireNormalUser(dto.getOwnerUserId());
        }
        Customer customer = new Customer();
        BeanUtils.copyProperties(dto, customer);
        // 客户编号：未传则服务端生成；已传则校验唯一
        String code = generateCustomerCode(dto.getCustomerCode());
        customer.setCustomerCode(code);
        // 初始状态固定为潜在客户
        customer.setStatus(CustomerStatusEnum.POTENTIAL.getCode());
        if (customer.getLevel() == null) {
            customer.setLevel(CustomerLevelEnum.NORMAL.getCode());
        }
        if (customer.getSource() == null) {
            customer.setSource(CustomerSourceEnum.OTHER.getCode());
        }
        save(customer);
        return customer.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCustomer(CustomerUpdateDTO dto) {
        Customer customer = requireCustomer(dto.getId());
        CustomerFlowRule.validateLevel(dto.getLevel());
        CustomerFlowRule.validateSource(dto.getSource());
        assertPhoneAvailable(dto.getPhone(), dto.getId());
        customer.setCustomerName(dto.getCustomerName());
        customer.setCompanyName(dto.getCompanyName());
        customer.setContactPerson(dto.getContactPerson());
        customer.setPhone(dto.getPhone());
        customer.setEmail(dto.getEmail());
        customer.setGender(dto.getGender());
        customer.setLevel(dto.getLevel() == null ? customer.getLevel() : dto.getLevel());
        customer.setSource(dto.getSource() == null ? customer.getSource() : dto.getSource());
        customer.setIndustry(dto.getIndustry());
        customer.setWebsite(dto.getWebsite());
        customer.setAddress(dto.getAddress());
        customer.setRegion(dto.getRegion());
        customer.setCreditCode(dto.getCreditCode());
        customer.setRemark(dto.getRemark());
        customer.setNextContactTime(dto.getNextContactTime());
        updateById(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCustomer(Long id) {
        requireCustomer(id);
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchDeleteCustomers(CustomerBatchDTO dto) {
        if (dto.getIds() == null || dto.getIds().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "批量删除的客户 ID 列表不能为空");
        }
        boolean ok = removeByIds(dto.getIds());
        return ok ? dto.getIds().size() : 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignOwner(Long id, CustomerAssignOwnerDTO dto) {
        Customer customer = requireCustomer(id);
        requireNormalUser(dto.getOwnerUserId());
        if (dto.getOwnerUserId().equals(customer.getOwnerUserId())) {
            // 同一负责人重复分配不视为错误，但也不产生更新
            return;
        }
        customer.setOwnerUserId(dto.getOwnerUserId());
        updateById(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, CustomerStatusUpdateDTO dto) {
        Customer customer = requireCustomer(id);
        Integer from = customer.getStatus();
        Integer to = dto.getStatus();
        if (from == null || to == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "客户状态缺失，无法流转");
        }
        if (from.equals(to)) {
            throw new BusinessException(ResultCode.CONFLICT, "客户已处于目标状态，无需重复流转");
        }
        boolean canTransition = canTransition(from, to);
        if (!canTransition) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR,
                    "非法状态流转：" + describeStatus(from) + " -> " + describeStatus(to));
        }
        customer.setStatus(to);
        // 成交时写成交时间与成交金额
        if (to == CustomerStatusEnum.DEAL.getCode()) {
            customer.setDealTime(new Date());
            if (dto.getDealAmount() != null) {
                if (dto.getDealAmount().compareTo(BigDecimal.ZERO) < 0) {
                    throw new BusinessException(ResultCode.PARAM_ERROR, "成交金额不能为负数");
                }
                customer.setDealAmount(dto.getDealAmount());
            }
        }
        updateById(customer);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeLevel(Long id, CustomerLevelUpdateDTO dto) {
        Customer customer = requireCustomer(id);
        if (!CustomerLevelEnum.isValidCode(dto.getLevel())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "客户等级取值非法：" + dto.getLevel());
        }
        customer.setLevel(dto.getLevel());
        updateById(customer);
    }

    @Override
    public List<CustomerOptionVO> listOptions() {
        return baseMapper.selectCustomerOptions();
    }

    @Override
    public CustomerStatsVO getStats() {
        List<CustomerLevelStatVO> levelStats = baseMapper.countGroupByLevel();
        List<CustomerLevelStatVO> sourceStats = baseMapper.countGroupBySource();
        List<CustomerLevelStatVO> statusStats = baseMapper.countGroupByStatus();
        CustomerStatsVO vo = new CustomerStatsVO();
        long total = 0L;
        long potential = 0L;
        long intention = 0L;
        long deal = 0L;
        long lost = 0L;
        for (CustomerLevelStatVO stat : statusStats) {
            long count = stat.getCount() == null ? 0L : stat.getCount();
            total += count;
            Integer code = stat.getCode();
            if (CustomerStatusEnum.POTENTIAL.getCode() == code) {
                potential = count;
            } else if (CustomerStatusEnum.INTENTION.getCode() == code) {
                intention = count;
            } else if (CustomerStatusEnum.DEAL.getCode() == code) {
                deal = count;
            } else if (CustomerStatusEnum.LOST.getCode() == code) {
                lost = count;
            }
        }
        vo.setTotalCount(total);
        vo.setPotentialCount(potential);
        vo.setIntentionCount(intention);
        vo.setDealCount(deal);
        vo.setLostCount(lost);
        BigDecimal totalDealAmount = baseMapper.sumDealAmount();
        vo.setTotalDealAmount(totalDealAmount == null ? BigDecimal.ZERO : totalDealAmount);
        // 成交转化率 = 成交客户数 / 客户总数 * 100，保留两位
        if (total > 0) {
            BigDecimal rate = BigDecimal.valueOf(deal)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
            vo.setDealConversionRate(rate);
        } else {
            vo.setDealConversionRate(BigDecimal.ZERO);
        }
        vo.setLevelStats(levelStats);
        vo.setSourceStats(sourceStats);
        return vo;
    }

    @Override
    public Page<CustomerVO> buildPage(CustomerQueryDTO query) {
        return PageUtils.buildPage(query == null ? null : query.getPageNum(),
                query == null ? null : query.getPageSize());
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 加载客户，不存在抛业务异常。
     */
    private Customer requireCustomer(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "客户 ID 不能为空");
        }
        Customer customer = getById(id);
        if (customer == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "客户不存在或已删除");
        }
        return customer;
    }

    /**
     * 校验目标用户存在且状态正常。
     */
    private void requireNormalUser(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "负责人用户 ID 不能为空");
        }
        Long count = baseMapper.countNormalUserById(userId);
        if (count == null || count <= 0) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR,
                    "目标负责人不存在或已停用，无法分配客户");
        }
    }

    /**
     * 校验手机号是否已被其他客户占用。
     */
    private void assertPhoneAvailable(String phone, Long excludeId) {
        if (phone == null || phone.trim().isEmpty()) {
            return;
        }
        Long count = baseMapper.countByPhone(phone.trim(), excludeId);
        if (count != null && count > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "该联系电话已被其他客户占用：" + phone);
        }
    }

    /**
     * 生成客户编号：优先使用入参，否则按 KH + 年月日时分秒生成，
     * 生成后做唯一性校验。
     */
    private String generateCustomerCode(String requestedCode) {
        String code;
        if (requestedCode != null && !requestedCode.trim().isEmpty()) {
            code = requestedCode.trim();
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            code = "KH" + sdf.format(new Date());
        }
        Long exists = baseMapper.countByCustomerCode(code, null);
        if (exists != null && exists > 0) {
            throw new BusinessException(ResultCode.CONFLICT, "客户编号已存在：" + code);
        }
        return code;
    }

    /**
     * 状态码转中文名，委托规则类。
     */
    private String describeStatus(Integer code) {
        return CustomerFlowRule.describeStatus(code);
    }

    /**
     * 排序字段白名单解析，返回物理列名；未传排序返回 null。
     */
    private String resolveOrderByColumn(CustomerQueryDTO query) {
        if (query == null || query.getSortFields() == null || query.getSortFields().isEmpty()) {
            return null;
        }
        List<SortUtils.OrderItem> items = SortUtils.resolve(
                query.getSortFields(), query.getSortOrder(), SORT_WHITELIST.keySet());
        if (items.isEmpty()) {
            return null;
        }
        return SORT_WHITELIST.get(items.get(0).getField());
    }

    /**
     * 排序方向，白名单解析后的安全常量。
     */
    private String resolveOrderByDirection(CustomerQueryDTO query) {
        if (query == null || query.getSortFields() == null || query.getSortFields().isEmpty()) {
            return null;
        }
        List<SortUtils.OrderItem> items = SortUtils.resolve(
                query.getSortFields(), query.getSortOrder(), SORT_WHITELIST.keySet());
        if (items.isEmpty()) {
            return null;
        }
        return items.get(0).isAsc() ? "asc" : "desc";
    }

    /**
     * 填充等级 / 来源 / 状态中文名。
     */
    private void applyDisplayNames(CustomerVO vo) {
        CustomerLevelEnum levelEnum = CustomerLevelEnum.fromCode(vo.getLevel());
        if (levelEnum != null) {
            vo.setLevelName(levelEnum.getLabel());
        }
        CustomerSourceEnum sourceEnum = CustomerSourceEnum.fromCode(vo.getSource());
        if (sourceEnum != null) {
            vo.setSourceName(sourceEnum.getLabel());
        }
        CustomerStatusEnum statusEnum = CustomerStatusEnum.fromCode(vo.getStatus());
        if (statusEnum != null) {
            vo.setStatusName(statusEnum.getLabel());
        }
    }

    /**
     * 列表脱敏：手机号与邮箱。
     */
    private void applyMask(CustomerVO vo) {
        vo.setPhone(MaskUtils.maskPhone(vo.getPhone()));
        vo.setEmail(MaskUtils.maskEmail(vo.getEmail()));
    }
}
