package com.cms.entity;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

/**
 * 内容域实体 getter/setter 往返测试。
 * <p>
 * 不依赖容器，验证 6 个实体业务字段的读写与继承字段不被遮蔽。
 *
 * @author cms-content
 */
public class EntityRoundTripTest {

    /** Category 业务字段读写 */
    @Test
    public void categoryFields() {
        Category category = new Category();
        category.setCategoryName("技术学院");
        category.setParentId(0L);
        category.setCategoryCode("tech");
        category.setSortNo(1);
        category.setIcon("code");
        category.setDescription("描述");
        category.setArticleCount(7);
        assertEquals("技术学院", category.getCategoryName());
        assertEquals(Long.valueOf(0L), category.getParentId());
        assertEquals("tech", category.getCategoryCode());
        assertEquals(Integer.valueOf(1), category.getSortNo());
        assertEquals("code", category.getIcon());
        assertEquals("描述", category.getDescription());
        assertEquals(Integer.valueOf(7), category.getArticleCount());
    }

    /** Category 继承字段（基类 id/status）读写 */
    @Test
    public void categoryInheritedFields() {
        Category category = new Category();
        category.setId(1L);
        category.setStatus(1);
        category.setDeleted(0);
        assertEquals(Long.valueOf(1L), category.getId());
        assertEquals(Integer.valueOf(1), category.getStatus());
        assertEquals(Integer.valueOf(0), category.getDeleted());
    }

    /** Article 全部业务字段读写 */
    @Test
    public void articleFields() {
        Article article = new Article();
        article.setTitle("标题");
        article.setCategoryId(3L);
        article.setAuthorId(2L);
        article.setAuthorName("李文编");
        article.setSummary("摘要");
        article.setContent("正文");
        article.setCoverImage("/cover.png");
        article.setArticleType(1);
        article.setSource("转载");
        article.setSourceUrl("http://x.com");
        article.setViewCount(100);
        article.setLikeCount(10);
        article.setCommentCount(3);
        article.setFavoriteCount(5);
        article.setSortNo(2);
        article.setIsTop(1);
        article.setIsRecommend(0);
        article.setAuditUserId(3L);
        Date now = new Date();
        article.setAuditTime(now);
        article.setAuditOpinion("通过");
        article.setPublishTime(now);
        article.setOffTime(now);
        assertEquals("标题", article.getTitle());
        assertEquals(Long.valueOf(3L), article.getCategoryId());
        assertEquals(Long.valueOf(2L), article.getAuthorId());
        assertEquals("李文编", article.getAuthorName());
        assertEquals("摘要", article.getSummary());
        assertEquals("正文", article.getContent());
        assertEquals("/cover.png", article.getCoverImage());
        assertEquals(Integer.valueOf(1), article.getArticleType());
        assertEquals("转载", article.getSource());
        assertEquals("http://x.com", article.getSourceUrl());
        assertEquals(Integer.valueOf(100), article.getViewCount());
        assertEquals(Integer.valueOf(10), article.getLikeCount());
        assertEquals(Integer.valueOf(3), article.getCommentCount());
        assertEquals(Integer.valueOf(5), article.getFavoriteCount());
        assertEquals(Integer.valueOf(2), article.getSortNo());
        assertEquals(Integer.valueOf(1), article.getIsTop());
        assertEquals(Integer.valueOf(0), article.getIsRecommend());
        assertEquals(Long.valueOf(3L), article.getAuditUserId());
        assertEquals(now, article.getAuditTime());
        assertEquals("通过", article.getAuditOpinion());
        assertEquals(now, article.getPublishTime());
        assertEquals(now, article.getOffTime());
    }

    /** Article 状态字段默认可写 */
    @Test
    public void articleStatusField() {
        Article article = new Article();
        article.setStatus(0);
        assertEquals(Integer.valueOf(0), article.getStatus());
    }

    /** Tag 字段读写 */
    @Test
    public void tagFields() {
        Tag tag = new Tag();
        tag.setTagName("Java");
        tag.setTagColor("#e76f00");
        tag.setArticleCount(4);
        tag.setRemark("后端");
        assertEquals("Java", tag.getTagName());
        assertEquals("#e76f00", tag.getTagColor());
        assertEquals(Integer.valueOf(4), tag.getArticleCount());
        assertEquals("后端", tag.getRemark());
    }

    /** ArticleTag 关联字段读写，status 被遮蔽为 null 且不参与映射 */
    @Test
    public void articleTagFields() {
        ArticleTag relation = new ArticleTag();
        relation.setArticleId(1L);
        relation.setTagId(2L);
        assertEquals(Long.valueOf(1L), relation.getArticleId());
        assertEquals(Long.valueOf(2L), relation.getTagId());
        assertNull(relation.getStatus());
        relation.setStatus(0);
        assertEquals(Integer.valueOf(0), relation.getStatus());
    }

    /** Comment 字段读写 */
    @Test
    public void commentFields() {
        Comment comment = new Comment();
        comment.setArticleId(1L);
        comment.setUserId(5L);
        comment.setParentId(0L);
        comment.setReplyToUserId(2L);
        comment.setNickname("赵普通");
        comment.setContent("评论内容");
        comment.setLikeCount(3);
        assertEquals(Long.valueOf(1L), comment.getArticleId());
        assertEquals(Long.valueOf(5L), comment.getUserId());
        assertEquals(Long.valueOf(0L), comment.getParentId());
        assertEquals(Long.valueOf(2L), comment.getReplyToUserId());
        assertEquals("赵普通", comment.getNickname());
        assertEquals("评论内容", comment.getContent());
        assertEquals(Integer.valueOf(3), comment.getLikeCount());
    }

    /** Attachment 字段读写，status 被遮蔽 */
    @Test
    public void attachmentFields() {
        Attachment attachment = new Attachment();
        attachment.setArticleId(1L);
        attachment.setFileName("demo.zip");
        attachment.setFilePath("/data/upload/");
        attachment.setFileUrl("/static/files/demo.zip");
        attachment.setFileSize(245760L);
        attachment.setFileType(5);
        attachment.setFileExt("zip");
        attachment.setMimeType("application/zip");
        attachment.setDownloadCount(36);
        attachment.setUploadUserId(2L);
        assertEquals(Long.valueOf(1L), attachment.getArticleId());
        assertEquals("demo.zip", attachment.getFileName());
        assertEquals("/data/upload/", attachment.getFilePath());
        assertEquals("/static/files/demo.zip", attachment.getFileUrl());
        assertEquals(Long.valueOf(245760L), attachment.getFileSize());
        assertEquals(Integer.valueOf(5), attachment.getFileType());
        assertEquals("zip", attachment.getFileExt());
        assertEquals("application/zip", attachment.getMimeType());
        assertEquals(Integer.valueOf(36), attachment.getDownloadCount());
        assertEquals(Long.valueOf(2L), attachment.getUploadUserId());
        assertNull(attachment.getStatus());
    }
}
