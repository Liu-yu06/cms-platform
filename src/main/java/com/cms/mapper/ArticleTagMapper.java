package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.ArticleTag;
import com.cms.vo.TagVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章标签关联 Mapper。
 *
 * @author cms-content
 */
public interface ArticleTagMapper extends BaseMapper<ArticleTag> {

    /**
     * 查询某篇文章绑定的全部标签。
     *
     * @param articleId 文章 ID
     * @return 标签列表
     */
    List<TagVO> selectTagsByArticleId(@Param("articleId") Long articleId);

    /**
     * 查询某篇文章绑定的标签 ID 列表。
     *
     * @param articleId 文章 ID
     * @return 标签 ID 列表
     */
    List<Long> selectTagIdsByArticleId(@Param("articleId") Long articleId);

    /**
     * 删除某篇文章的全部标签关联。
     *
     * @param articleId 文章 ID
     * @return 影响行数
     */
    int deleteByArticleId(@Param("articleId") Long articleId);

    /**
     * 统计某标签被多少文章引用。
     *
     * @param tagId 标签 ID
     * @return 引用次数
     */
    Long countArticleRefByTagId(@Param("tagId") Long tagId);
}
