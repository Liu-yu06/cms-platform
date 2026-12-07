package com.cms.common.export;

import java.util.List;

/**
 * 表格导出辅助工具。
 * <p>
 * 把一组导出列定义与数据集合装配为 {@link CsvDocument}，统一处理表头
 * 写入与逐行字段提取，各业务模块只需声明列与提供数据，无需关心转义细节。
 *
 * @author cms-common
 */
public final class TableExportHelper {

    private TableExportHelper() {
    }

    /**
     * 按列定义构建 CSV 文档。
     *
     * @param columns 导出列定义，按列顺序排列
     * @param data    数据集合
     * @param <T>     行数据类型
     * @return 已写入表头与全部数据行的 CSV 文档
     */
    public static <T> CsvDocument build(List<ExportColumn<T>> columns, List<T> data) {
        CsvDocument document = new CsvDocument();
        if (columns == null || columns.isEmpty()) {
            return document;
        }
        String[] titles = new String[columns.size()];
        for (int index = 0; index < columns.size(); index++) {
            titles[index] = columns.get(index).getTitle();
        }
        document.addHeaders(titles);
        if (data != null) {
            for (T item : data) {
                String[] values = new String[columns.size()];
                for (int index = 0; index < columns.size(); index++) {
                    values[index] = columns.get(index).extract(item);
                }
                document.addRow((Object[]) values);
            }
        }
        return document;
    }
}
