package com.cms.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.UserContext;
import com.cms.common.enums.ContactTypeEnum;
import com.cms.common.utils.MaskUtils;
import com.cms.common.utils.PageUtils;
import com.cms.dto.ContactRecordCreateDTO;
import com.cms.dto.ContactRecordQueryDTO;
import com.cms.dto.CustomerBatchDTO;
import com.cms.entity.ContactRecord;
import com.cms.entity.Customer;
import com.cms.mapper.ContactRecordMapper;
import com.cms.mapper.CustomerMapper;
import com.cms.service.ContactRecordService;
import com.cms.vo.ContactRecordDetailVO;
import com.cms.vo.ContactRecordVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 客户跟进记录服务实现。
 * <p>
 * 核心规则：新增跟进记录必须校验客户存在；若本次记录指定了下次联系时间，
 * 同步回写客户主表 next_contact_time，支撑「待跟进看板」。
 *
 * @author cms-customer-domain
 */
@Service
public class ContactRecordServiceImpl extends ServiceImpl<ContactRecordMapper, ContactRecord>
        implements ContactRecordService {

    private final CustomerMapper customerMapper;

    public ContactRecordServiceImpl(CustomerMapper customerMapper) {
        this.customerMapper = customerMapper;
    }

    @Override
    public PageResult<ContactRecordVO> pageRecords(ContactRecordQueryDTO query) {
        Page<ContactRecordVO> page = buildPage(query);
        baseMapper.selectRecordPage(page, query);
        List<ContactRecordVO> records = page.getRecords();
        for (ContactRecordVO vo : records) {
            applyDisplayNames(vo);
            vo.setContactPhone(MaskUtils.maskPhone(vo.getContactPhone()));
            vo.setContent(truncateSummary(vo.getContent()));
        }
        return PageResult.of(page, records);
    }

    @Override
    public ContactRecordDetailVO getRecordDetail(Long id) {
        ContactRecord record = requireRecord(id);
        ContactRecordDetailVO vo = new ContactRecordDetailVO();
        BeanUtils.copyProperties(record, vo);
        ContactTypeEnum typeEnum = ContactTypeEnum.fromCode(record.getContactType());
        vo.setContactTypeName(typeEnum == null ? null : typeEnum.getLabel());
        // 客户状态中文名
        Customer customer = customerMapper.selectById(record.getCustomerId());
        if (customer != null) {
            vo.setCustomerName(customer.getCustomerName());
            vo.setCustomerCode(customer.getCustomerCode());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRecord(ContactRecordCreateDTO dto) {
        // 校验客户存在
        Customer customer = customerMapper.selectById(dto.getCustomerId());
        if (customer == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "跟进客户不存在或已删除");
        }
        // 流失客户不允许新增跟进记录
        if (customer.getStatus() != null
                && customer.getStatus() == com.cms.common.enums.CustomerStatusEnum.LOST.getCode()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "客户已流失，不允许新增跟进记录");
        }
        // 跟进时间不允许晚于当前时间
        if (dto.getContactTime() != null && dto.getContactTime().after(new Date())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "跟进时间不能晚于当前时间");
        }
        if (!ContactTypeEnum.isValidCode(dto.getContactType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "跟进方式取值非法：" + dto.getContactType());
        }
        if (dto.getResultStatus() != null
                && (dto.getResultStatus() < 1 || dto.getResultStatus() > 3)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "跟进结果取值非法：" + dto.getResultStatus());
        }
        ContactRecord record = new ContactRecord();
        BeanUtils.copyProperties(dto, record);
        // 跟进人默认取当前登录用户
        record.setContactUserId(UserContext.getUserId());
        if (record.getResultStatus() == null) {
            record.setResultStatus(3);
        }
        save(record);
        // 回写客户下次联系时间
        if (dto.getNextContactTime() != null) {
            Customer update = new Customer();
            update.setId(customer.getId());
            update.setNextContactTime(dto.getNextContactTime());
            customerMapper.updateById(update);
        }
        return record.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long id) {
        requireRecord(id);
        removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchDeleteRecords(CustomerBatchDTO dto) {
        if (dto.getIds() == null || dto.getIds().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "批量删除的记录 ID 列表不能为空");
        }
        boolean ok = removeByIds(dto.getIds());
        return ok ? dto.getIds().size() : 0;
    }

    @Override
    public List<ContactRecordVO> listByCustomerId(Long customerId) {
        if (customerId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "客户 ID 不能为空");
        }
        List<ContactRecordVO> records = baseMapper.selectByCustomerId(customerId);
        for (ContactRecordVO vo : records) {
            applyDisplayNames(vo);
            vo.setContactPhone(MaskUtils.maskPhone(vo.getContactPhone()));
            vo.setContent(truncateSummary(vo.getContent()));
        }
        return records;
    }

    @Override
    public Page<ContactRecordVO> buildPage(ContactRecordQueryDTO query) {
        return PageUtils.buildPage(query == null ? null : query.getPageNum(),
                query == null ? null : query.getPageSize());
    }

    // ==================== 内部辅助方法 ====================

    /**
     * 列表场景对长文本做摘要截断，超过 60 字符补省略号。
     */
    static String truncateSummary(String content) {
        if (content == null || content.length() <= 60) {
            return content;
        }
        return content.substring(0, 60) + "...";
    }

    /**
     * 加载跟进记录，不存在抛业务异常。
     */
    private ContactRecord requireRecord(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "跟进记录 ID 不能为空");
        }
        ContactRecord record = getById(id);
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "跟进记录不存在或已删除");
        }
        return record;
    }

    /**
     * 填充跟进方式与结果中文名。
     */
    private void applyDisplayNames(ContactRecordVO vo) {
        ContactTypeEnum typeEnum = ContactTypeEnum.fromCode(vo.getContactType());
        vo.setContactTypeName(typeEnum == null ? null : typeEnum.getLabel());
        Integer result = vo.getResultStatus();
        if (result == null) {
            vo.setResultStatusName(null);
        } else if (result == 1) {
            vo.setResultStatusName("有效");
        } else if (result == 2) {
            vo.setResultStatusName("无效");
        } else if (result == 3) {
            vo.setResultStatusName("待跟进");
        } else {
            vo.setResultStatusName("未知");
        }
    }
}
