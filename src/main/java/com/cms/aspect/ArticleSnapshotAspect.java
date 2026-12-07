package com.cms.aspect;

import com.cms.dto.ArticleUpdateDTO;
import com.cms.service.ArticleHistoryService;
import org.apache.log4j.Logger;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * 文章版本快照切面。
 * <p>
 * 在 {@code ArticleService.updateArticle} 正常返回后，为文章写入一条版本快照。
 * 优先级设为 100，位于声明式事务切面之外，因此快照动作发生在修改事务提交之后，
 * 不会延长业务事务，也不会在业务回滚时留下无效版本。
 * 快照写入属于旁路动作，失败只记录日志，不影响已经保存成功的修改。
 *
 * @author cms-content
 */
@Aspect
@Component
@Order(100)
public class ArticleSnapshotAspect {

    private static final Logger LOGGER = Logger.getLogger(ArticleSnapshotAspect.class);

    private final ArticleHistoryService articleHistoryService;

    public ArticleSnapshotAspect(ArticleHistoryService articleHistoryService) {
        this.articleHistoryService = articleHistoryService;
    }

    /**
     * 文章修改成功后自动存档。
     *
     * @param joinPoint 连接点，用于异常时输出方法签名
     * @param dto       修改入参，携带文章 ID
     */
    @AfterReturning("execution(* com.cms.service.ArticleService.updateArticle(..)) && args(dto)")
    public void snapshotAfterUpdate(JoinPoint joinPoint, ArticleUpdateDTO dto) {
        try {
            articleHistoryService.snapshotArticle(dto.getId());
        } catch (Exception e) {
            LOGGER.error("文章修改成功但版本快照写入失败：" + joinPoint.getSignature().toShortString()
                    + "，articleId=" + dto.getId() + "，原因=" + e.getMessage(), e);
        }
    }
}
