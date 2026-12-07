package com.cms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.entity.ArticleHistory;
import com.cms.vo.ArticleHistoryVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 文章历史版本 Mapper。
 * <p>
 * 快照写入使用单条 INSERT ... SELECT：读取文章当前内容、计算下一版本号、
 * 写入快照在同一条语句内完成，避免“先查最大版本号再插入”的并发覆盖问题。
 *
 * @author cms-content
 */
public interface ArticleHistoryMapper extends BaseMapper<ArticleHistory> {

    /**
     * 为指定文章写入一条快照。
     *
     * @param articleId  文章 ID
     * @param editorId   操作人 ID
     * @param editorName 操作人姓名
     * @param changeType 版本产生方式
     * @return 影响行数，文章不存在或已删除时为 0
     */
    int insertSnapshot(@Param("articleId") Long articleId,
                       @Param("editorId") Long editorId,
                       @Param("editorName") String editorName,
                       @Param("changeType") String changeType);

    /**
     * 查询指定文章的全部版本概要（不含正文），按版本号倒序。
     *
     * @param articleId 文章 ID
     * @return 版本列表
     */
    List<ArticleHistoryVO> selectHistoryList(@Param("articleId") Long articleId);

    /**
     * 统计指定文章的版本数量。
     *
     * @param articleId 文章 ID
     * @return 版本数量
     */
    int countByArticleId(@Param("articleId") Long articleId);
}
