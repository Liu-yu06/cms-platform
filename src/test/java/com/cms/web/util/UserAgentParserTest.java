package com.cms.web.util;

import org.junit.Assert;
import org.junit.Test;

/**
 * User-Agent 解析器单元测试。
 *
 * @author cms-team
 */
public class UserAgentParserTest {

    private static final String CHROME_WIN10 =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120.0 Safari/537.36";

    private static final String SAFARI_MAC =
            "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 Safari/605.1.15";

    private static final String FIREFOX_WIN7 =
            "Mozilla/5.0 (Windows NT 6.1; rv:115.0) Gecko/20100101 Firefox/115.0";

    private static final String ANDROID_CHROME =
            "Mozilla/5.0 (Linux; Android 13; Mobile) AppleWebKit/537.36 Chrome/119.0 Mobile Safari/537.36";

    @Test
    public void testWindows10() {
        Assert.assertEquals("Windows 10/11", UserAgentParser.parseOs(CHROME_WIN10));
    }

    @Test
    public void testChrome() {
        Assert.assertEquals("Chrome", UserAgentParser.parseBrowser(CHROME_WIN10));
    }

    @Test
    public void testMacOs() {
        Assert.assertEquals("macOS", UserAgentParser.parseOs(SAFARI_MAC));
    }

    @Test
    public void testSafari() {
        Assert.assertEquals("Safari", UserAgentParser.parseBrowser(SAFARI_MAC));
    }

    @Test
    public void testWindows7() {
        Assert.assertEquals("Windows 7", UserAgentParser.parseOs(FIREFOX_WIN7));
    }

    @Test
    public void testFirefox() {
        Assert.assertEquals("Firefox", UserAgentParser.parseBrowser(FIREFOX_WIN7));
    }

    @Test
    public void testAndroidAndMobile() {
        Assert.assertEquals("Android", UserAgentParser.parseOs(ANDROID_CHROME));
        Assert.assertTrue(UserAgentParser.isMobile(ANDROID_CHROME));
    }

    @Test
    public void testDesktopIsNotMobile() {
        Assert.assertFalse(UserAgentParser.isMobile(CHROME_WIN10));
    }

    @Test
    public void testNullAndUnknown() {
        Assert.assertEquals("未知系统", UserAgentParser.parseOs(null));
        Assert.assertEquals("未知浏览器", UserAgentParser.parseBrowser(""));
    }
}
