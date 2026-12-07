package com.cms.dto;

import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * 内容域 DTO getter/setter 往返测试。
 *
 * @author cms-content
 */
public class DtoRoundTripTest {

    /** ArticleCreateDTO 读写 */
    @Test
    public void articleCreateDto() {
        ArticleCreateDTO dto = new ArticleCreateDTO();
        dto.setTitle("标题");
        dto.setCategoryId(3L);
        dto.setSummary("摘要");
        dto.setContent("正文");
        dto.setCoverImage("/c.png");
        dto.setArticleType(1);
        dto.setSource("来源");
        dto.setSourceUrl("http://x");
        dto.setSortNo(1);
        dto.setIsRecommend(1);
        dto.setTagIds(Arrays.asList(1L, 2L));
        assertEquals("标题", dto.getTitle());
        assertEquals(Long.valueOf(3L), dto.getCategoryId());
        assertEquals("摘要", dto.getSummary());
        assertEquals("正文", dto.getContent());
        assertEquals("/c.png", dto.getCoverImage());
        assertEquals(Integer.valueOf(1), dto.getArticleType());
        assertEquals("来源", dto.getSource());
        assertEquals("http://x", dto.getSourceUrl());
        assertEquals(Integer.valueOf(1), dto.getSortNo());
        assertEquals(Integer.valueOf(1), dto.getIsRecommend());
        assertEquals(2, dto.getTagIds().size());
    }

    /** ArticleUpdateDTO 读写 */
    @Test
    public void articleUpdateDto() {
        ArticleUpdateDTO dto = new ArticleUpdateDTO();
        dto.setId(1L);
        dto.setTitle("新标题");
        dto.setCategoryId(5L);
        dto.setIsRecommend(0);
        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("新标题", dto.getTitle());
        assertEquals(Long.valueOf(5L), dto.getCategoryId());
        assertEquals(Integer.valueOf(0), dto.getIsRecommend());
    }

    /** ArticleQueryDTO 读写 */
    @Test
    public void articleQueryDto() {
        ArticleQueryDTO dto = new ArticleQueryDTO();
        dto.setPageNum(2L);
        dto.setPageSize(20L);
        dto.setTitle("Spring");
        dto.setAuthorName("李文编");
        dto.setCategoryId(3L);
        dto.setStatus(1);
        dto.setTagId(2L);
        dto.setBeginTime("2026-01-01 00:00:00");
        dto.setEndTime("2026-12-31 23:59:59");
        dto.setIsTop(1);
        dto.setIsRecommend(1);
        dto.setSortFields("createTime");
        dto.setSortOrder("desc");
        assertEquals(Long.valueOf(2L), dto.getPageNum());
        assertEquals(Long.valueOf(20L), dto.getPageSize());
        assertEquals("Spring", dto.getTitle());
        assertEquals("李文编", dto.getAuthorName());
        assertEquals(Long.valueOf(3L), dto.getCategoryId());
        assertEquals(Integer.valueOf(1), dto.getStatus());
        assertEquals(Long.valueOf(2L), dto.getTagId());
        assertEquals("2026-01-01 00:00:00", dto.getBeginTime());
        assertEquals("2026-12-31 23:59:59", dto.getEndTime());
        assertEquals(Integer.valueOf(1), dto.getIsTop());
        assertEquals(Integer.valueOf(1), dto.getIsRecommend());
        assertEquals("createTime", dto.getSortFields());
        assertEquals("desc", dto.getSortOrder());
    }

    /** ArticleAuditDTO 读写 */
    @Test
    public void articleAuditDto() {
        ArticleAuditDTO dto = new ArticleAuditDTO();
        dto.setAuditResult(3);
        dto.setOpinion("请补充示例");
        assertEquals(Integer.valueOf(3), dto.getAuditResult());
        assertEquals("请补充示例", dto.getOpinion());
    }

    /** ArticleBatchDTO 读写 */
    @Test
    public void articleBatchDto() {
        ArticleBatchDTO dto = new ArticleBatchDTO();
        dto.setIds(Arrays.asList(1L, 2L, 3L));
        assertEquals(3, dto.getIds().size());
    }

    /** CategoryCreateDTO 读写 */
    @Test
    public void categoryCreateDto() {
        CategoryCreateDTO dto = new CategoryCreateDTO();
        dto.setCategoryName("后端开发");
        dto.setParentId(1L);
        dto.setCategoryCode("backend");
        dto.setSortNo(2);
        dto.setIcon("server");
        dto.setDescription("后端");
        assertEquals("后端开发", dto.getCategoryName());
        assertEquals(Long.valueOf(1L), dto.getParentId());
        assertEquals("backend", dto.getCategoryCode());
        assertEquals(Integer.valueOf(2), dto.getSortNo());
        assertEquals("server", dto.getIcon());
        assertEquals("后端", dto.getDescription());
    }

    /** CategoryUpdateDTO 读写 */
    @Test
    public void categoryUpdateDto() {
        CategoryUpdateDTO dto = new CategoryUpdateDTO();
        dto.setId(2L);
        dto.setCategoryName("前端开发");
        dto.setParentId(0L);
        assertEquals(Long.valueOf(2L), dto.getId());
        assertEquals("前端开发", dto.getCategoryName());
        assertEquals(Long.valueOf(0L), dto.getParentId());
    }

    /** CategoryQueryDTO 读写 */
    @Test
    public void categoryQueryDto() {
        CategoryQueryDTO dto = new CategoryQueryDTO();
        dto.setCategoryName("技术");
        dto.setCategoryCode("tech");
        dto.setStatus(1);
        dto.setParentId(0L);
        assertEquals("技术", dto.getCategoryName());
        assertEquals("tech", dto.getCategoryCode());
        assertEquals(Integer.valueOf(1), dto.getStatus());
        assertEquals(Long.valueOf(0L), dto.getParentId());
    }

    /** TagCreateDTO 读写 */
    @Test
    public void tagCreateDto() {
        TagCreateDTO dto = new TagCreateDTO();
        dto.setTagName("Java");
        dto.setTagColor("#e76f00");
        dto.setRemark("后端");
        assertEquals("Java", dto.getTagName());
        assertEquals("#e76f00", dto.getTagColor());
        assertEquals("后端", dto.getRemark());
    }

    /** TagUpdateDTO 读写 */
    @Test
    public void tagUpdateDto() {
        TagUpdateDTO dto = new TagUpdateDTO();
        dto.setId(1L);
        dto.setTagName("Spring");
        assertEquals(Long.valueOf(1L), dto.getId());
        assertEquals("Spring", dto.getTagName());
    }

    /** TagQueryDTO 读写 */
    @Test
    public void tagQueryDto() {
        TagQueryDTO dto = new TagQueryDTO();
        dto.setPageNum(1L);
        dto.setTagName("MyBatis");
        dto.setSortFields("createTime");
        dto.setSortOrder("asc");
        assertEquals(Long.valueOf(1L), dto.getPageNum());
        assertEquals("MyBatis", dto.getTagName());
        assertEquals("createTime", dto.getSortFields());
        assertEquals("asc", dto.getSortOrder());
    }

    /** CommentCreateDTO 读写 */
    @Test
    public void commentCreateDto() {
        CommentCreateDTO dto = new CommentCreateDTO();
        dto.setArticleId(1L);
        dto.setParentId(2L);
        dto.setReplyToUserId(5L);
        dto.setContent("写得很好");
        assertEquals(Long.valueOf(1L), dto.getArticleId());
        assertEquals(Long.valueOf(2L), dto.getParentId());
        assertEquals(Long.valueOf(5L), dto.getReplyToUserId());
        assertEquals("写得很好", dto.getContent());
    }

    /** CommentQueryDTO 读写 */
    @Test
    public void commentQueryDto() {
        CommentQueryDTO dto = new CommentQueryDTO();
        dto.setArticleId(1L);
        dto.setNickname("赵普通");
        dto.setStatus(0);
        dto.setContent("清楚");
        assertEquals(Long.valueOf(1L), dto.getArticleId());
        assertEquals("赵普通", dto.getNickname());
        assertEquals(Integer.valueOf(0), dto.getStatus());
        assertEquals("清楚", dto.getContent());
    }

    /** CommentAuditDTO 读写 */
    @Test
    public void commentAuditDto() {
        CommentAuditDTO dto = new CommentAuditDTO();
        dto.setAuditResult(1);
        assertEquals(Integer.valueOf(1), dto.getAuditResult());
    }

    /** AttachmentQueryDTO 读写 */
    @Test
    public void attachmentQueryDto() {
        AttachmentQueryDTO dto = new AttachmentQueryDTO();
        dto.setArticleId(1L);
        dto.setFileName("demo");
        dto.setFileType(5);
        dto.setUploadUserId(2L);
        dto.setSortFields("createTime");
        dto.setSortOrder("desc");
        assertEquals(Long.valueOf(1L), dto.getArticleId());
        assertEquals("demo", dto.getFileName());
        assertEquals(Integer.valueOf(5), dto.getFileType());
        assertEquals(Long.valueOf(2L), dto.getUploadUserId());
        assertEquals("createTime", dto.getSortFields());
        assertEquals("desc", dto.getSortOrder());
    }

    /** DTO 序列化默认值检查 */
    @Test
    public void dtoDefaults() {
        ArticleCreateDTO dto = new ArticleCreateDTO();
        assertNull(dto.getTagIds());
        assertTrue(new ArticleBatchDTO().getIds() == null);
    }
}
