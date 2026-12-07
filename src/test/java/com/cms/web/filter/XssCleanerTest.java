package com.cms.web.filter;

import org.junit.Assert;
import org.junit.Test;

/**
 * XSS 清洗器单元测试。
 *
 * @author cms-team
 */
public class XssCleanerTest {

    @Test
    public void testNullAndEmpty() {
        Assert.assertNull(XssCleaner.clean(null));
        Assert.assertEquals("", XssCleaner.clean(""));
    }

    @Test
    public void testPlainTextPreserved() {
        Assert.assertEquals("普通文本", XssCleaner.escapeHtml("普通文本"));
    }

    @Test
    public void testScriptTagRemoved() {
        String input = "<script>alert(1)</script>";
        String cleaned = XssCleaner.clean(input);
        Assert.assertFalse(cleaned.toLowerCase().contains("script"));
    }

    @Test
    public void testEventAttributeRemoved() {
        String input = "<img src=x onerror=alert(1)>";
        String cleaned = XssCleaner.clean(input);
        Assert.assertFalse(cleaned.toLowerCase().contains("onerror"));
    }

    @Test
    public void testJavascriptProtocolRemoved() {
        String input = "javascript:alert(1)";
        Assert.assertFalse(XssCleaner.clean(input).toLowerCase().contains("javascript"));
    }

    @Test
    public void testAngleBracketsEscaped() {
        String cleaned = XssCleaner.escapeHtml("<b>");
        Assert.assertEquals("&lt;b&gt;", cleaned);
    }

    @Test
    public void testLooksUnsafeDetection() {
        Assert.assertTrue(XssCleaner.looksUnsafe("<script>x</script>"));
        Assert.assertFalse(XssCleaner.looksUnsafe("安全文本"));
    }

    @Test
    public void testCleanedTextIsSafeToRender() {
        String payload = "<a href=\"javascript:alert(1)\">x</a>";
        String cleaned = XssCleaner.clean(payload);
        Assert.assertFalse(cleaned.contains("<"));
        Assert.assertFalse(cleaned.toLowerCase().contains("javascript"));
    }

    @Test
    public void testChineseTextRoundTrip() {
        Assert.assertEquals("中文内容", XssCleaner.escapeHtml("中文内容"));
    }
}
