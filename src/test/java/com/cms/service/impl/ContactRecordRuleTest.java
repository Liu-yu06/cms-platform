package com.cms.service.impl;

import org.junit.Assert;
import org.junit.Test;

/**
 * 跟进记录规则测试。
 *
 * @author cms-customer-domain
 */
public class ContactRecordRuleTest {

    @Test
    public void testTruncateShortContent() {
        String content = "简短内容";
        Assert.assertEquals(content, ContactRecordServiceImpl.truncateSummary(content));
    }

    @Test
    public void testTruncateNullContent() {
        Assert.assertNull(ContactRecordServiceImpl.truncateSummary(null));
    }

    @Test
    public void testTruncateLongContent() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            builder.append("字");
        }
        String result = ContactRecordServiceImpl.truncateSummary(builder.toString());
        Assert.assertEquals(63, result.length());
        Assert.assertTrue(result.endsWith("..."));
    }

    @Test
    public void testTruncateExactly60() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 60; i++) {
            builder.append("a");
        }
        String result = ContactRecordServiceImpl.truncateSummary(builder.toString());
        Assert.assertEquals(60, result.length());
    }
}
