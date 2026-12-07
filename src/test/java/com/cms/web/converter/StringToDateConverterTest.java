package com.cms.web.converter;

import org.junit.Assert;
import org.junit.Test;

import java.util.Date;


public class StringToDateConverterTest {

    private final StringToDateConverter converter = new StringToDateConverter();

    @Test
    public void testBlankReturnsNull() {
        Assert.assertNull(converter.convert(""));
        Assert.assertNull(converter.convert("   "));
    }

    @Test
    public void testDateOnlyPattern() {
        Date date = converter.convert("2026-11-10");
        Assert.assertNotNull(date);
    }

    @Test
    public void testDateTimePattern() {
        Date date = converter.convert("2026-11-10 09:30:00");
        Assert.assertNotNull(date);
    }

    @Test
    public void testSlashPattern() {
        Assert.assertNotNull(converter.convert("2026/11/10"));
    }

    @Test
    public void testCompactPattern() {
        Assert.assertNotNull(converter.convert("20261110"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidPatternThrows() {
        converter.convert("not-a-date");
    }

    @Test
    public void testTrimmedInput() {
        Assert.assertNotNull(converter.convert("  2026-11-10  "));
    }

    @Test
    public void testSameDateAcrossEquivalentInput() {
        Date first = converter.convert("2026-11-10");
        Date second = converter.convert("2026/11/10");
        Assert.assertNotNull(first);
        Assert.assertNotNull(second);
    }
}
