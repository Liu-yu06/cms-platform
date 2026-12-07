package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RequiresPermission;
import org.junit.Test;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

/**
 * 内容域 Controller 路径与权限注解存在性测试。
 * <p>
 * 通过反射校验内容域控制器类上的 REST 路径、权限标识与日志注解与契约一致，
 * 不需要启动 Spring 容器。类名与客户运维域的同名测试区分。
 *
 * @author cms-content
 */
public class ContentControllerAnnotationTest {

    /**
     * 反射获取方法。
     */
    private Method method(Class<?> clazz, String name, Class<?>... paramTypes) throws NoSuchMethodException {
        return clazz.getDeclaredMethod(name, paramTypes);
    }

    /** 文章审核接口路径与权限标识正确 */
    @Test
    public void articleAudit_mappingAndPermission() throws NoSuchMethodException {
        Method m = method(ArticleController.class, "audit", Long.class,
                com.cms.dto.ArticleAuditDTO.class);
        PostMapping mapping = m.getAnnotation(PostMapping.class);
        assertNotNull(mapping);
        assertArrayEquals(new String[]{"/{id}/audit"}, mapping.value());
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNotNull(permission);
        assertEquals("content:article:audit", permission.value()[0]);
    }

    /** 文章审核接口记录操作日志 */
    @Test
    public void articleAudit_logAnnotation() throws NoSuchMethodException {
        Method m = method(ArticleController.class, "audit", Long.class,
                com.cms.dto.ArticleAuditDTO.class);
        Log log = m.getAnnotation(Log.class);
        assertNotNull(log);
    }

    /** 批量发布路径与发布权限 */
    @Test
    public void articleBatchPublish() throws NoSuchMethodException {
        Method m = method(ArticleController.class, "batchPublish",
                com.cms.dto.ArticleBatchDTO.class);
        PostMapping mapping = m.getAnnotation(PostMapping.class);
        assertNotNull(mapping);
        assertArrayEquals(new String[]{"/batch-publish"}, mapping.value());
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNotNull(permission);
        assertEquals("content:article:publish", permission.value()[0]);
    }

    /** 批量下架路径与下架权限 */
    @Test
    public void articleBatchOffline() throws NoSuchMethodException {
        Method m = method(ArticleController.class, "batchOffline",
                com.cms.dto.ArticleBatchDTO.class);
        PostMapping mapping = m.getAnnotation(PostMapping.class);
        assertNotNull(mapping);
        assertArrayEquals(new String[]{"/batch-offline"}, mapping.value());
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNotNull(permission);
        assertEquals("content:article:offline", permission.value()[0]);
    }

    /** 文章删除路径为 DELETE 且权限正确 */
    @Test
    public void articleDelete() throws NoSuchMethodException {
        Method m = method(ArticleController.class, "delete", Long.class);
        DeleteMapping mapping = m.getAnnotation(DeleteMapping.class);
        assertNotNull(mapping);
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNotNull(permission);
        assertEquals("content:article:delete", permission.value()[0]);
    }

    /** 类级路径为 /api/articles */
    @Test
    public void articleClassRequestMapping() {
        RequestMapping mapping = ArticleController.class.getAnnotation(RequestMapping.class);
        assertNotNull(mapping);
        assertEquals("/api/articles", mapping.value()[0]);
    }

    /** 分类删除权限为 content:category:delete */
    @Test
    public void categoryDeletePermission() throws NoSuchMethodException {
        Method m = method(CategoryController.class, "delete", Long.class);
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNotNull(permission);
        assertEquals("content:category:delete", permission.value()[0]);
    }

    /** 分类状态变更为 PUT 且使用 edit 权限 */
    @Test
    public void categoryStatusMapping() throws NoSuchMethodException {
        Method m = method(CategoryController.class, "updateStatus", Long.class, Integer.class);
        PutMapping mapping = m.getAnnotation(PutMapping.class);
        assertNotNull(mapping);
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNotNull(permission);
        assertEquals("content:category:edit", permission.value()[0]);
    }

    /** 前台发表评论不挂细粒度权限（仅登录拦截） */
    @Test
    public void commentCreate_noPermission() throws NoSuchMethodException {
        Method m = method(CommentController.class, "create",
                com.cms.dto.CommentCreateDTO.class);
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNull("发表评论不应要求细粒度权限", permission);
    }

    /** 评论审核权限正确 */
    @Test
    public void commentAuditPermission() throws NoSuchMethodException {
        Method m = method(CommentController.class, "audit", Long.class,
                com.cms.dto.CommentAuditDTO.class);
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNotNull(permission);
        assertEquals("content:comment:audit", permission.value()[0]);
    }

    /** 附件上传登录即可，不挂权限 */
    @Test
    public void attachmentUpload_noPermission() throws NoSuchMethodException {
        Method m = method(AttachmentController.class, "upload",
                org.springframework.web.multipart.MultipartFile.class, Long.class, Integer.class);
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNull("附件上传不应要求细粒度权限", permission);
    }

    /** 附件删除权限正确 */
    @Test
    public void attachmentDeletePermission() throws NoSuchMethodException {
        Method m = method(AttachmentController.class, "delete", Long.class);
        RequiresPermission permission = m.getAnnotation(RequiresPermission.class);
        assertNotNull(permission);
        assertEquals("content:attachment:delete", permission.value()[0]);
    }
}
