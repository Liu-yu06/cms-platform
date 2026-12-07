package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cms.dto.ContactRecordQueryDTO;
import com.cms.entity.ContactRecord;
import com.cms.vo.ContactRecordVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 客户跟进记录 Mapper。
 * <p>
 * XML 扩展：条件分页（JOIN cms_customer 带出客户名称、
 * JOIN sys_user 带出跟进人姓名）、按客户聚合查询。
 *
 * @author cms-customer-domain
 */
public interface ContactRecordMapper extends BaseMapper<ContactRecord> {

    /**
     * 跟进记录多条件分页查询。
     *
     * @param page  MP 分页对象
     * @param query 查询条件
     * @return 当前页记录列表
     */
    IPage<ContactRecordVO> selectRecordPage(IPage<ContactRecordVO> page,
                                            @Param("query") ContactRecordQueryDTO query);

    /**
     * 按客户 ID 聚合查询跟进记录（跟进时间倒序）。
     *
     * @param customerId 客户 ID
     * @return 该客户的全部跟进记录
     */
    List<ContactRecordVO> selectByCustomerId(@Param("customerId") Long customerId);

    /**
     * 统计某客户的跟进记录条数。
     *
     * @param customerId 客户 ID
     * @return 记录条数
     */
    Long countByCustomerId(@Param("customerId") Long customerId);

    /**
     * 按 ID 查询跟进记录详情（JOIN cms_customer 带出客户名称）。
     *
     * @param id 记录 ID
     * @return 详情 VO
     */
    com.cms.vo.ContactRecordDetailVO selectDetailById(@Param("id") Long id);
}
