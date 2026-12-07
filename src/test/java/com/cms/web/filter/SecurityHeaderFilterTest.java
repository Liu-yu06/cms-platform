package com.cms.web.filter;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.springframework.mock.web.MockFilterConfig;
import org.springframework.mock.web.MockHttpServletResponse;

/**
 * 安全响应头过滤器单元测试。
 *
 * @author cms-team
 */
public class SecurityHeaderFilterTest {

    private SecurityHeaderFilter filter;

    @Before
    public void setUp() throws Exception {
        filter = new SecurityHeaderFilter();
        filter.init(new MockFilterConfig());
    }

    @Test
    public void testDefaultHeadersConfigured() {
        Assert.assertTrue(filter.configuredHeaders().containsKey("X-Content-Type-Options"));
        Assert.assertTrue(filter.configuredHeaders().containsKey("X-Frame-Options"));
    }

    @Test
    public void testHeadersAppliedToResponse() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(new org.springframework.mock.web.MockHttpServletRequest(), response,
                (req, res) -> { });
        Assert.assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
        Assert.assertEquals("SAMEORIGIN", response.getHeader("X-Frame-Options"));
    }

    @Test
    public void testXssProtectionHeader() {
        Assert.assertNotNull(filter.configuredHeaders().get("X-XSS-Protection"));
    }

    @Test
    public void testReferrerPolicyPresent() {
        Assert.assertTrue(filter.configuredHeaders().containsKey("Referrer-Policy"));
    }
}
