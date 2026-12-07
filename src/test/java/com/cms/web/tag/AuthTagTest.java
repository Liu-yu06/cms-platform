package com.cms.web.tag;

import com.cms.common.SessionUser;
import com.cms.common.UserContext;
import org.junit.After;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.mock.web.MockPageContext;

import javax.servlet.jsp.JspContext;
import javax.servlet.jsp.tagext.JspFragment;
import java.io.Writer;
import java.util.HashSet;

/**
 * 权限控制标签单元测试。
 */
public class AuthTagTest {

    @After
    public void tearDown() {
        UserContext.clear();
    }

    /**
     * 以给定的权限集合登录。
     */
    private void login(String... permissions) {
        SessionUser user = new SessionUser();
        user.setUserId(1L);
        user.setUsername("tester");
        HashSet<String> owned = new HashSet<String>();
        for (String permission : permissions) {
            owned.add(permission);
        }
        user.setPermissions(owned);
        UserContext.setContext(user);
    }

    /**
     * 执行标签，返回标签体是否被输出。
     */
    private boolean render(String permission) throws Exception {
        final MockPageContext pageContext = new MockPageContext();
        final boolean[] invoked = new boolean[1];
        AuthTag tag = new AuthTag();
        tag.setJspContext(pageContext);
        tag.setJspBody(new JspFragment() {
            @Override
            public void invoke(Writer out) {
                invoked[0] = true;
            }

            @Override
            public JspContext getJspContext() {
                return pageContext;
            }
        });
        tag.setPermission(permission);
        tag.doTag();
        return invoked[0];
    }

    @Test
    public void testBodyRenderedWhenPermissionOwned() throws Exception {
        login("system:user:list");
        Assert.assertTrue(render("system:user:list"));
    }

    @Test
    public void testBodySkippedWhenPermissionMissing() throws Exception {
        login("content:article:list");
        Assert.assertFalse(render("system:user:list"));
    }

    @Test
    public void testAnyPermissionMatches() throws Exception {
        login("system:role:list");
        Assert.assertTrue(render("system:user:list, system:role:list , system:permission:list"));
    }

    @Test
    public void testBodySkippedWhenNoMatchAmongCandidates() throws Exception {
        login("content:article:list");
        Assert.assertFalse(render("system:user:list,system:role:list"));
    }

    @Test
    public void testBodySkippedWhenNotLoggedIn() throws Exception {
        Assert.assertFalse(render("system:user:list"));
    }

    @Test
    public void testBlankPermissionRendersNothing() throws Exception {
        login("system:user:list");
        Assert.assertFalse(render(""));
        Assert.assertFalse(render("  "));
        Assert.assertFalse(render(null));
    }
}
