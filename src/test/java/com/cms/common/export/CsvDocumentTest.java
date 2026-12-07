package com.cms.common.export;

import org.junit.Assert;
import org.junit.Test;

import java.nio.charset.StandardCharsets;

/**
 * {@link CsvDocument} 单元测试。
 * <p>
 * 覆盖表头与数据行拼接、特殊字符转义、空值处理、UTF-8 BOM 与字节输出，
 * 确保生成结果符合 RFC 4180 且可被 Excel 正确识别。
 *
 * @author cms-common
 */
public class CsvDocumentTest {

    @Test
    public void testHeaderAndRowsBuildInOrder() {
        CsvDocument document = new CsvDocument();
        document.addHeaders("账号", "昵称");
        document.addRow("admin", "管理员");
        String content = document.buildContent();
        Assert.assertTrue(content.startsWith("账号,昵称\r\n"));
        Assert.assertTrue(content.contains("admin,管理员\r\n"));
    }

    @Test
    public void testCommaFieldIsQuoted() {
        CsvDocument document = new CsvDocument();
        document.addHeaders("备注");
        document.addRow("a,b,c");
        String content = document.buildContent();
        Assert.assertTrue(content.contains("\"a,b,c\""));
    }

    @Test
    public void testInnerQuoteIsDoubled() {
        CsvDocument document = new CsvDocument();
        document.addHeaders("内容");
        document.addRow("他说\"你好\"");
        String content = document.buildContent();
        Assert.assertTrue(content.contains("\"他说\"\"你好\"\"\""));
    }

    @Test
    public void testLineBreakFieldIsQuoted() {
        CsvDocument document = new CsvDocument();
        document.addHeaders("多行");
        document.addRow("第一行\n第二行");
        String content = document.buildContent();
        Assert.assertTrue(content.contains("\"第一行\n第二行\""));
    }

    @Test
    public void testNullValueRendersEmpty() {
        CsvDocument document = new CsvDocument();
        document.addHeaders("ID", "名称");
        document.addRow(1, null);
        String content = document.buildContent();
        Assert.assertTrue(content.contains("1,\r\n"));
    }

    @Test
    public void testPlainFieldHasNoQuotes() {
        CsvDocument document = new CsvDocument();
        document.addHeaders("城市");
        document.addRow("天津");
        Assert.assertTrue(document.buildContent().contains("天津\r\n"));
    }

    @Test
    public void testBytesContainUtf8Bom() throws Exception {
        CsvDocument document = new CsvDocument();
        document.addHeaders("名称");
        document.addRow("中文");
        byte[] bytes = document.buildBytes();
        Assert.assertEquals((byte) 0xEF, bytes[0]);
        Assert.assertEquals((byte) 0xBB, bytes[1]);
        Assert.assertEquals((byte) 0xBF, bytes[2]);
    }

    @Test
    public void testBytesUseUtf8Encoding() throws Exception {
        CsvDocument document = new CsvDocument();
        document.addHeaders("名称");
        document.addRow("天津");
        byte[] bytes = document.buildBytes();
        String decoded = new String(bytes, StandardCharsets.UTF_8);
        Assert.assertTrue(decoded.contains("天津"));
    }

    @Test
    public void testRowCountTracksAddedRows() {
        CsvDocument document = new CsvDocument();
        document.addRow(1);
        document.addRow(2);
        document.addRow(3);
        Assert.assertEquals(3, document.rowCount());
    }

    @Test
    public void testMissingColumnPadsEmptyField() {
        CsvDocument document = new CsvDocument();
        document.addHeaders("A", "B", "C");
        document.addRow("仅一列");
        String content = document.buildContent();
        Assert.assertTrue(content.contains("仅一列,,\r\n"));
    }

    @Test
    public void testEmptyDocumentProducesEmptyContent() {
        CsvDocument document = new CsvDocument();
        Assert.assertEquals("", document.buildContent());
        Assert.assertEquals(0, document.rowCount());
    }

    @Test
    public void testCarriageReturnTriggersQuoting() {
        CsvDocument document = new CsvDocument();
        document.addHeaders("字段");
        document.addRow("value\rvalue");
        Assert.assertTrue(document.buildContent().contains("\"value\rvalue\""));
    }
}
