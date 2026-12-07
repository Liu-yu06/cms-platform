package com.cms.common;

import org.junit.Assert;
import org.junit.Test;

/**
 * 数据范围参数 SQL 片段生成测试。
 *
 * @author cms-team
 */
public class DataScopeParamTest {

    @Test
    public void testAllScopeReturnsEmpty() {
        DataScopeParam param = new DataScopeParam();
        param.setScopeType(DataScopeParam.ScopeType.ALL);
        Assert.assertEquals("", param.buildSqlFragment());
    }

    @Test
    public void testSelfScopeWithAlias() {
        DataScopeParam param = new DataScopeParam();
        param.setScopeType(DataScopeParam.ScopeType.SELF);
        param.setUserId(7L);
        param.setUserAlias("u");
        param.setUserField("id");
        param.setEnableSelf(true);
        String sql = param.buildSqlFragment();
        Assert.assertTrue(sql.contains("u.id = 7"));
        Assert.assertTrue(sql.startsWith(" AND "));
    }

    @Test
    public void testSelfScopeWithoutAlias() {
        DataScopeParam param = new DataScopeParam();
        param.setScopeType(DataScopeParam.ScopeType.SELF);
        param.setUserId(3L);
        param.setUserAlias("");
        param.setUserField("create_by");
        param.setEnableSelf(true);
        Assert.assertTrue(param.buildSqlFragment().contains("create_by = 3"));
    }

    @Test
    public void testDeptScopeUsesDeptCondition() {
        DataScopeParam param = new DataScopeParam();
        param.setScopeType(DataScopeParam.ScopeType.DEPT);
        param.setDeptId(9L);
        param.setDeptAlias("d");
        param.setDeptField("dept_id");
        param.setEnableSelf(true);
        Assert.assertTrue(param.buildSqlFragment().contains("d.dept_id = 9"));
    }

    @Test
    public void testDeptScopeWithoutDeptFallsBackToSelf() {
        DataScopeParam param = new DataScopeParam();
        param.setScopeType(DataScopeParam.ScopeType.DEPT);
        param.setDeptId(null);
        param.setUserId(5L);
        param.setUserAlias("u");
        param.setUserField("id");
        param.setEnableSelf(true);
        Assert.assertTrue(param.buildSqlFragment().contains("u.id = 5"));
    }

    @Test(expected = BusinessException.class)
    public void testIllegalIdentifierRejected() {
        DataScopeParam param = new DataScopeParam();
        param.setScopeType(DataScopeParam.ScopeType.SELF);
        param.setUserId(1L);
        param.setUserAlias("u; DROP TABLE x");
        param.setUserField("id");
        param.setEnableSelf(true);
        param.buildSqlFragment();
    }

    @Test
    public void testHolderThreadLocal() {
        DataScopeParam param = new DataScopeParam();
        param.setScopeType(DataScopeParam.ScopeType.SELF);
        DataScopeHolder.set(param);
        Assert.assertTrue(DataScopeHolder.hasScope());
        DataScopeHolder.clear();
        Assert.assertFalse(DataScopeHolder.hasScope());
        Assert.assertEquals("", DataScopeHolder.sqlFragment());
    }
}
