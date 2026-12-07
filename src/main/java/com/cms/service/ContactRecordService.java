package com.cms.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.ContactRecordCreateDTO;
import com.cms.dto.ContactRecordQueryDTO;
import com.cms.dto.CustomerBatchDTO;
import com.cms.entity.ContactRecord;
import com.cms.vo.ContactRecordDetailVO;
import com.cms.vo.ContactRecordVO;

import java.util.List;

/**
 * 客户跟进记录服务接口。
 *
 * @author cms-customer-domain
 */
public interface ContactRecordService extends IService<ContactRecord> {

    /**
     * 跟进记录条件分页。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<ContactRecordVO> pageRecords(ContactRecordQueryDTO query);

    /**
     * 跟进记录详情。
     *
     * @param id 记录 ID
     * @return 详情
     */
    ContactRecordDetailVO getRecordDetail(Long id);

    /**
     * 新增跟进记录：校验客户存在，并回写客户下次联系时间。
     *
     * @param dto 新增入参
     * @return 新记录 ID
     */
    Long createRecord(ContactRecordCreateDTO dto);

    /**
     * 单条逻辑删除。
     *
     * @param id 记录 ID
     */
    void deleteRecord(Long id);

    /**
     * 批量逻辑删除。
     *
     * @param dto 批量入参
     * @return 删除条数
     */
    int batchDeleteRecords(CustomerBatchDTO dto);

    /**
     * 按客户聚合查询跟进记录。
     *
     * @param customerId 客户 ID
     * @return 跟进记录列表
     */
    List<ContactRecordVO> listByCustomerId(Long customerId);

    /**
     * 构建 MP 分页对象。
     *
     * @param query 查询条件
     * @return 分页对象
     */
    Page<ContactRecordVO> buildPage(ContactRecordQueryDTO query);
}
