package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cms.dto.AttachmentQueryDTO;
import com.cms.entity.Attachment;
import com.cms.vo.AttachmentVO;
import org.apache.ibatis.annotations.Param;

/**
 * 附件 Mapper。
 *
 * @author cms-content
 */
public interface AttachmentMapper extends BaseMapper<Attachment> {

    /**
     * 分页查询附件列表。
     *
     * @param page       MP 分页对象
     * @param query      查询条件
     * @param orderBySql 白名单校验后的排序片段
     * @return 分页结果
     */
    IPage<AttachmentVO> selectAttachmentPage(IPage<AttachmentVO> page,
                                              @Param("query") AttachmentQueryDTO query,
                                              @Param("orderBySql") String orderBySql);

    /**
     * 按主键查询附件详情，附带上传人姓名与所属文章标题。
     *
     * @param id 附件 ID
     * @return 附件 VO，不存在或已删除时返回 null
     */
    AttachmentVO selectAttachmentDetail(@Param("id") Long id);

    /**
     * 附件下载次数原子自增。
     *
     * @param id 附件 ID
     * @return 影响行数
     */
    int incrementDownloadCount(@Param("id") Long id);
}
