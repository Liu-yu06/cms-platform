package com.cms.service;

import com.cms.service.impl.CommentServiceImpl;
import com.cms.vo.CommentTreeVO;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * 评论楼中楼组装单元测试。
 *
 * @author cms-content
 */
public class CommentTreeTest {

    private CommentTreeVO buildComment(Long id, Long parentId, String nickname) {
        CommentTreeVO comment = new CommentTreeVO();
        comment.setId(id);
        comment.setParentId(parentId);
        comment.setNickname(nickname);
        return comment;
    }

    /** 回复正确挂载到一级评论下 */
    @Test
    public void tree_replyNest() {
        List<CommentTreeVO> flat = Arrays.asList(
                buildComment(1L, 0L, "甲"),
                buildComment(2L, 1L, "乙"),
                buildComment(3L, 2L, "丙"),
                buildComment(4L, 0L, "丁"));
        List<CommentTreeVO> roots = CommentServiceImpl.buildCommentTree(flat);
        assertEquals(2, roots.size());
        assertEquals(1, roots.get(0).getReplies().size());
        assertEquals("乙", roots.get(0).getReplies().get(0).getNickname());
    }

    /** 全部为一级评论时 replies 为空 */
    @Test
    public void tree_onlyRoots() {
        List<CommentTreeVO> flat = Arrays.asList(
                buildComment(1L, 0L, "甲"),
                buildComment(2L, 0L, "乙"));
        List<CommentTreeVO> roots = CommentServiceImpl.buildCommentTree(flat);
        assertEquals(2, roots.size());
        for (CommentTreeVO root : roots) {
            assertTrue(root.getReplies().isEmpty());
        }
    }

    /** 空输入返回空树 */
    @Test
    public void tree_empty() {
        List<CommentTreeVO> roots = CommentServiceImpl.buildCommentTree(new ArrayList<>());
        assertNotNull(roots);
        assertTrue(roots.isEmpty());
    }

    /** 父评论缺失时回复降级为根，避免评论丢失 */
    @Test
    public void tree_orphanReplyFallback() {
        List<CommentTreeVO> flat = Arrays.asList(
                buildComment(5L, 999L, "孤儿回复"));
        List<CommentTreeVO> roots = CommentServiceImpl.buildCommentTree(flat);
        assertEquals(1, roots.size());
        assertEquals("孤儿回复", roots.get(0).getNickname());
    }
}
