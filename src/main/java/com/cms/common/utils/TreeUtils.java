package com.cms.common.utils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 通用树形结构构建工具。
 * <p>
 * 任何具有 id、parentId、children 三元组的节点模型均可通过
 * {@link TreeNode} 接口接入，支持多级分类、菜单权限等场景。
 *
 * @param <T> 节点主键类型
 * @author cms-team
 */
public final class TreeUtils {

    private TreeUtils() {
    }

    /**
     * 树节点适配接口。
     *
     * @param <T> 主键类型
     */
    public interface TreeNode<T> {

        /** 获取节点 ID */
        T getId();

        /** 获取父节点 ID */
        T getParentId();

        /** 获取子节点集合 */
        List<?> getChildren();

        /** 设置子节点集合 */
        void setChildren(List<T> children);
    }

    /**
     * 将扁平节点列表组装为树形结构。
     *
     * @param nodeList 扁平节点
     * @param rootId   根节点的父级 ID
     * @param <T>      节点类型
     * @return 根层级节点列表
     */
    public static <T extends TreeNode<Long>> List<T> buildTree(List<T> nodeList, Long rootId) {
        if (nodeList == null || nodeList.isEmpty()) {
            return new ArrayList<>();
        }
        // 以 ID 为键建立索引，保留原始顺序
        Map<Long, T> nodeIndex = new LinkedHashMap<>();
        for (T node : nodeList) {
            nodeIndex.put(node.getId(), node);
        }

        List<T> roots = new ArrayList<>();
        for (T node : nodeList) {
            Long parentId = node.getParentId();
            if (parentId == null || rootId.equals(parentId) || !nodeIndex.containsKey(parentId)) {
                // 父节点不存在或显式根节点，作为顶层
                roots.add(node);
            } else {
                T parent = nodeIndex.get(parentId);
                appendChild(parent, node);
            }
        }
        return roots;
    }

    /**
     * 向父节点追加子节点，兼容首次写入时的集合初始化。
     */
    @SuppressWarnings("unchecked")
    private static <T extends TreeNode<Long>> void appendChild(T parent, T child) {
        List<Object> children = (List<Object>) parent.getChildren();
        if (children == null) {
            children = new ArrayList<>();
            parent.setChildren((List) children);
        }
        children.add(child);
    }

    /**
     * 收集某节点及其全部后代的 ID（用于按子树批量查询）。
     *
     * @param nodeList 扁平节点
     * @param rootId   起始节点 ID
     * @return 子树内全部节点 ID
     */
    public static <T extends TreeNode<Long>> List<Long> collectSubtreeIds(List<T> nodeList, Long rootId) {
        Map<Long, List<Long>> childrenMap = new LinkedHashMap<>();
        for (T node : nodeList) {
            childrenMap.computeIfAbsent(node.getParentId(), key -> new ArrayList<>()).add(node.getId());
        }
        List<Long> result = new ArrayList<>();
        collectDepthFirst(childrenMap, rootId, result);
        return result;
    }

    /**
     * 深度优先遍历收集子树 ID。
     */
    private static void collectDepthFirst(Map<Long, List<Long>> childrenMap, Long parentId, List<Long> output) {
        output.add(parentId);
        List<Long> children = childrenMap.get(parentId);
        if (children != null) {
            for (Long childId : children) {
                collectDepthFirst(childrenMap, childId, output);
            }
        }
    }
}
