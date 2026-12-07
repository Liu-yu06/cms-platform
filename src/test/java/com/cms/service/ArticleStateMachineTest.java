package com.cms.service;

import com.cms.common.BusinessException;
import com.cms.common.enums.ArticleStatusEnum;
import com.cms.service.impl.ArticleServiceImpl;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * 文章状态机纯逻辑单元测试。
 * <p>
 * 不依赖 Spring 容器与数据库，直接校验 ArticleServiceImpl 暴露的
 * 状态迁移静态规则：提交、审核、下架、批量发布/下架的合法与非法分支。
 *
 * @author cms-content
 */
public class ArticleStateMachineTest {

    private static final int DRAFT = ArticleStatusEnum.DRAFT.getCode();
    private static final int PENDING = ArticleStatusEnum.PENDING_AUDIT.getCode();
    private static final int PUBLISHED = ArticleStatusEnum.PUBLISHED.getCode();
    private static final int REJECTED = ArticleStatusEnum.AUDIT_REJECTED.getCode();
    private static final int OFFLINE = ArticleStatusEnum.OFFLINE.getCode();

    /** 草稿可以提交审核 */
    @Test
    public void submit_fromDraft_shouldPass() {
        ArticleServiceImpl.checkSubmitable(DRAFT);
    }

    /** 已驳回可以重新提交 */
    @Test
    public void submit_fromRejected_shouldPass() {
        ArticleServiceImpl.checkSubmitable(REJECTED);
    }

    /** 已下架可以重新提交 */
    @Test
    public void submit_fromOffline_shouldPass() {
        ArticleServiceImpl.checkSubmitable(OFFLINE);
    }

    /** 待审核文章重复提交应拒绝 */
    @Test
    public void submit_fromPending_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkSubmitable(PENDING));
    }

    /** 已发布文章不能直接提交审核 */
    @Test
    public void submit_fromPublished_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkSubmitable(PUBLISHED));
    }

    /** 状态为 null 时应抛参数异常 */
    @Test
    public void submit_nullStatus_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkSubmitable(null));
    }

    /** 待审核文章可以被审核 */
    @Test
    public void audit_fromPending_shouldPass() {
        ArticleServiceImpl.checkAuditable(PENDING);
    }

    /** 草稿文章不能被审核 */
    @Test
    public void audit_fromDraft_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkAuditable(DRAFT));
    }

    /** 已发布文章不能重复审核 */
    @Test
    public void audit_fromPublished_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkAuditable(PUBLISHED));
    }

    /** 已下架文章不能被审核 */
    @Test
    public void audit_fromOffline_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkAuditable(OFFLINE));
    }

    /** 驳回必须填写审核意见 */
    @Test
    public void reject_withoutOpinion_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkRejectOpinion(REJECTED, "  "));
    }

    /** 驳回带意见则通过 */
    @Test
    public void reject_withOpinion_shouldPass() {
        ArticleServiceImpl.checkRejectOpinion(REJECTED, "内容需补充示例");
    }

    /** 审核通过时意见非必填 */
    @Test
    public void pass_withoutOpinion_shouldPass() {
        ArticleServiceImpl.checkRejectOpinion(PUBLISHED, null);
    }

    /** 仅已发布可以下架 */
    @Test
    public void offline_fromPublished_shouldPass() {
        ArticleServiceImpl.checkOfflineable(PUBLISHED);
    }

    /** 草稿不能下架 */
    @Test
    public void offline_fromDraft_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkOfflineable(DRAFT));
    }

    /** 待审核不能下架 */
    @Test
    public void offline_fromPending_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkOfflineable(PENDING));
    }

    /** 批量发布允许待审核 */
    @Test
    public void batchPublish_fromPending_shouldPass() {
        ArticleServiceImpl.checkBatchPublishable(PENDING);
    }

    /** 批量发布允许已下架 */
    @Test
    public void batchPublish_fromOffline_shouldPass() {
        ArticleServiceImpl.checkBatchPublishable(OFFLINE);
    }

    /** 批量发布不允许草稿 */
    @Test
    public void batchPublish_fromDraft_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkBatchPublishable(DRAFT));
    }

    /** 批量发布不允许已发布 */
    @Test
    public void batchPublish_fromPublished_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkBatchPublishable(PUBLISHED));
    }

    /** 批量下架仅允许已发布 */
    @Test
    public void batchOffline_fromPublished_shouldPass() {
        ArticleServiceImpl.checkBatchOfflineable(PUBLISHED);
    }

    /** 批量下架不允许待审核 */
    @Test
    public void batchOffline_fromPending_shouldThrow() {
        assertBusinessException(() -> ArticleServiceImpl.checkBatchOfflineable(PENDING));
    }

    /** 编辑仅限草稿与已驳回 */
    @Test
    public void editableStatus_check() {
        assertEquals(true, ArticleServiceImpl.isEditable(DRAFT));
        assertEquals(true, ArticleServiceImpl.isEditable(REJECTED));
        assertEquals(false, ArticleServiceImpl.isEditable(PUBLISHED));
        assertEquals(false, ArticleServiceImpl.isEditable(PENDING));
        assertEquals(false, ArticleServiceImpl.isEditable(OFFLINE));
        assertEquals(false, ArticleServiceImpl.isEditable(null));
    }

    /**
     * 断言执行体抛出 BusinessException。
     */
    private void assertBusinessException(Runnable runnable) {
        try {
            runnable.run();
            fail("应当抛出 BusinessException 但未抛出");
        } catch (BusinessException e) {
            // 预期异常
        }
    }
}
