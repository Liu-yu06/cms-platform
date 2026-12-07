package com.cms.common;

import com.cms.common.utils.DateUtils;
import org.junit.Assert;
import org.junit.Test;

import java.util.Date;

/**
 * 日期工具与系统常量纯逻辑测试。
 *
 * @author cms-auth
 */
public class ConstantsAndDateTest {

    @Test
    public void testFormatDateTime() {
        Date date = DateUtils.parseDateTime("2026-11-03 10:20:30");
        Assert.assertNotNull(date);
        String formatted = DateUtils.formatDateTime(date);
        Assert.assertEquals("2026-11-03 10:20:30", formatted);
    }

    @Test
    public void testAddDays() {
        Date base = DateUtils.parseDateTime("2026-11-03 00:00:00");
        Date later = DateUtils.addDays(base, 2);
        Assert.assertEquals("2026-11-05 00:00:00", DateUtils.formatDateTime(later));
    }

    @Test
    public void testStartOfDay() {
        Date d = DateUtils.parseDateTime("2026-11-03 15:30:45");
        Date start = DateUtils.startOfDay(d);
        Assert.assertEquals("2026-11-03 00:00:00", DateUtils.formatDateTime(start));
    }

    @Test
    public void testEndOfDay() {
        Date d = DateUtils.parseDateTime("2026-11-03 15:30:45");
        Date end = DateUtils.endOfDay(d);
        Assert.assertEquals("2026-11-03 23:59:59", DateUtils.formatDateTime(end).substring(0, 19));
    }

    @Test
    public void testConstantsSessionKeys() {
        Assert.assertEquals("CMS_CURRENT_LOGIN_USER", Constants.SESSION_USER_KEY);
        Assert.assertEquals("CMS_PERMISSION_CODE_SET", Constants.SESSION_PERMISSION_KEY);
        Assert.assertEquals("CMS_ROLE_CODE_SET", Constants.SESSION_ROLE_KEY);
    }

    @Test
    public void testConstantsAdminAndWildcard() {
        Assert.assertEquals("admin", Constants.SUPER_ADMIN_ROLE);
        Assert.assertEquals("*:*:*", Constants.ALL_PERMISSION);
    }

    @Test
    public void testConstantsStatus() {
        Assert.assertEquals(Integer.valueOf(1), Constants.STATUS_ENABLE);
        Assert.assertEquals(Integer.valueOf(0), Constants.STATUS_DISABLE);
        Assert.assertEquals(Long.valueOf(0L), Constants.ROOT_PARENT_ID);
    }

    @Test
    public void testDateParseNull() {
        Assert.assertNull(DateUtils.parseDateTime(null));
    }
}
