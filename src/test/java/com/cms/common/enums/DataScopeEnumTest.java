package com.cms.common.enums;

import org.junit.Assert;
import org.junit.Test;

/**
 * 数据范围枚举测试。
 *
 * @author cms-team
 */
public class DataScopeEnumTest {

    @Test
    public void testFromCode() {
        Assert.assertEquals(DataScopeEnum.ALL, DataScopeEnum.fromCode(1));
        Assert.assertEquals(DataScopeEnum.DEPT, DataScopeEnum.fromCode(2));
        Assert.assertEquals(DataScopeEnum.SELF, DataScopeEnum.fromCode(3));
        Assert.assertNull(DataScopeEnum.fromCode(null));
        Assert.assertNull(DataScopeEnum.fromCode(99));
    }

    @Test
    public void testIsValidCode() {
        Assert.assertTrue(DataScopeEnum.isValidCode(1));
        Assert.assertTrue(DataScopeEnum.isValidCode(3));
        Assert.assertFalse(DataScopeEnum.isValidCode(0));
        Assert.assertFalse(DataScopeEnum.isValidCode(null));
    }

    @Test
    public void testLabels() {
        Assert.assertEquals("全部数据", DataScopeEnum.ALL.getLabel());
        Assert.assertEquals("仅本人数据", DataScopeEnum.SELF.getLabel());
    }

    @Test
    public void testCodes() {
        Assert.assertEquals(1, DataScopeEnum.ALL.getCode());
        Assert.assertEquals(3, DataScopeEnum.SELF.getCode());
    }
}
