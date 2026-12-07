package com.cms.web.tag;

import org.junit.Assert;
import org.junit.Test;

/**
 * 面包屑标签单元测试。
 * <p>
 * 标签的渲染字符串由内部方法产出，这里通过反射调用 render 验证层级拆分，
 * 避免依赖完整 JSP 容器。
 *
 * @author cms-team
 */
public class BreadcrumbTagTest {

    private String render(String levels) throws Exception {
        BreadcrumbTag tag = new BreadcrumbTag();
        tag.setLevels(levels);
        java.lang.reflect.Method method = BreadcrumbTag.class.getDeclaredMethod("render");
        method.setAccessible(true);
        return (String) method.invoke(tag);
    }

    @Test
    public void testRendersAllLevels() throws Exception {
        String html = render("系统管理/用户管理");
        Assert.assertTrue(html.contains("系统管理"));
        Assert.assertTrue(html.contains("用户管理"));
    }

    @Test
    public void testLastLevelMarkedCurrent() throws Exception {
        String html = render("系统管理/用户管理");
        Assert.assertTrue(html.contains("current-crumb"));
    }

    @Test
    public void testSeparatorPresent() throws Exception {
        String html = render("内容/文章/编辑");
        Assert.assertTrue(html.contains("separator"));
    }

    @Test
    public void testEmptyLevelsProducesEmptyContainer() throws Exception {
        String html = render("");
        Assert.assertTrue(html.contains("breadcrumb"));
    }
}
