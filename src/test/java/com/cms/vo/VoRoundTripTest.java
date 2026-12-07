package com.cms.vo;

import org.junit.Test;

import java.util.Arrays;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * 内容域 VO getter/setter 往返测试。
 *
 * @author cms-content
 */
public class VoRoundTripTest {

    /** ArticleListVO 读写 */
    @Test
    public void articleListVo() {
        ArticleListVO vo = new ArticleListVO();
        vo.setId(1L);
        vo.setTitle("标题");
        vo.setCategoryId(3L);
        vo.setCategoryName("后端开发");
        vo.setAuthorId(2L);
        vo.setAuthorName("李文编");
        vo.setSummary("摘要");
        vo.setCoverImage("/c.png");
        vo.setArticleType(1);
        vo.setViewCount(100);
        vo.setCommentCount(3);
        vo.setLikeCount(10);
        vo.setIsTop(1);
        vo.setIsRecommend(0);
        vo.setStatus(2);
        vo.setStatusLabel("已发布");
        vo.setTags(Arrays.asList(new TagVO(), new TagVO()));
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals("标题", vo.getTitle());
        assertEquals(Long.valueOf(3L), vo.getCategoryId());
        assertEquals("后端开发", vo.getCategoryName());
        assertEquals(Long.valueOf(2L), vo.getAuthorId());
        assertEquals("李文编", vo.getAuthorName());
        assertEquals("摘要", vo.getSummary());
        assertEquals("/c.png", vo.getCoverImage());
        assertEquals(Integer.valueOf(1), vo.getArticleType());
        assertEquals(Integer.valueOf(100), vo.getViewCount());
        assertEquals(Integer.valueOf(3), vo.getCommentCount());
        assertEquals(Integer.valueOf(10), vo.getLikeCount());
        assertEquals(Integer.valueOf(1), vo.getIsTop());
        assertEquals(Integer.valueOf(0), vo.getIsRecommend());
        assertEquals(Integer.valueOf(2), vo.getStatus());
        assertEquals("已发布", vo.getStatusLabel());
        assertEquals(2, vo.getTags().size());
    }

    /** ArticleDetailVO 读写 */
    @Test
    public void articleDetailVo() {
        ArticleDetailVO vo = new ArticleDetailVO();
        vo.setId(1L);
        vo.setTitle("标题");
        vo.setContent("正文内容");
        vo.setStatus(2);
        vo.setStatusLabel("已发布");
        vo.setAuditOpinion("通过");
        vo.setTags(Arrays.asList(new TagVO()));
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals("标题", vo.getTitle());
        assertEquals("正文内容", vo.getContent());
        assertEquals(Integer.valueOf(2), vo.getStatus());
        assertEquals("已发布", vo.getStatusLabel());
        assertEquals("通过", vo.getAuditOpinion());
        assertEquals(1, vo.getTags().size());
    }

    /** ArticleVO 读写 */
    @Test
    public void articleVo() {
        ArticleVO vo = new ArticleVO();
        vo.setId(1L);
        vo.setTitle("标题");
        vo.setCategoryId(3L);
        vo.setCategoryName("后端开发");
        vo.setAuthorName("李文编");
        vo.setViewCount(100);
        vo.setLikeCount(10);
        vo.setCommentCount(3);
        vo.setFavoriteCount(5);
        vo.setIsTop(1);
        vo.setIsRecommend(0);
        vo.setStatus(2);
        vo.setStatusLabel("已发布");
        vo.setAuditOpinion("通过");
        vo.setPublishTime(new Date());
        vo.setCreateTime(new Date());
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals("标题", vo.getTitle());
        assertEquals(Long.valueOf(3L), vo.getCategoryId());
        assertEquals("后端开发", vo.getCategoryName());
        assertEquals("李文编", vo.getAuthorName());
        assertEquals(Integer.valueOf(100), vo.getViewCount());
        assertEquals(Integer.valueOf(10), vo.getLikeCount());
        assertEquals(Integer.valueOf(3), vo.getCommentCount());
        assertEquals(Integer.valueOf(5), vo.getFavoriteCount());
        assertEquals(Integer.valueOf(1), vo.getIsTop());
        assertEquals(Integer.valueOf(0), vo.getIsRecommend());
        assertEquals(Integer.valueOf(2), vo.getStatus());
        assertEquals("已发布", vo.getStatusLabel());
        assertEquals("通过", vo.getAuditOpinion());
        assertNotNull(vo.getPublishTime());
        assertNotNull(vo.getCreateTime());
    }

    /** ArticleOptionVO 构造器与读写 */
    @Test
    public void articleOptionVo() {
        ArticleOptionVO vo = new ArticleOptionVO(1L, "标题", 3L, 2);
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals("标题", vo.getTitle());
        assertEquals(Long.valueOf(3L), vo.getCategoryId());
        assertEquals(Integer.valueOf(2), vo.getStatus());
        vo.setStatus(0);
        assertEquals(Integer.valueOf(0), vo.getStatus());
    }

    /** ArticleStatusStatVO 构造器 */
    @Test
    public void articleStatusStatVo() {
        ArticleStatusStatVO vo = new ArticleStatusStatVO(2, "已发布", 10L);
        assertEquals(Integer.valueOf(2), vo.getStatus());
        assertEquals("已发布", vo.getStatusLabel());
        assertEquals(Long.valueOf(10L), vo.getCount());
        vo.setCount(20L);
        assertEquals(Long.valueOf(20L), vo.getCount());
    }

    /** CategoryVO 读写 */
    @Test
    public void categoryVo() {
        CategoryVO vo = new CategoryVO();
        vo.setId(1L);
        vo.setCategoryName("技术学院");
        vo.setParentId(0L);
        vo.setCategoryCode("tech");
        vo.setSortNo(1);
        vo.setIcon("code");
        vo.setDescription("描述");
        vo.setArticleCount(7);
        vo.setStatus(1);
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals("技术学院", vo.getCategoryName());
        assertEquals(Long.valueOf(0L), vo.getParentId());
        assertEquals("tech", vo.getCategoryCode());
        assertEquals(Integer.valueOf(1), vo.getSortNo());
        assertEquals("code", vo.getIcon());
        assertEquals("描述", vo.getDescription());
        assertEquals(Integer.valueOf(7), vo.getArticleCount());
        assertEquals(Integer.valueOf(1), vo.getStatus());
    }

    /** CategoryTreeVO 读写与子节点 */
    @Test
    public void categoryTreeVo() {
        CategoryTreeVO root = new CategoryTreeVO();
        root.setId(1L);
        root.setParentId(0L);
        root.setCategoryName("技术学院");
        CategoryTreeVO child = new CategoryTreeVO();
        child.setId(2L);
        child.setParentId(1L);
        child.setCategoryName("后端开发");
        root.getChildList().add(child);
        assertEquals(Long.valueOf(1L), root.getId());
        assertEquals(Long.valueOf(0L), root.getParentId());
        assertEquals("技术学院", root.getCategoryName());
        assertEquals(1, root.getChildList().size());
        assertEquals("后端开发", root.getChildList().get(0).getCategoryName());
    }

    /** TagVO 读写 */
    @Test
    public void tagVo() {
        TagVO vo = new TagVO();
        vo.setId(1L);
        vo.setTagName("Java");
        vo.setTagColor("#e76f00");
        vo.setArticleCount(4);
        vo.setRemark("后端");
        vo.setCreateTime("2026-10-01 10:00:00");
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals("Java", vo.getTagName());
        assertEquals("#e76f00", vo.getTagColor());
        assertEquals(Integer.valueOf(4), vo.getArticleCount());
        assertEquals("后端", vo.getRemark());
        assertEquals("2026-10-01 10:00:00", vo.getCreateTime());
    }

    /** CommentVO 读写 */
    @Test
    public void commentVo() {
        CommentVO vo = new CommentVO();
        vo.setId(1L);
        vo.setArticleId(1L);
        vo.setArticleTitle("文章标题");
        vo.setUserId(5L);
        vo.setParentId(0L);
        vo.setReplyToUserId(2L);
        vo.setNickname("赵普通");
        vo.setContent("评论");
        vo.setLikeCount(3);
        vo.setStatus(1);
        vo.setStatusLabel("已通过");
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals("文章标题", vo.getArticleTitle());
        assertEquals("赵普通", vo.getNickname());
        assertEquals("评论", vo.getContent());
        assertEquals(Integer.valueOf(3), vo.getLikeCount());
        assertEquals(Integer.valueOf(1), vo.getStatus());
        assertEquals("已通过", vo.getStatusLabel());
    }

    /** CommentTreeVO 读写与 replies */
    @Test
    public void commentTreeVo() {
        CommentTreeVO root = new CommentTreeVO();
        root.setId(1L);
        root.setParentId(0L);
        root.setNickname("甲");
        root.setContent("一级评论");
        CommentTreeVO reply = new CommentTreeVO();
        reply.setId(2L);
        reply.setParentId(1L);
        reply.setNickname("乙");
        reply.setContent("回复");
        root.getReplies().add(reply);
        assertEquals(Long.valueOf(1L), root.getId());
        assertEquals(1, root.getReplies().size());
        assertEquals("回复", root.getReplies().get(0).getContent());
    }

    /** AttachmentVO 读写 */
    @Test
    public void attachmentVo() {
        AttachmentVO vo = new AttachmentVO();
        vo.setId(1L);
        vo.setArticleId(1L);
        vo.setFileName("demo.zip");
        vo.setFileUrl("/static/files/demo.zip");
        vo.setFileSize(245760L);
        vo.setFileSizeText("240.0 KB");
        vo.setFileType(5);
        vo.setFileTypeLabel("压缩包");
        vo.setFileExt("zip");
        vo.setMimeType("application/zip");
        vo.setDownloadCount(36);
        vo.setUploadUserId(2L);
        assertEquals(Long.valueOf(1L), vo.getId());
        assertEquals(Long.valueOf(1L), vo.getArticleId());
        assertEquals("demo.zip", vo.getFileName());
        assertEquals("/static/files/demo.zip", vo.getFileUrl());
        assertEquals(Long.valueOf(245760L), vo.getFileSize());
        assertEquals("240.0 KB", vo.getFileSizeText());
        assertEquals(Integer.valueOf(5), vo.getFileType());
        assertEquals("压缩包", vo.getFileTypeLabel());
        assertEquals("zip", vo.getFileExt());
        assertEquals("application/zip", vo.getMimeType());
        assertEquals(Integer.valueOf(36), vo.getDownloadCount());
        assertEquals(Long.valueOf(2L), vo.getUploadUserId());
    }

    /** CommentTreeVO null replies 兜底为空列表 */
    @Test
    public void commentTreeNullReplies() {
        CommentTreeVO vo = new CommentTreeVO();
        vo.setReplies(null);
        assertNotNull(vo.getReplies());
        assertTrue(vo.getReplies().isEmpty());
    }
}
