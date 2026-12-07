package com.cms.web.tag;

import org.junit.Assert;
import org.junit.Test;

/**
 * HTML 转义标签单元测试。
 * <p>
 * 覆盖空值、单字符、组合脚本与中文等场景，确保服务端渲染输出不被浏览器解析为脚本。
 *
 * @author cms-team
 */
public class HtmlEscapeTagTest {

    @Test
    public void testNullReturnsEmpty() {
        Assert.assertEquals("", HtmlEscapeTag.escape(null));
    }

    @Test
    public void testEmptyStringUnchanged() {
        Assert.assertEquals("", HtmlEscapeTag.escape(""));
    }

    @Test
    public void testPlainTextUnchanged() {
        Assert.assertEquals("普通文本内容", HtmlEscapeTag.escape("普通文本内容"));
    }

    @Test
    public void testAngleBracketsEscaped() {
        String input = "<div>";
        Assert.assertEquals("&lt;div&gt;", HtmlEscapeTag.escape(input));
    }

    @Test
    public void testAmpersandEscaped() {
        Assert.assertEquals("a&amp;b", HtmlEscapeTag.escape("a&b"));
    }

    @Test
    public void testQuotesEscaped() {
        Assert.assertEquals("&quot;", HtmlEscapeTag.escape("\""));
        Assert.assertEquals("&#39;", HtmlEscapeTag.escape("'"));
    }

    @Test
    public void testScriptFragmentNeutralized() {
        String payload = "<script>alert('x')</script>";
        String escaped = HtmlEscapeTag.escape(payload);
        Assert.assertFalse(escaped.contains("<script>"));
        Assert.assertTrue(escaped.contains("&lt;script&gt;"));
        Assert.assertTrue(escaped.contains("&#39;"));
    }

    @Test
    public void testMixedChineseAndSymbols() {
        String input = "标题<副标题>&备注";
        String escaped = HtmlEscapeTag.escape(input);
        Assert.assertEquals("标题&lt;副标题&gt;&amp;备注", escaped);
    }

    @Test
    public void testRepeatedSpecialChars() {
        String input = "&&<<>>";
        String escaped = HtmlEscapeTag.escape(input);
        Assert.assertEquals("&amp;&amp;&lt;&lt;&gt;&gt;", escaped);
    }

    @Test
    public void testRoundTripDoesNotIntroduceBrackets() {
        String input = "<a href=\"x\">link</a>";
        String escaped = HtmlEscapeTag.escape(input);
        Assert.assertFalse(escaped.contains("<"));
        Assert.assertFalse(escaped.contains(">"));
    }
}
