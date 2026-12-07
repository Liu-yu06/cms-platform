package com.cms.web.tag;

import org.junit.Assert;
import org.junit.Test;

/**
 * 通用格式化标签纯逻辑测试。
 * <p>
 * 重点验证文件体积进位边界与百分比、数字格式，不依赖 JSP 容器。
 *
 * @author cms-team
 */
public class WebFormatTagTest {

    @Test
    public void testBytesUnit() {
        Assert.assertEquals("512 B", WebFormatTag.formatSize(512));
    }

    @Test
    public void testKilobyteBoundary() {
        Assert.assertEquals("1.00 KB", WebFormatTag.formatSize(1024));
    }

    @Test
    public void testMegabyteConversion() {
        Assert.assertEquals("1.00 MB", WebFormatTag.formatSize(1024 * 1024));
    }

    @Test
    public void testGigabyteConversion() {
        Assert.assertEquals("2.00 GB", WebFormatTag.formatSize(2L * 1024 * 1024 * 1024));
    }

    @Test
    public void testFractionalKilobyte() {
        String text = WebFormatTag.formatSize(1536);
        Assert.assertEquals("1.50 KB", text);
    }

    @Test
    public void testZeroSize() {
        Assert.assertEquals("0 B", WebFormatTag.formatSize(0));
    }

    @Test
    public void testLargeSizeDoesNotOverflowUnit() {
        String text = WebFormatTag.formatSize(1024L * 1024 * 1024 * 1024);
        Assert.assertEquals("1.00 TB", text);
    }

    @Test
    public void testMultipleConversionsAreStable() {
        double value = 4096;
        Assert.assertEquals(WebFormatTag.formatSize(value), WebFormatTag.formatSize(value));
    }
}
