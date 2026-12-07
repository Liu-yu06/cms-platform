package com.cms.common;

import com.cms.common.enums.ArticleStatusEnum;
import com.cms.common.enums.CommentStatusEnum;
import com.cms.common.enums.CommonStatusEnum;
import com.cms.common.enums.AttachmentTypeEnum;
import com.cms.common.BusinessException;
import com.cms.common.utils.SortUtils;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * 排序白名单与枚举纯逻辑测试。
 *
 * @author cms-content
 */
public class SortWhitelistTest {

    /** 合法排序字段通过 */
    @Test
    public void sortResolveLegalField() {
        Set<String> white = new HashSet<>(Arrays.asList("createTime", "viewCount", "id"));
        List<SortUtils.OrderItem> items = SortUtils.resolve("createTime,viewCount", "asc", white);
        assertEquals(2, items.size());
        assertEquals("createTime", items.get(0).getField());
        assertTrue(items.get(0).isAsc());
        assertEquals("viewCount", items.get(1).getField());
        assertTrue(items.get(1).isAsc());
    }

    /** 非法排序字段被拒绝 */
    @Test(expected = BusinessException.class)
    public void sortResolveIllegalFieldRejected() {
        Set<String> white = new HashSet<>(Arrays.asList("createTime", "viewCount"));
        SortUtils.resolve("createTime; DROP TABLE", "desc", white);
    }

    /** 空排序返回空列表 */
    @Test
    public void sortResolveEmpty() {
        Set<String> white = new HashSet<>(Arrays.asList("createTime"));
        List<SortUtils.OrderItem> items = SortUtils.resolve(null, null, white);
        assertNotNull(items);
        assertTrue(items.isEmpty());
    }

    /** 非法排序方向抛出业务异常 */
    @Test
    public void sortResolveIllegalDirectionDefault() {
        Set<String> white = new HashSet<>(Arrays.asList("createTime"));
        try {
            SortUtils.resolve("createTime", "sideways", white);
            org.junit.Assert.fail("应抛出排序方向异常");
        } catch (BusinessException e) {
            assertNotNull(e.getMessage());
        }
    }

    /** ArticleStatusEnum 全量映射 */
    @Test
    public void articleStatusEnumMap() {
        assertNotNull(ArticleStatusEnum.fromCode(0));
        assertNotNull(ArticleStatusEnum.fromCode(1));
        assertNotNull(ArticleStatusEnum.fromCode(2));
        assertNotNull(ArticleStatusEnum.fromCode(3));
        assertNotNull(ArticleStatusEnum.fromCode(4));
        assertEquals("草稿", ArticleStatusEnum.DRAFT.getLabel());
        assertEquals("已发布", ArticleStatusEnum.PUBLISHED.getLabel());
        assertEquals("已下架", ArticleStatusEnum.OFFLINE.getLabel());
    }

    /** ArticleStatusEnum 非法 code 返回 null */
    @Test
    public void articleStatusEnumIllegal() {
        assertEquals(null, ArticleStatusEnum.fromCode(99));
        assertEquals(null, ArticleStatusEnum.fromCode(null));
    }

    /** CommentStatusEnum 映射 */
    @Test
    public void commentStatusEnumMap() {
        assertEquals("待审核", CommentStatusEnum.PENDING.getLabel());
        assertEquals("已通过", CommentStatusEnum.APPROVED.getLabel());
        assertEquals("已驳回", CommentStatusEnum.REJECTED.getLabel());
        assertNotNull(CommentStatusEnum.fromCode(0));
        assertNotNull(CommentStatusEnum.fromCode(1));
        assertNotNull(CommentStatusEnum.fromCode(2));
        assertEquals(null, CommentStatusEnum.fromCode(-1));
    }

    /** CommonStatusEnum 启停 */
    @Test
    public void commonStatusEnum() {
        assertEquals("启用", CommonStatusEnum.ENABLED.getLabel());
        assertEquals("停用", CommonStatusEnum.DISABLED.getLabel());
        assertEquals(1, CommonStatusEnum.ENABLED.getCode());
        assertEquals(0, CommonStatusEnum.DISABLED.getCode());
    }

    /** AttachmentTypeEnum 合法性判断 */
    @Test
    public void attachmentTypeEnum() {
        assertTrue(AttachmentTypeEnum.isValidCode(AttachmentTypeEnum.IMAGE.getCode()));
        assertTrue(AttachmentTypeEnum.isValidCode(AttachmentTypeEnum.DOCUMENT.getCode()));
        assertTrue(!AttachmentTypeEnum.isValidCode(999));
        assertNotNull(AttachmentTypeEnum.fromCode(AttachmentTypeEnum.IMAGE.getCode()));
    }
}
