package com.cms.util;

import com.cms.common.Constants;
import com.cms.common.utils.TreeUtils;
import com.cms.vo.PermissionTreeVO;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 权限三级树（目录/菜单/按钮）构建综合测试。
 * <p>
 * 构造贴近真实菜单的扁平数据，验证 TreeUtils 组装出的层级、
 * 兄弟节点数量与子树 ID 收集结果。
 *
 * @author cms-auth
 */
public class PermissionTreeBuildTest {

    private PermissionTreeVO node(Long id, Long parentId, String name, Integer sortNo) {
        PermissionTreeVO node = new PermissionTreeVO();
        node.setId(id);
        node.setParentId(parentId);
        node.setPermissionName(name);
        node.setSortNo(sortNo);
        node.setChildren(new ArrayList<>());
        return node;
    }

    private List<PermissionTreeVO> realisticFlat() {
        return Arrays.asList(
                node(1L, 0L, "系统管理", 1),
                node(2L, 0L, "内容管理", 2),
                node(11L, 1L, "用户管理", 1),
                node(12L, 1L, "角色管理", 2),
                node(111L, 11L, "用户新增", 1),
                node(112L, 11L, "用户删除", 2),
                node(21L, 2L, "文章列表", 1),
                node(211L, 21L, "文章发布", 1)
        );
    }

    @Test
    public void testTwoRoots() {
        List<PermissionTreeVO> tree = TreeUtils.buildTree(realisticFlat(), Constants.ROOT_PARENT_ID);
        Assert.assertEquals(2, tree.size());
    }

    @Test
    public void testSystemManagementChildren() {
        List<PermissionTreeVO> tree = TreeUtils.buildTree(realisticFlat(), Constants.ROOT_PARENT_ID);
        PermissionTreeVO system = tree.get(0);
        Assert.assertEquals("系统管理", system.getPermissionName());
        Assert.assertEquals(2, system.getChildren().size());
    }

    @Test
    public void testButtonLevelNesting() {
        List<PermissionTreeVO> tree = TreeUtils.buildTree(realisticFlat(), Constants.ROOT_PARENT_ID);
        PermissionTreeVO system = tree.get(0);
        PermissionTreeVO userMenu = (PermissionTreeVO) system.getChildren().get(0);
        Assert.assertEquals("用户管理", userMenu.getPermissionName());
        Assert.assertEquals(2, userMenu.getChildren().size());
        PermissionTreeVO firstButton = (PermissionTreeVO) userMenu.getChildren().get(0);
        Assert.assertEquals("用户新增", firstButton.getPermissionName());
    }

    @Test
    public void testCollectSubtreeWholeSystem() {
        List<Long> ids = TreeUtils.collectSubtreeIds(realisticFlat(), 1L);
        // 系统管理(1) + 用户管理(11) + 角色管理(12) + 用户新增(111) + 用户删除(112)
        Assert.assertEquals(5, ids.size());
        Assert.assertTrue(ids.contains(12L));
        Assert.assertTrue(ids.contains(111L));
    }

    @Test
    public void testCollectSubtreeContentBranch() {
        List<Long> ids = TreeUtils.collectSubtreeIds(realisticFlat(), 21L);
        Assert.assertEquals(2, ids.size());
        Assert.assertTrue(ids.contains(211L));
    }

    @Test
    public void testNullChildrenHandled() {
        PermissionTreeVO orphan = node(99L, 0L, "孤立", 1);
        List<PermissionTreeVO> tree = TreeUtils.buildTree(
                new ArrayList<>(Arrays.asList(orphan)), Constants.ROOT_PARENT_ID);
        Assert.assertEquals(1, tree.size());
        Assert.assertNotNull(tree.get(0).getChildren());
    }
}
