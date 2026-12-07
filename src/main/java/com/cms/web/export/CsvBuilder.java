package com.cms.web.export;

import com.cms.common.export.CsvDocument;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 基于 Map 的 CSV 导出适配层。
 * <p>
 * 保留以列键组织数据的便捷写法，单元格转义、行拼接与 BOM 等核心能力统一
 * 委托给 {@link CsvDocument}，避免在不同构建器中维护两套转义规则。
 * 适合数据来源本身就是键值对、或需要动态拼装列的场景。
 *
 * @author cms-team
 */
public class CsvBuilder {

    /** 列定义：键对应数据 Map 的键，值为表头文本，保持插入顺序 */
    private final LinkedHashMap<String, String> columns = new LinkedHashMap<>();

    /** 按登记顺序保存列键，用于稳定取数 */
    private final List<String> keys = new ArrayList<>();

    /** 委托的核心 CSV 文档 */
    private final CsvDocument document = new CsvDocument();

    /** 是否在输出文本前包含 UTF-8 BOM */
    private boolean withBom = true;

    /**
     * 追加一列定义，重复登记同一键时忽略。
     *
     * @param key    数据键
     * @param header 表头文本
     * @return 当前构建器，便于链式调用
     */
    public CsvBuilder column(String key, String header) {
        if (!columns.containsKey(key)) {
            columns.put(key, header);
            keys.add(key);
        }
        return this;
    }

    /**
     * 追加一行数据，按已登记列键取值，缺失的键渲染为空单元格。
     *
     * @param data 行数据
     * @return 当前构建器
     */
    public CsvBuilder row(Map<String, Object> data) {
        Object[] values = new Object[keys.size()];
        for (int index = 0; index < keys.size(); index++) {
            Object raw = data == null ? null : data.get(keys.get(index));
            values[index] = stringify(raw);
        }
        document.addRow(values);
        return this;
    }

    /**
     * 设置输出文本是否包含 BOM。
     *
     * @param enabled 是否启用 BOM
     * @return 当前构建器
     */
    public CsvBuilder bom(boolean enabled) {
        this.withBom = enabled;
        return this;
    }

    /**
     * 构建最终 CSV 文本。
     *
     * @return CSV 文本，按设置决定是否以 BOM 开头
     */
    public String build() {
        if (columns.isEmpty()) {
            throw new IllegalStateException("导出前至少需要定义一列");
        }
        document.addHeaders(columns.values().toArray(new String[0]));
        String content = document.buildContent();
        return withBom ? '\ufeff' + content : content;
    }

    /**
     * 单元格转义：含逗号、引号或换行时用双引号包裹，并把内部引号翻倍。
     * <p>
     * 作为兼容的静态工具方法保留，规则与 {@link CsvDocument} 保持一致。
     *
     * @param raw 原始文本
     * @return 转义文本
     */
    public static String escape(String raw) {
        if (raw == null) {
            return "";
        }
        boolean needQuote = raw.contains(",") || raw.contains("\"")
                || raw.contains("\n") || raw.contains("\r");
        String doubled = raw.replace("\"", "\"\"");
        return needQuote ? "\"" + doubled + "\"" : doubled;
    }

    /**
     * 把值统一转为字符串，日期按毫秒时间戳文本处理，null 转为空串。
     *
     * @param value 原始值
     * @return 字符串表示
     */
    private String stringify(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Date) {
            return String.valueOf(((Date) value).getTime());
        }
        return String.valueOf(value);
    }

    /**
     * 当前已追加的数据行数。
     *
     * @return 行数
     */
    public int getRowCount() {
        return document.rowCount();
    }

    /**
     * 当前已登记的列数。
     *
     * @return 列数
     */
    public int getColumnCount() {
        return columns.size();
    }
}
