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
 * 通用树构建工具纯逻辑测试，验证权限三级树组装。
 *
 * @author cms-auth
 */
public class TreeUtilsTest {

    private PermissionTreeVO node(Long id, Long parentId, String name) {
        PermissionTreeVO node = new PermissionTreeVO();
        node.setId(id);
        node.setParentId(parentId);
        node.setPermissionName(name);
        node.setChildren(new ArrayList<>());
        return node;
    }

    @Test
    public void testBuildThreeLevelTree() {
        // 目录 0 -> 菜单 1 -> 按钮 2
        List<PermissionTreeVO> flat = Arrays.asList(
                node(10L, 0L, "系统管理"),
                node(11L, 10L, "用户管理"),
                node(111L, 11L, "新增用户")
        );
        List<PermissionTreeVO> tree = TreeUtils.buildTree(flat, Constants.ROOT_PARENT_ID);
        Assert.assertEquals(1, tree.size());
        PermissionTreeVO root = tree.get(0);
        Assert.assertEquals(Long.valueOf(10L), root.getId());
        Assert.assertEquals(1, root.getChildren().size());
        PermissionTreeVO menu = (PermissionTreeVO) root.getChildren().get(0);
        Assert.assertEquals(Long.valueOf(11L), menu.getId());
        Assert.assertEquals(1, menu.getChildren().size());
        PermissionTreeVO button = (PermissionTreeVO) menu.getChildren().get(0);
        Assert.assertEquals(Long.valueOf(111L), button.getId());
    }

    @Test
    public void testBuildEmptyTree() {
        List<PermissionTreeVO> tree = TreeUtils.buildTree(new ArrayList<PermissionTreeVO>(), 0L);
        Assert.assertNotNull(tree);
        Assert.assertTrue(tree.isEmpty());
    }

    @Test
    public void testCollectSubtreeIds() {
        List<PermissionTreeVO> flat = Arrays.asList(
                node(10L, 0L, "系统管理"),
                node(11L, 10L, "用户管理"),
                node(12L, 10L, "角色管理"),
                node(111L, 11L, "新增用户")
        );
        List<Long> ids = TreeUtils.collectSubtreeIds(flat, 10L);
        Assert.assertEquals(4, ids.size());
        Assert.assertTrue(ids.contains(11L));
        Assert.assertTrue(ids.contains(12L));
        Assert.assertTrue(ids.contains(111L));
    }

    @Test
    public void testOrphanNodeBecomesRoot() {
        // 父节点不存在时应作为顶层
        List<PermissionTreeVO> flat = Arrays.asList(
                node(20L, 999L, "孤立节点")
        );
        List<PermissionTreeVO> tree = TreeUtils.buildTree(flat, Constants.ROOT_PARENT_ID);
        Assert.assertEquals(1, tree.size());
        Assert.assertEquals(Long.valueOf(20L), tree.get(0).getId());
    }
}
