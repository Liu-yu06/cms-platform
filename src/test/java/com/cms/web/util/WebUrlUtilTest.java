package com.cms.web.util;

import org.junit.Assert;
import org.junit.Test;

/**
 * 重定向地址安全工具单元测试。
 *
 * @author cms-team
 */
public class WebUrlUtilTest {

    @Test
    public void testRelativePathIsInternal() {
        Assert.assertTrue(WebUrlUtil.isInternal("/home"));
        Assert.assertTrue(WebUrlUtil.isInternal("/dashboard?x=1"));
    }

    @Test
    public void testProtocolRelativeIsRejected() {
        Assert.assertFalse(WebUrlUtil.isInternal("//evil.com"));
        Assert.assertFalse(WebUrlUtil.isInternal("/\\evil.com"));
    }

    @Test
    public void testAbsoluteUrlIsRejected() {
        Assert.assertFalse(WebUrlUtil.isInternal("https://evil.com"));
    }

    @Test
    public void testNullAndEmptyRejected() {
        Assert.assertFalse(WebUrlUtil.isInternal(null));
        Assert.assertFalse(WebUrlUtil.isInternal(""));
    }

    @Test
    public void testSafeRedirectReturnsDefaultForInvalid() {
        Assert.assertEquals("/home", WebUrlUtil.safeRedirect("https://evil.com"));
        Assert.assertEquals("/home", WebUrlUtil.safeRedirect(null));
    }

    @Test
    public void testSafeRedirectKeepsValidPath() {
        Assert.assertEquals("/system/users", WebUrlUtil.safeRedirect("/system/users"));
    }
}
