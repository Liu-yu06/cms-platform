package com.cms.common.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 集合工具类（自实现，不依赖第三方 commons-collections）。
 * <p>
 * 提供集合判空、安全创建、分片、去重、合并等常用能力，
 * 统一处理 null 入参，降低业务层空指针风险。
 *
 * @author cms-team
 */
public final class CollectionUtils {

    private CollectionUtils() {
    }

    /**
     * 判断集合是否为 null 或不含元素。
     */
    public static boolean isEmpty(Collection<?> collection) {
        return collection == null || collection.isEmpty();
    }

    /**
     * 判断集合是否非空且含元素。
     */
    public static boolean isNotEmpty(Collection<?> collection) {
        return !isEmpty(collection);
    }

    /**
     * 判断 Map 是否为空。
     */
    public static boolean isEmpty(Map<?, ?> map) {
        return map == null || map.isEmpty();
    }

    /**
     * null 集合安全转为空列表，避免遍历 NPE。
     */
    public static <T> List<T> safeList(List<T> list) {
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * 创建指定容量的 ArrayList。
     */
    public static <T> List<T> newArrayList() {
        return new ArrayList<>();
    }

    /**
     * 创建 HashSet。
     */
    public static <T> Set<T> newHashSet() {
        return new HashSet<>();
    }

    /**
     * 将可变参数元素收集为列表。
     */
    @SafeVarargs
    public static <T> List<T> asList(T... elements) {
        List<T> list = new ArrayList<>();
        if (elements != null) {
            Collections.addAll(list, elements);
        }
        return list;
    }

    /**
     * 列表按固定大小分片，用于批量提交数据库。
     *
     * @param source    源列表
     * @param batchSize 每片大小
     * @return 分片后的列表
     */
    public static <T> List<List<T>> partition(List<T> source, int batchSize) {
        List<List<T>> result = new ArrayList<>();
        if (isEmpty(source) || batchSize <= 0) {
            return result;
        }
        for (int start = 0; start < source.size(); start += batchSize) {
            int end = Math.min(start + batchSize, source.size());
            result.add(new ArrayList<>(source.subList(start, end)));
        }
        return result;
    }

    /**
     * 顺序去重，遍历判重，保留首次出现元素。
     */
    public static <T> List<T> removeDuplicates(List<T> source) {
        List<T> result = new ArrayList<>();
        if (isEmpty(source)) {
            return result;
        }
        Set<T> seen = new HashSet<>();
        for (T element : source) {
            if (seen.add(element)) {
                result.add(element);
            }
        }
        return result;
    }

    /**
     * 合并多个集合到一个新列表，忽略 null。
     */
    @SafeVarargs
    public static <T> List<T> merge(Collection<T>... collections) {
        List<T> result = new ArrayList<>();
        if (collections == null) {
            return result;
        }
        for (Collection<T> collection : collections) {
            if (isNotEmpty(collection)) {
                result.addAll(collection);
            }
        }
        return result;
    }

    /**
     * 安全获取列表第一个元素，空列表返回 null。
     */
    public static <T> T first(List<T> list) {
        return isEmpty(list) ? null : list.get(0);
    }

    /**
     * 统计集合大小，null 返回 0。
     */
    public static int size(Collection<?> collection) {
        return collection == null ? 0 : collection.size();
    }
}
