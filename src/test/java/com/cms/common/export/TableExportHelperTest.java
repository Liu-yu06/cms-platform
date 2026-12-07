package com.cms.common.export;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * {@link ExportColumn} 与 {@link TableExportHelper} 单元测试。
 * <p>
 * 验证列定义的标题与取值、空值兜底，以及把列定义和数据集合装配为
 * CSV 文档的完整过程。
 *
 * @author cms-common
 */
public class TableExportHelperTest {

    /** 测试用简单数据载体 */
    private static class Sample {

        private final Long id;

        private final String name;

        Sample(Long id, String name) {
            this.id = id;
            this.name = name;
        }

        Long getId() {
            return id;
        }

        String getName() {
            return name;
        }
    }

    @Test
    public void testColumnTitleAndValue() {
        ExportColumn<Sample> column = ExportColumn.of("编号", Sample::getId);
        Sample sample = new Sample(7L, "七号");
        Assert.assertEquals("编号", column.getTitle());
        Assert.assertEquals("7", column.extract(sample));
    }

    @Test
    public void testNullValueConvertsToEmpty() {
        ExportColumn<Sample> column = ExportColumn.of("名称", Sample::getName);
        Sample sample = new Sample(1L, null);
        Assert.assertEquals("", column.extract(sample));
    }

    @Test
    public void testHelperBuildsHeaderAndRows() {
        List<ExportColumn<Sample>> columns = new ArrayList<>();
        columns.add(ExportColumn.of("ID", Sample::getId));
        columns.add(ExportColumn.of("名称", Sample::getName));
        List<Sample> data = new ArrayList<>();
        data.add(new Sample(1L, "甲"));
        data.add(new Sample(2L, "乙"));
        CsvDocument document = TableExportHelper.build(columns, data);
        String content = document.buildContent();
        Assert.assertTrue(content.startsWith("ID,名称\r\n"));
        Assert.assertTrue(content.contains("1,甲\r\n"));
        Assert.assertTrue(content.contains("2,乙\r\n"));
    }

    @Test
    public void testEmptyColumnsProducesEmptyDocument() {
        CsvDocument document = TableExportHelper.build(new ArrayList<>(), new ArrayList<>());
        Assert.assertEquals("", document.buildContent());
    }

    @Test
    public void testNullDataProducesHeaderOnly() {
        List<ExportColumn<Sample>> columns = new ArrayList<>();
        columns.add(ExportColumn.of("ID", Sample::getId));
        CsvDocument document = TableExportHelper.build(columns, null);
        String content = document.buildContent();
        Assert.assertTrue(content.startsWith("ID\r\n"));
        Assert.assertEquals(0, document.rowCount());
    }

    @Test
    public void testFactoryOfCreatesSameColumn() {
        ExportColumn<Sample> one = new ExportColumn<>("名称", Sample::getName);
        ExportColumn<Sample> two = ExportColumn.of("名称", Sample::getName);
        Assert.assertEquals(one.getTitle(), two.getTitle());
    }
}
