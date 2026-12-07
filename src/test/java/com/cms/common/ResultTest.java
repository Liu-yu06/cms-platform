package com.cms.common;

import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

/**
 * 统一响应与分页结果纯逻辑测试。
 *
 * @author cms-auth
 */
public class ResultTest {

    @Test
    public void testSuccess() {
        Result<String> result = Result.success("data");
        Assert.assertTrue(result.isSuccess());
        Assert.assertEquals(200, result.getCode());
        Assert.assertEquals("data", result.getData());
    }

    @Test
    public void testError() {
        Result<Void> result = Result.error(ResultCode.UNAUTHORIZED);
        Assert.assertFalse(result.isSuccess());
        Assert.assertEquals(401, result.getCode());
    }

    @Test
    public void testErrorCustomMessage() {
        Result<Void> result = Result.error(ResultCode.LOGIN_FAILED, "账号或密码错误");
        Assert.assertEquals(1002, result.getCode());
        Assert.assertEquals("账号或密码错误", result.getMessage());
    }

    @Test
    public void testPageResultOf() {
        List<String> records = new ArrayList<>();
        records.add("a");
        records.add("b");
        records.add("c");
        PageResult<String> page = new PageResult<>(25, 2, 10, records);
        Assert.assertEquals(25L, page.getTotal());
        Assert.assertEquals(3, page.getList().size());
        Assert.assertEquals(3, page.getPages());
    }

    @Test
    public void testBusinessException() {
        BusinessException ex = new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        Assert.assertEquals(1008, ex.getCode());
        Assert.assertEquals(ResultCode.OLD_PASSWORD_ERROR.getMessage(), ex.getMessage());
    }

    @Test
    public void testBusinessExceptionCustom() {
        BusinessException ex = new BusinessException(ResultCode.PARAM_ERROR, "参数错误");
        Assert.assertEquals(400, ex.getCode());
    }
}
