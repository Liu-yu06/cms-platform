package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.TagCreateDTO;
import com.cms.dto.TagQueryDTO;
import com.cms.dto.TagUpdateDTO;
import com.cms.entity.Tag;
import com.cms.vo.TagVO;

import java.util.List;

/**
 * 标签服务接口。
 *
 * @author cms-content
 */
public interface TagService extends IService<Tag> {

    /**
     * 分页查询标签。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<TagVO> pageTags(TagQueryDTO query);

    /**
     * 查询全部标签（下拉用）。
     *
     * @return 标签列表
     */
    List<TagVO> listAll();

    /**
     * 新增标签，重名拒绝。
     *
     * @param dto 新增入参
     * @return 新标签 ID
     */
    Long createTag(TagCreateDTO dto);

    /**
     * 修改标签。
     *
     * @param dto 修改入参
     */
    void updateTag(TagUpdateDTO dto);

    /**
     * 删除标签并清理文章关联。
     *
     * @param id 标签 ID
     */
    void deleteTag(Long id);

    /**
     * 批量删除标签。
     *
     * @param ids 标签 ID 列表
     */
    void deleteTags(List<Long> ids);
}
