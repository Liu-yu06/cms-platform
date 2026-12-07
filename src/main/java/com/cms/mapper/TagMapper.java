package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.Tag;
import org.apache.ibatis.annotations.Param;

/**
 * 标签 Mapper。
 *
 * @author cms-content
 */
public interface TagMapper extends BaseMapper<Tag> {

    /**
     * 按标签名称统计数量（排除指定 ID 后用于唯一性校验）。
     *
     * @param tagName  标签名称
     * @param excludeId 需排除的标签 ID（更新时排除自身），可为 null
     * @return 重名数量
     */
    Long countByNameExcludeId(@Param("tagName") String tagName,
                              @Param("excludeId") Long excludeId);

    /**
     * 刷新标签的关联文章数冗余字段。
     *
     * @param tagId       标签 ID
     * @param articleCount 实际关联文章数
     * @return 影响行数
     */
    int updateArticleCount(@Param("tagId") Long tagId, @Param("articleCount") int articleCount);
}
