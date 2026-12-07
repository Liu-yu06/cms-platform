package com.cms.common.export;

import java.io.Serializable;

/**
 * 导出列定义。
 * <p>
 * 每一列绑定一个表头标题与一个字段值提取逻辑，导出服务遍历数据集合时
 * 调用 {@link #extract(Object)} 取得该列的显示文本。以声明式方式组织列，
 * 避免在业务代码中散落大量下标拼接。
 *
 * @param <T> 被导出数据的行类型
 * @author cms-common
 */
public class ExportColumn<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 表头标题 */
    private final String title;

    /** 字段值提取逻辑 */
    private final ValueExtractor<T> extractor;

    /**
     * 构造一列。
     *
     * @param title     表头标题
     * @param extractor 字段值提取逻辑
     */
    public ExportColumn(String title, ValueExtractor<T> extractor) {
        this.title = title;
        this.extractor = extractor;
    }

    /**
     * 快速创建一列的静态工厂。
     *
     * @param title     表头标题
     * @param extractor 字段值提取逻辑
     * @param <T>       行数据类型
     * @return 导出列实例
     */
    public static <T> ExportColumn<T> of(String title, ValueExtractor<T> extractor) {
        return new ExportColumn<>(title, extractor);
    }

    /**
     * 取得表头标题。
     *
     * @return 标题文本
     */
    public String getTitle() {
        return title;
    }

    /**
     * 从一行数据中提取本列的显示文本。
     *
     * @param source 行数据对象
     * @return 字段显示文本，null 统一转为空串
     */
    public String extract(T source) {
        Object value = extractor.extract(source);
        return value == null ? "" : String.valueOf(value);
    }

    /**
     * 字段值提取函数式接口。
     *
     * @param <T> 行数据类型
     */
    public interface ValueExtractor<T> {

        /**
         * 从源对象提取字段值。
         *
         * @param source 行数据对象
         * @return 字段值
         */
        Object extract(T source);
    }
}
