package com.cms.common;

import com.cms.common.enums.ArticleStatusEnum;
import com.cms.common.enums.AttachmentTypeEnum;
import com.cms.common.enums.CommentStatusEnum;
import com.cms.dto.ArticleAuditDTO;
import com.cms.dto.ArticleCreateDTO;
import com.cms.dto.ArticleUpdateDTO;
import com.cms.dto.CommentCreateDTO;
import com.cms.dto.TagCreateDTO;
import com.cms.service.impl.AttachmentServiceImpl;
import org.junit.Test;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * 内容域枚举、DTO 校验注解与工具方法的单元测试。
 *
 * @author cms-content
 */
public class DomainLogicTest {

    /** 反射判断字段上是否存在指定注解 */
    private boolean hasAnnotation(Class<?> clazz, String fieldName,
            Class<? extends java.lang.annotation.Annotation> annotationType)
            throws NoSuchFieldException {
        Field field = clazz.getDeclaredField(fieldName);
        return field.getAnnotation(annotationType) != null;
    }

    /** 文章标题必填校验注解存在 */
    @Test
    public void articleCreate_titleNotBlank() throws NoSuchFieldException {
        assertTrue(hasAnnotation(ArticleCreateDTO.class, "title", NotBlank.class));
    }

    /** 文章分类必填校验注解存在 */
    @Test
    public void articleCreate_categoryNotNull() throws NoSuchFieldException {
        assertTrue(hasAnnotation(ArticleCreateDTO.class, "categoryId", NotNull.class));
    }

    /** 标题长度限制注解存在 */
    @Test
    public void articleCreate_titleSize() throws NoSuchFieldException {
        assertTrue(hasAnnotation(ArticleCreateDTO.class, "title", Size.class));
    }

    /** 修改文章必须携带 ID */
    @Test
    public void articleUpdate_idNotNull() throws NoSuchFieldException {
        assertTrue(hasAnnotation(ArticleUpdateDTO.class, "id", NotNull.class));
    }

    /** 评论内容必填 */
    @Test
    public void commentCreate_contentNotBlank() throws NoSuchFieldException {
        assertTrue(hasAnnotation(CommentCreateDTO.class, "content", NotBlank.class));
    }

    /** 评论内容长度限制 */
    @Test
    public void commentCreate_contentSize() throws NoSuchFieldException {
        assertTrue(hasAnnotation(CommentCreateDTO.class, "content", Size.class));
    }

    /** 审核结果必填 */
    @Test
    public void articleAudit_resultNotNull() throws NoSuchFieldException {
        assertTrue(hasAnnotation(ArticleAuditDTO.class, "auditResult", NotNull.class));
    }

    /** 标签名必填 */
    @Test
    public void tagCreate_nameNotBlank() throws NoSuchFieldException {
        assertTrue(hasAnnotation(TagCreateDTO.class, "tagName", NotBlank.class));
    }

    /** 文章状态枚举编码查找 */
    @Test
    public void articleStatusEnumLookup() {
        assertEquals(ArticleStatusEnum.DRAFT, ArticleStatusEnum.fromCode(0));
        assertEquals(ArticleStatusEnum.PUBLISHED, ArticleStatusEnum.fromCode(2));
        assertNull(ArticleStatusEnum.fromCode(99));
        assertTrue(ArticleStatusEnum.isValidCode(4));
    }

    /** 评论状态枚举标签 */
    @Test
    public void commentStatusEnumLabel() {
        assertEquals("已通过", CommentStatusEnum.APPROVED.getLabel());
        assertEquals(CommentStatusEnum.REJECTED, CommentStatusEnum.fromCode(2));
    }

    /** 附件类型枚举合法性 */
    @Test
    public void attachmentTypeEnumValid() {
        assertTrue(AttachmentTypeEnum.isValidCode(1));
        assertTrue(AttachmentTypeEnum.isValidCode(6));
        assertEquals("压缩包", AttachmentTypeEnum.ARCHIVE.getLabel());
    }

    /** 文件大小格式化：字节 */
    @Test
    public void formatFileSize_bytes() {
        assertEquals("0 B", AttachmentServiceImpl.formatFileSize(0L));
        assertEquals("512 B", AttachmentServiceImpl.formatFileSize(512L));
    }

    /** 文件大小格式化：KB */
    @Test
    public void formatFileSize_kb() {
        String text = AttachmentServiceImpl.formatFileSize(245760L);
        assertNotNull(text);
        assertTrue(text.endsWith("KB"));
    }

    /** 文件大小格式化：MB */
    @Test
    public void formatFileSize_mb() {
        String text = AttachmentServiceImpl.formatFileSize(1048576L);
        assertTrue(text, text.endsWith("MB"));
    }
}
