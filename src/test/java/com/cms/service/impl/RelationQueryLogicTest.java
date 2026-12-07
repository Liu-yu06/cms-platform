package com.cms.service.impl;

import com.cms.common.utils.TreeUtils;
import com.cms.entity.Category;
import com.cms.vo.CategoryTreeVO;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * 分类子树展开与分类树文章数累加的纯逻辑测试，不启动 Spring 容器。
 *
 * @author cms-content
 */
public class RelationQueryLogicTest {

    /** 构造仅含 ID 与父 ID 的分类 */
    private Category category(Long id, Long parentId) {
        Category category = new Category();
        category.setId(id);
        category.setParentId(parentId);
        return category;
    }

    /** 构造带直属文章数的扁平树节点，再由 TreeUtils 组装成树 */
    private List<CategoryTreeVO> buildTree(CategoryTreeVO... flatNodes) {
        return TreeUtils.buildTree(new ArrayList<CategoryTreeVO>(Arrays.asList(flatNodes)), 0L);
    }

    /** 构造扁平树节点 */
    private CategoryTreeVO node(Long id, Long parentId, int directCount) {
        CategoryTreeVO node = new CategoryTreeVO();
        node.setId(id);
        node.setParentId(parentId);
        node.setArticleCount(directCount);
        return node;
    }

    /** 取子节点列表（TreeUtils 以原始类型写入子节点集合） */
    @SuppressWarnings("unchecked")
    private List<CategoryTreeVO> childrenOf(CategoryTreeVO node) {
        return (List<CategoryTreeVO>) (List<?>) node.getChildren();
    }

    /** 三层树：父分类展开后包含自身与全部后代，顺序为广度优先 */
    @Test
    public void expandSubtreeIds_threeLevels() {
        List<Category> all = Arrays.asList(
                category(1L, 0L), category(2L, 1L), category(3L, 1L),
                category(4L, 3L), category(9L, 0L), category(10L, 9L));
        List<Long> ids = ArticleServiceImpl.expandSubtreeIds(all, 1L);
        assertEquals(Arrays.asList(1L, 2L, 3L, 4L), ids);
    }

    /** 叶子分类展开后只包含自身；分类数据为空或入参为空时不展开 */
    @Test
    public void expandSubtreeIds_leafAndEmpty() {
        assertEquals(Arrays.asList(10L), ArticleServiceImpl.expandSubtreeIds(
                Arrays.asList(category(9L, 0L), category(10L, 9L)), 10L));
        assertEquals(0, ArticleServiceImpl.expandSubtreeIds(new ArrayList<Category>(), 1L).size());
        assertEquals(0, ArticleServiceImpl.expandSubtreeIds(Arrays.asList(category(1L, 0L)), null).size());
    }

    /** 父子成环的脏数据不会导致死循环 */
    @Test
    public void expandSubtreeIds_cycleSafe() {
        List<Category> all = Arrays.asList(category(1L, 2L), category(2L, 1L));
        assertEquals(Arrays.asList(1L, 2L), ArticleServiceImpl.expandSubtreeIds(all, 1L));
    }

    /** 父分类文章数 = 直属文章数 + 全部子孙分类文章数 */
    @Test
    public void accumulateArticleCount_parentAggregatesDescendants() {
        List<CategoryTreeVO> tree = buildTree(
                node(1L, 0L, 2), node(2L, 1L, 3), node(3L, 1L, 0), node(4L, 3L, 5));
        assertEquals(1, tree.size());
        CategoryTreeVO root = tree.get(0);
        int total = CategoryServiceImpl.accumulateArticleCount(root);
        assertEquals(10, total);
        assertEquals(10, root.getArticleCount().intValue());
        List<CategoryTreeVO> children = childrenOf(root);
        assertEquals(2, children.size());
        assertEquals(3, children.get(0).getArticleCount().intValue());
        assertEquals(5, children.get(1).getArticleCount().intValue());
    }

    /** 文章数为 null 的节点按 0 处理，空节点返回 0 */
    @Test
    public void accumulateArticleCount_nullSafe() {
        List<CategoryTreeVO> tree = buildTree(node(1L, 0L, 1), node(2L, 1L, 4));
        CategoryTreeVO child = childrenOf(tree.get(0)).get(0);
        child.setArticleCount(null);
        assertEquals(1, CategoryServiceImpl.accumulateArticleCount(tree.get(0)));
        assertEquals(0, CategoryServiceImpl.accumulateArticleCount(null));
    }
}
