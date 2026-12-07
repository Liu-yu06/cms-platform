package com.cms.controller;

import com.cms.annotation.RequiresPermission;
import com.cms.controller.page.ContentPageController;
import com.cms.controller.page.CustomerPageController;
import com.cms.controller.page.HomePageController;
import com.cms.controller.page.MonitorPageController;
import com.cms.controller.page.SystemPageController;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 页面路由权限注解覆盖测试。
 * <p>
 * 页面控制器返回的是 JSP 视图，若方法上缺少 {@link RequiresPermission}，
 * 已登录用户便可通过直接输入地址打开无权限的页面外壳。
 */
public class PageControllerPermissionAnnotationTest {

    /**
     * 所有登录后即可访问、不绑定业务权限的页面方法。
     */
    private static final Set<String> PUBLIC_PAGE_METHODS = new HashSet<String>(Arrays.asList(
            HomePageController.class.getName() + ".login",
            HomePageController.class.getName() + ".home",
            HomePageController.class.getName() + ".root",
            HomePageController.class.getName() + ".rootEntry",
            HomePageController.class.getName() + ".profile"));

    private static final List<Class<?>> PAGE_CONTROLLERS = Arrays.<Class<?>>asList(
            ContentPageController.class, CustomerPageController.class,
            SystemPageController.class, MonitorPageController.class, HomePageController.class);

    /**
     * 页面控制器中声明了路由的方法个数，用于确认测试确实遍历到全部路由。
     */
    private static final int EXPECTED_ROUTE_COUNT = 42;

    @Test
    public void testEveryPageRouteDeclaresPermission() {
        int routeCount = 0;
        for (Class<?> controller : PAGE_CONTROLLERS) {
            for (Method method : controller.getDeclaredMethods()) {
                if (!Modifier.isPublic(method.getModifiers())
                        || method.getAnnotation(GetMapping.class) == null) {
                    continue;
                }
                routeCount++;
                String name = controller.getSimpleName() + "." + method.getName();
                if (PUBLIC_PAGE_METHODS.contains(controller.getName() + "." + method.getName())) {
                    Assert.assertNull("公共页面不应绑定业务权限：" + name,
                            method.getAnnotation(RequiresPermission.class));
                    continue;
                }
                RequiresPermission permission = method.getAnnotation(RequiresPermission.class);
                Assert.assertNotNull("页面路由缺少权限注解：" + name, permission);
                Assert.assertEquals("页面路由应只声明一个权限：" + name, 1, permission.value().length);
                Assert.assertFalse("权限标识不能为空：" + name, permission.value()[0].trim().isEmpty());
            }
        }
        Assert.assertEquals(EXPECTED_ROUTE_COUNT, routeCount);
    }

    @Test
    public void testListDetailAndFormPagesUseMatchingPermission() throws Exception {
        Assert.assertEquals("content:article:list", permissionOf(ContentPageController.class,
                "articleDetail", Long.class, org.springframework.ui.Model.class));
        Assert.assertEquals("content:article:add", permissionOf(ContentPageController.class,
                "newArticleForm"));
        Assert.assertEquals("content:article:edit", permissionOf(ContentPageController.class,
                "editArticleForm", Long.class, org.springframework.ui.Model.class));
        Assert.assertEquals("content:article:history", permissionOf(ContentPageController.class,
                "articleHistory", Long.class, org.springframework.ui.Model.class));
        Assert.assertEquals("customer:record:list", permissionOf(CustomerPageController.class,
                "recordDetail", Long.class, org.springframework.ui.Model.class));
        Assert.assertEquals("customer:customer:add", permissionOf(CustomerPageController.class,
                "newCustomerForm"));
        Assert.assertEquals("system:user:edit", permissionOf(SystemPageController.class,
                "editUserForm", Long.class, org.springframework.ui.Model.class));
        Assert.assertEquals("system:role:list", permissionOf(SystemPageController.class,
                "roleDetail", Long.class, org.springframework.ui.Model.class));
        Assert.assertEquals("monitor:dashboard:list", permissionOf(HomePageController.class,
                "dashboard", org.springframework.ui.Model.class));
    }

    @Test
    public void testPagePermissionsExistInInitData() throws IOException {
        Set<String> codes = permissionCodesFromInitSql();
        Assert.assertFalse("未从 init.sql 读取到权限标识", codes.isEmpty());
        for (String code : pagePermissionCodes()) {
            Assert.assertTrue("页面声明的权限在 init.sql 中不存在：" + code, codes.contains(code));
        }
    }

    /**
     * 读取页面控制器上声明的全部权限标识。
     */
    private Set<String> pagePermissionCodes() {
        Set<String> codes = new HashSet<String>();
        for (Class<?> controller : PAGE_CONTROLLERS) {
            for (Method method : controller.getDeclaredMethods()) {
                RequiresPermission permission = method.getAnnotation(RequiresPermission.class);
                if (permission != null) {
                    codes.addAll(Arrays.asList(permission.value()));
                }
            }
        }
        return codes;
    }

    /**
     * 从 sql/init.sql 的权限初始数据中提取权限标识。
     */
    private Set<String> permissionCodesFromInitSql() throws IOException {
        Path path = Paths.get("sql", "init.sql");
        Assert.assertTrue("找不到初始化脚本：" + path.toAbsolutePath(), Files.exists(path));
        String sql = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
        Matcher matcher = Pattern.compile("^\\(\\s*\\d+,\\s*'[^']*',\\s*\\d+,\\s*'([a-z]+:[a-z]+:[a-z]+)'",
                Pattern.MULTILINE).matcher(sql);
        Set<String> codes = new HashSet<String>();
        while (matcher.find()) {
            codes.add(matcher.group(1));
        }
        return codes;
    }

    /**
     * 取指定页面方法上的权限标识。
     */
    private String permissionOf(Class<?> controller, String methodName, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        RequiresPermission permission = controller.getMethod(methodName, parameterTypes)
                .getAnnotation(RequiresPermission.class);
        Assert.assertNotNull(controller.getSimpleName() + "." + methodName + " 缺少权限注解", permission);
        return permission.value()[0];
    }

    /**
     * 供其他测试复用的页面控制器清单。
     */
    static List<Class<?>> pageControllers() {
        return new ArrayList<Class<?>>(PAGE_CONTROLLERS);
    }
}
