package com.cms.service.impl;

import com.cms.common.BusinessException;
import com.cms.common.enums.ArticleStatusEnum;
import com.cms.common.enums.AttachmentTypeEnum;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 纯静态业务逻辑测试：摘要截取、文件大小格式化、附件类型推断。
 *
 * @author cms-content
 */
public class PureLogicTest {

    /** 摘要截取：普通长文截断 */
    @Test
    public void extractSummaryTruncate() {
        String result = ArticleServiceImpl.extractSummary("一二三四五六七八九十", 5);
        assertEquals("一二三四五……", result);
    }

    /** 摘要截取：短文原样返回 */
    @Test
    public void extractSummaryShort() {
        String result = ArticleServiceImpl.extractSummary("短文本", 10);
        assertEquals("短文本", result);
    }

    /** 摘要截取：去除 HTML 标签 */
    @Test
    public void extractSummaryStripHtml() {
        String result = ArticleServiceImpl.extractSummary("<p>正文段落</p>", 100);
        assertEquals("正文段落", result);
    }

    /** 摘要截取：null 与空串 */
    @Test
    public void extractSummaryBlank() {
        assertEquals("", ArticleServiceImpl.extractSummary(null, 10));
        assertEquals("", ArticleServiceImpl.extractSummary("   ", 10));
    }

    /** 摘要截取：连续空白压缩 */
    @Test
    public void extractSummaryCollapseSpaces() {
        String result = ArticleServiceImpl.extractSummary("a  b\t\t c\n\nd", 100);
        assertEquals("a b c d", result);
    }

    /** 文件大小：B 单位 */
    @Test
    public void formatFileSizeBytes() {
        assertEquals("512 B", AttachmentServiceImpl.formatFileSize(512L));
        assertEquals("0 B", AttachmentServiceImpl.formatFileSize(0L));
    }

    /** 文件大小：KB 单位 */
    @Test
    public void formatFileSizeKb() {
        assertEquals("240.0 KB", AttachmentServiceImpl.formatFileSize(245760L));
    }

    /** 文件大小：MB 单位 */
    @Test
    public void formatFileSizeMb() {
        String text = AttachmentServiceImpl.formatFileSize(5 * 1024 * 1024L);
        assertTrue(text.startsWith("5.0 MB"));
    }

    /** 文件大小：GB 单位 */
    @Test
    public void formatFileSizeGb() {
        String text = AttachmentServiceImpl.formatFileSize(2L * 1024 * 1024 * 1024);
        assertTrue(text.contains("GB"));
    }

    /** 文件大小：null/负数兜底 */
    @Test
    public void formatFileSizeNull() {
        assertEquals("0 B", AttachmentServiceImpl.formatFileSize(null));
        assertEquals("0 B", AttachmentServiceImpl.formatFileSize(-1L));
    }

    /** 扩展名推断：图片 */
    @Test
    public void guessImage() {
        assertEquals(AttachmentTypeEnum.IMAGE.getCode(), AttachmentServiceImpl.guessFileType("png"));
        assertEquals(AttachmentTypeEnum.IMAGE.getCode(), AttachmentServiceImpl.guessFileType("JPG"));
        assertEquals(AttachmentTypeEnum.IMAGE.getCode(), AttachmentServiceImpl.guessFileType(" webp "));
    }

    /** 扩展名推断：文档 */
    @Test
    public void guessDocument() {
        assertEquals(AttachmentTypeEnum.DOCUMENT.getCode(), AttachmentServiceImpl.guessFileType("pdf"));
        assertEquals(AttachmentTypeEnum.DOCUMENT.getCode(), AttachmentServiceImpl.guessFileType("docx"));
    }

    /** 扩展名推断：视频/音频/压缩包 */
    @Test
    public void guessMedia() {
        assertEquals(AttachmentTypeEnum.VIDEO.getCode(), AttachmentServiceImpl.guessFileType("mp4"));
        assertEquals(AttachmentTypeEnum.AUDIO.getCode(), AttachmentServiceImpl.guessFileType("mp3"));
        assertEquals(AttachmentTypeEnum.ARCHIVE.getCode(), AttachmentServiceImpl.guessFileType("zip"));
    }

    /** 扩展名推断：未知兜底 */
    @Test
    public void guessUnknown() {
        assertEquals(AttachmentTypeEnum.OTHER.getCode(), AttachmentServiceImpl.guessFileType("exe"));
        assertEquals(AttachmentTypeEnum.OTHER.getCode(), AttachmentServiceImpl.guessFileType(null));
        assertEquals(AttachmentTypeEnum.OTHER.getCode(), AttachmentServiceImpl.guessFileType(""));
    }

    /** 状态机：非法状态转 null 分支覆盖 */
    @Test(expected = BusinessException.class)
    public void submitWithIllegalStatus() {
        ArticleServiceImpl.checkSubmitable(999);
    }

    /** 状态机：非法 auditResult 枚举分支 */
    @Test(expected = BusinessException.class)
    public void auditWithNullStatus() {
        ArticleServiceImpl.checkAuditable(null);
    }
}
