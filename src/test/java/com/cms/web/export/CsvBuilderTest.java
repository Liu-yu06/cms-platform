package com.cms.web.export;

import org.junit.Assert;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * CSV 构建器单元测试。
 * <p>
 * 验证表头、行数据、特殊字符转义、BOM 与异常约束。
 *
 * @author cms-team
 */
public class CsvBuilderTest {

    private Map<String, Object> dataOf(Object... pairs) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], pairs[i + 1]);
        }
        return map;
    }

    @Test
    public void testSimpleBuild() {
        CsvBuilder builder = new CsvBuilder();
        builder.column("name", "姓名").column("age", "年龄");
        builder.row(dataOf("name", "张三", "age", 20));
        String csv = builder.bom(false).build();
        Assert.assertTrue(csv.contains("姓名,年龄"));
        Assert.assertTrue(csv.contains("张三,20"));
    }

    @Test
    public void testBomIncludedByDefault() {
        CsvBuilder builder = new CsvBuilder();
        builder.column("a", "A");
        Assert.assertTrue(builder.build().startsWith("\ufeff"));
    }

    @Test
    public void testCommaInCellIsQuoted() {
        String escaped = CsvBuilder.escape("a,b");
        Assert.assertEquals("\"a,b\"", escaped);
    }

    @Test
    public void testQuoteIsDoubled() {
        String escaped = CsvBuilder.escape("say\"hi");
        Assert.assertEquals("\"say\"\"hi\"", escaped);
    }

    @Test
    public void testNewLineInCellIsQuoted() {
        String escaped = CsvBuilder.escape("line1\nline2");
        Assert.assertTrue(escaped.startsWith("\""));
    }

    @Test
    public void testNullCellRendersEmpty() {
        Assert.assertEquals("", CsvBuilder.escape(null));
    }

    @Test
    public void testPlainCellNeedsNoQuotes() {
        Assert.assertEquals("普通", CsvBuilder.escape("普通"));
    }

    @Test
    public void testBuildWithoutColumnThrows() {
        try {
            new CsvBuilder().build();
            Assert.fail("无列定义应抛出异常");
        } catch (IllegalStateException expected) {
            Assert.assertTrue(true);
        }
    }

    @Test
    public void testRowAndColumnCount() {
        CsvBuilder builder = new CsvBuilder();
        builder.column("a", "A").column("b", "B");
        builder.row(dataOf("a", 1, "b", 2));
        builder.row(dataOf("a", 3, "b", 4));
        Assert.assertEquals(2, builder.getRowCount());
        Assert.assertEquals(2, builder.getColumnCount());
    }

    @Test
    public void testMissingKeyProducesEmptyCell() {
        CsvBuilder builder = new CsvBuilder();
        builder.column("a", "A").column("b", "B");
        builder.row(dataOf("a", 1));
        String csv = builder.bom(false).build();
        Assert.assertTrue(csv.contains("1,"));
    }
}
