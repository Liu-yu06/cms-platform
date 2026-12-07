package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cms.dto.OperationLogQueryDTO;
import com.cms.entity.OperationLog;
import com.cms.vo.OperationLogVO;
import org.apache.ibatis.annotations.Param;

/**
 * 系统操作日志 Mapper。
 * <p>
 * 基础插入能力供操作日志切面使用；
 * 客户运维域在此扩展条件分页查询能力，对应 XML 见 mapper/OperationLogMapper.xml。
 *
 * @author cms-team
 */
public interface OperationLogMapper extends BaseMapper<OperationLog> {

    /**
     * 操作日志条件分页查询。
     *
     * @param page  MP 分页对象
     * @param query 查询条件
     * @return 当前页日志列表
     */
    IPage<OperationLogVO> selectLogPage(IPage<OperationLogVO> page,
                                        @Param("query") OperationLogQueryDTO query);
}
