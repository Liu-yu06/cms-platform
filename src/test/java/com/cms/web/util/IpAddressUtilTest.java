package com.cms.web.util;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.mock.web.MockHttpServletRequest;

/**
 * IP 地址工具单元测试。
 *
 * @author cms-team
 */
public class IpAddressUtilTest {

    @Test
    public void testRemoteAddrFallback() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("192.168.1.10");
        Assert.assertEquals("192.168.1.10", IpAddressUtil.getClientIp(request));
    }

    @Test
    public void testForwardedForTakesPrecedence() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "203.0.113.5, 10.0.0.1");
        Assert.assertEquals("203.0.113.5", IpAddressUtil.getClientIp(request));
    }

    @Test
    public void testUnknownHeaderSkipped() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Forwarded-For", "unknown");
        request.setRemoteAddr("192.168.1.20");
        Assert.assertEquals("192.168.1.20", IpAddressUtil.getClientIp(request));
    }

    @Test
    public void testProxyClientIpHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Proxy-Client-IP", "198.51.100.7");
        Assert.assertEquals("198.51.100.7", IpAddressUtil.getClientIp(request));
    }

    @Test
    public void testIpv6LoopbackNormalized() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr("0:0:0:0:0:0:0:1");
        Assert.assertEquals("127.0.0.1", IpAddressUtil.getClientIp(request));
    }

    @Test
    public void testIsLocal() {
        Assert.assertTrue(IpAddressUtil.isLocal("127.0.0.1"));
        Assert.assertFalse(IpAddressUtil.isLocal("8.8.8.8"));
    }
}
