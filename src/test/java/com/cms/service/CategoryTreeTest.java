package com.cms.service;

import com.cms.common.utils.TreeUtils;
import com.cms.vo.CategoryTreeVO;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * 分类树构建单元测试。
 * <p>
 * 验证 TreeUtils.buildTree 与 CategoryTreeVO 适配接口的组装行为。
 *
 * @author cms-content
 */
public class CategoryTreeTest {

    /** 构造一个三级分类扁平列表 */
    private List<CategoryTreeVO> buildFlatTree() {
        List<CategoryTreeVO> list = new ArrayList<>();
        list.add(buildNode(1L, 0L, "技术学院"));
        list.add(buildNode(2L, 1L, "前端开发"));
        list.add(buildNode(3L, 1L, "后端开发"));
        list.add(buildNode(4L, 3L, "Java"));
        list.add(buildNode(5L, 0L, "产品运营"));
        return list;
    }

    private CategoryTreeVO buildNode(Long id, Long parentId, String name) {
        CategoryTreeVO node = new CategoryTreeVO();
        node.setId(id);
        node.setParentId(parentId);
        node.setCategoryName(name);
        return node;
    }

    /** 两级根节点正确分离 */
    @Test
    public void tree_twoRoots() {
        List<CategoryTreeVO> roots = TreeUtils.buildTree(buildFlatTree(), 0L);
        assertEquals(2, roots.size());
    }

    /** 一级节点挂两个子分类 */
    @Test
    public void tree_firstLevelChildren() {
        List<CategoryTreeVO> roots = TreeUtils.buildTree(buildFlatTree(), 0L);
        CategoryTreeVO tech = roots.get(0);
        assertEquals("技术学院", tech.getCategoryName());
        assertEquals(2, tech.getChildList().size());
    }

    /** 三级嵌套正确组装 */
    @Test
    public void tree_deepNest() {
        List<CategoryTreeVO> roots = TreeUtils.buildTree(buildFlatTree(), 0L);
        CategoryTreeVO tech = roots.get(0);
        CategoryTreeVO backend = tech.getChildList().get(1);
        assertEquals("后端开发", backend.getCategoryName());
        assertEquals(1, backend.getChildList().size());
        assertEquals("Java", backend.getChildList().get(0).getCategoryName());
    }

    /** 空列表返回空树 */
    @Test
    public void tree_emptyList() {
        List<CategoryTreeVO> roots = TreeUtils.buildTree(new ArrayList<>(), 0L);
        assertNotNull(roots);
        assertTrue(roots.isEmpty());
    }

    /** 收集子树 ID 深度优先 */
    @Test
    public void collectSubtreeIds() {
        List<Long> ids = TreeUtils.collectSubtreeIds(buildFlatTree(), 1L);
        assertEquals(4, ids.size());
        assertEquals(Long.valueOf(1L), ids.get(0));
        assertTrue(ids.contains(4L));
    }
}
