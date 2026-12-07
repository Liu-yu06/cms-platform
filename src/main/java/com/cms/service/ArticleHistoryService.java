package com.cms.service;

import com.cms.entity.ArticleHistory;
import com.cms.vo.ArticleHistoryVO;

import java.util.List;

/**
 * 文章历史版本服务。
 * <p>
 * 与文章主表解耦：快照由切面在文章修改成功后自动写入，
 * 业务代码无需感知版本管理细节。
 *
 * @author cms-content
 */
public interface ArticleHistoryService {

    /**
     * 查询指定文章的全部历史版本（不含正文）。
     *
     * @param articleId 文章 ID
     * @return 版本列表，按版本号倒序
     */
    List<ArticleHistoryVO> listHistory(Long articleId);

    /**
     * 为文章当前内容写入一条快照，由切面在修改成功后调用。
     *
     * @param articleId 文章 ID
     */
    void snapshotArticle(Long articleId);

    /**
     * 查看某个历史版本的完整内容，用于回滚前预览。
     *
     * @param articleId 文章 ID，用于校验版本归属
     * @param historyId 版本 ID
     * @return 历史版本实体
     */
    ArticleHistory getHistory(Long articleId, Long historyId);

    /**
     * 将文章回滚到指定历史版本。
     * <p>
     * 回滚前先把文章当前内容存为一条新快照，因此回滚操作本身可以再次被回滚。
     *
     * @param articleId 文章 ID
     * @param historyId 目标版本 ID
     * @return 回滚后生成的新快照版本号
     */
    Integer rollbackArticle(Long articleId, Long historyId);
}
