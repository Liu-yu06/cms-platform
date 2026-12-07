package com.cms.web.token;

import org.junit.Assert;
import org.junit.Test;
import org.springframework.mock.web.MockHttpSession;

/**
 * 表单令牌持有器单元测试。
 * <p>
 * 基于 MockHttpSession 验证签发、消费一次性、重放拒绝与重复令牌隔离。
 *
 * @author cms-team
 */
public class FormTokenHolderTest {

    @Test
    public void testIssueProducesNonEmptyToken() {
        MockHttpSession session = new MockHttpSession();
        String token = FormTokenHolder.issue(session);
        Assert.assertNotNull(token);
        Assert.assertFalse(token.isEmpty());
    }

    @Test
    public void testTokenHasExpectedLength() {
        MockHttpSession session = new MockHttpSession();
        String token = FormTokenHolder.issue(session);
        Assert.assertEquals(32, token.length());
    }

    @Test
    public void testConsumeValidToken() {
        MockHttpSession session = new MockHttpSession();
        String token = FormTokenHolder.issue(session);
        Assert.assertTrue(FormTokenHolder.consume(session, token));
    }

    @Test
    public void testTokenCannotBeReused() {
        MockHttpSession session = new MockHttpSession();
        String token = FormTokenHolder.issue(session);
        Assert.assertTrue(FormTokenHolder.consume(session, token));
        Assert.assertFalse(FormTokenHolder.consume(session, token));
    }

    @Test
    public void testUnknownTokenRejected() {
        MockHttpSession session = new MockHttpSession();
        Assert.assertFalse(FormTokenHolder.consume(session, "fake-token"));
    }

    @Test
    public void testNullAndEmptyTokenRejected() {
        MockHttpSession session = new MockHttpSession();
        Assert.assertFalse(FormTokenHolder.consume(session, null));
        Assert.assertFalse(FormTokenHolder.consume(session, ""));
    }

    @Test
    public void testMultipleTokensAreIndependent() {
        MockHttpSession session = new MockHttpSession();
        String first = FormTokenHolder.issue(session);
        String second = FormTokenHolder.issue(session);
        Assert.assertNotEquals(first, second);
        Assert.assertEquals(2, FormTokenHolder.outstanding(session));
        Assert.assertTrue(FormTokenHolder.consume(session, first));
        Assert.assertEquals(1, FormTokenHolder.outstanding(session));
        Assert.assertTrue(FormTokenHolder.consume(session, second));
        Assert.assertEquals(0, FormTokenHolder.outstanding(session));
    }

    @Test
    public void testTokensAreRandomlyDistinct() {
        MockHttpSession session = new MockHttpSession();
        String token = FormTokenHolder.issue(session);
        MockHttpSession another = new MockHttpSession();
        String other = FormTokenHolder.issue(another);
        Assert.assertNotEquals(token, other);
    }

    @Test
    public void testClearRemovesAllTokens() {
        MockHttpSession session = new MockHttpSession();
        FormTokenHolder.issue(session);
        FormTokenHolder.clear(session);
        Assert.assertEquals(0, FormTokenHolder.outstanding(session));
    }
}
