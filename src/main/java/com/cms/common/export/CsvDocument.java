package com.cms.common.export;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 轻量级 CSV 文档构建器。
 * <p>
 * 不依赖第三方表格组件，按 RFC 4180 规则对包含逗号、引号、换行的字段
 * 进行转义，并在输出字节流前写入 UTF-8 BOM，确保用 Excel 直接打开时
 * 中文不会出现乱码。构建器本身非线程安全，单次导出内顺序使用。
 *
 * @author cms-common
 */
public class CsvDocument implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 字段分隔符 */
    private static final char FIELD_SEPARATOR = ',';

    /** 行结束符，统一使用 CRLF 以兼容各平台表格软件 */
    private static final String LINE_END = "\r\n";

    /** 双引号字符 */
    private static final char QUOTE = '"';

    /** UTF-8 字节序标记，Excel 据此识别编码 */
    private static final byte[] UTF8_BOM = new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};

    /** 表头标题集合 */
    private final List<String> headers = new ArrayList<>();

    /** 已追加的数据行，每行字段顺序与表头保持一致 */
    private final List<List<String>> rows = new ArrayList<>();

    /**
     * 批量登记表头标题。
     *
     * @param titles 表头标题，按列顺序传入
     * @return 当前构建器，便于链式调用
     */
    public CsvDocument addHeaders(String... titles) {
        if (titles == null) {
            return this;
        }
        for (String title : titles) {
            headers.add(title == null ? "" : title);
        }
        return this;
    }

    /**
     * 追加一行数据。
     *
     * @param values 字段值，按列顺序传入，null 按空串处理
     * @return 当前构建器
     */
    public CsvDocument addRow(Object... values) {
        List<String> line = new ArrayList<>();
        if (values != null) {
            for (Object value : values) {
                line.add(value == null ? "" : String.valueOf(value));
            }
        }
        rows.add(line);
        return this;
    }

    /**
     * 追加一行已转换为字符串的数据。
     *
     * @param values 字符串字段集合
     * @return 当前构建器
     */
    public CsvDocument addStringRow(List<String> values) {
        List<String> line = new ArrayList<>();
        if (values != null) {
            for (String value : values) {
                line.add(value == null ? "" : value);
            }
        }
        rows.add(line);
        return this;
    }

    /**
     * 按规则转义单个字段。
     * <p>
     * 当字段包含逗号、双引号、回车或换行时，用双引号包裹整个字段，
     * 并把字段内部的双引号替换为两个双引号。
     *
     * @param field 原始字段
     * @return 转义后的字段文本
     */
    private String escapeField(String field) {
        String text = field == null ? "" : field;
        boolean needQuote = text.indexOf(FIELD_SEPARATOR) >= 0
                || text.indexOf(QUOTE) >= 0
                || text.indexOf('\r') >= 0
                || text.indexOf('\n') >= 0;
        if (!needQuote) {
            return text;
        }
        StringBuilder builder = new StringBuilder(text.length() + 2);
        builder.append(QUOTE);
        for (int i = 0; i < text.length(); i++) {
            char current = text.charAt(i);
            if (current == QUOTE) {
                builder.append(QUOTE).append(QUOTE);
            } else {
                builder.append(current);
            }
        }
        builder.append(QUOTE);
        return builder.toString();
    }

    /**
     * 将一行字段拼接为 CSV 文本行。
     *
     * @param fields 字段集合
     * @return 拼接后的行文本（含行结束符）
     */
    private String buildLine(List<String> fields) {
        StringBuilder builder = new StringBuilder();
        int columnCount = headers.isEmpty() ? fields.size() : headers.size();
        for (int column = 0; column < columnCount; column++) {
            if (column > 0) {
                builder.append(FIELD_SEPARATOR);
            }
            String value = column < fields.size() ? fields.get(column) : "";
            builder.append(escapeField(value));
        }
        builder.append(LINE_END);
        return builder.toString();
    }

    /**
     * 生成完整 CSV 文本。
     *
     * @return 含表头与全部数据行的 CSV 字符串
     */
    public String buildContent() {
        StringBuilder builder = new StringBuilder();
        if (!headers.isEmpty()) {
            List<String> headerLine = new ArrayList<>(headers);
            builder.append(buildLine(headerLine));
        }
        for (List<String> row : rows) {
            builder.append(buildLine(row));
        }
        return builder.toString();
    }

    /**
     * 生成带 UTF-8 BOM 的字节数组，可直接写入 HTTP 响应。
     *
     * @return UTF-8 编码的 CSV 字节
     * @throws IOException 字符编码写入失败时抛出
     */
    public byte[] buildBytes() throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        output.write(UTF8_BOM);
        OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8);
        writer.write(buildContent());
        writer.flush();
        return output.toByteArray();
    }

    /**
     * 当前已登记的数据行数。
     *
     * @return 数据行数量
     */
    public int rowCount() {
        return rows.size();
    }
}
