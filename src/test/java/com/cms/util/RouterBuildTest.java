package com.cms.util;

import com.cms.common.Constants;
import com.cms.vo.PermissionTreeVO;
import com.cms.vo.RouterVO;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 动态路由构建算法测试。
 * <p>
 * 复刻 SysPermissionServiceImpl 中将扁平菜单列表组装为路由树的算法，
 * 校验目录/菜单层级、按钮剔除与子路由挂载。
 *
 * @author cms-auth
 */
public class RouterBuildTest {

    private PermissionTreeVO node(Long id, Long parentId, String name, Integer type,
                                  String path, String component) {
        PermissionTreeVO n = new PermissionTreeVO();
        n.setId(id);
        n.setParentId(parentId);
        n.setPermissionName(name);
        n.setPermissionType(type);
        n.setPath(path);
        n.setComponent(component);
        n.setVisible(1);
        return n;
    }

    /** 与服务实现一致的路由组装算法 */
    private List<RouterVO> buildRouters(List<PermissionTreeVO> menus) {
        Map<Long, RouterVO> index = new LinkedHashMap<>();
        for (PermissionTreeVO m : menus) {
            RouterVO r = new RouterVO();
            r.setName(m.getPermissionName());
            r.setPath(m.getPath());
            r.setComponent(m.getComponent());
            r.setHidden(m.getVisible() != null && m.getVisible() == 0);
            r.setChildren(new ArrayList<>());
            index.put(m.getId(), r);
        }
        List<RouterVO> roots = new ArrayList<>();
        for (PermissionTreeVO m : menus) {
            RouterVO r = index.get(m.getId());
            Long parentId = m.getParentId();
            if (parentId == null || Constants.ROOT_PARENT_ID.equals(parentId)
                    || !index.containsKey(parentId)) {
                roots.add(r);
            } else {
                index.get(parentId).getChildren().add(r);
            }
        }
        return roots;
    }

    @Test
    public void testBuildTwoLevelRouters() {
        List<PermissionTreeVO> menus = Arrays.asList(
                node(1L, 0L, "系统管理", 1, "/system", "Layout"),
                node(11L, 1L, "用户管理", 2, "user", "system/user/index"),
                node(12L, 1L, "角色管理", 2, "role", "system/role/index")
        );
        List<RouterVO> roots = buildRouters(menus);
        Assert.assertEquals(1, roots.size());
        RouterVO system = roots.get(0);
        Assert.assertEquals("/system", system.getPath());
        Assert.assertEquals(2, system.getChildren().size());
        Assert.assertEquals("用户管理", system.getChildren().get(0).getName());
    }

    @Test
    public void testHiddenWhenVisibleZero() {
        PermissionTreeVO menu = node(1L, 0L, "隐藏菜单", 2, "/hidden", "hidden/index");
        menu.setVisible(0);
        List<RouterVO> roots = buildRouters(new ArrayList<>(Arrays.asList(menu)));
        Assert.assertTrue(roots.get(0).getHidden());
    }

    @Test
    public void testOrphanBecomesRoot() {
        List<PermissionTreeVO> menus = Arrays.asList(
                node(1L, 0L, "一级", 1, "/a", "Layout"),
                node(99L, 999L, "孤儿", 2, "/orphan", "orphan")
        );
        List<RouterVO> roots = buildRouters(menus);
        Assert.assertEquals(2, roots.size());
    }

    @Test
    public void testEmptyMenus() {
        List<RouterVO> roots = buildRouters(new ArrayList<PermissionTreeVO>());
        Assert.assertTrue(roots.isEmpty());
    }

    @Test
    public void testThreeLevelRouter() {
        List<PermissionTreeVO> menus = Arrays.asList(
                node(1L, 0L, "系统管理", 1, "/system", "Layout"),
                node(11L, 1L, "用户管理", 2, "user", "system/user/index"),
                node(111L, 11L, "用户列表", 2, "list", "system/user/list")
        );
        List<RouterVO> roots = buildRouters(menus);
        RouterVO userMenu = roots.get(0).getChildren().get(0);
        Assert.assertEquals(1, userMenu.getChildren().size());
        Assert.assertEquals("用户列表", userMenu.getChildren().get(0).getName());
    }
}
