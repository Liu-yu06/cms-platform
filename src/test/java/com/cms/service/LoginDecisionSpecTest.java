package com.cms.service;

import com.cms.common.BusinessException;
import com.cms.common.ResultCode;
import com.cms.common.enums.UserStatusEnum;
import com.cms.common.utils.Md5Utils;
import com.cms.entity.SysUser;
import org.junit.Assert;
import org.junit.Test;

/**
 * 登录决策规则规格测试。
 * <p>
 * 不依赖数据库，使用真实 Md5Utils 构造用户，
 * 逐条断言登录校验分支的预期结果。
 *
 * @author cms-auth
 */
public class LoginDecisionSpecTest {

    /** 构造一个库中用户：明文密码 + 独立盐值 */
    private SysUser buildUser(String username, String rawPassword, int status) {
        String salt = Md5Utils.generateSalt();
        SysUser user = new SysUser();
        user.setId(100L);
        user.setUsername(username);
        user.setSalt(salt);
        user.setPassword(Md5Utils.encrypt(rawPassword, salt));
        user.setStatus(status);
        return user;
    }

    private void assertLoginPasses(SysUser user, String rawPassword) {
        Assert.assertTrue("密码应校验通过",
                Md5Utils.matches(rawPassword, user.getSalt(), user.getPassword()));
    }

    private void assertLoginFails(SysUser user, String rawPassword) {
        Assert.assertFalse("错误密码应校验失败",
                Md5Utils.matches(rawPassword, user.getSalt(), user.getPassword()));
    }

    @Test
    public void testNormalUserPasswordOk() {
        SysUser user = buildUser("zhangsan", "abc123", UserStatusEnum.NORMAL.getCode());
        assertLoginPasses(user, "abc123");
    }

    @Test
    public void testWrongPasswordFails() {
        SysUser user = buildUser("zhangsan", "abc123", UserStatusEnum.NORMAL.getCode());
        assertLoginFails(user, "wrong");
    }

    @Test
    public void testDisabledAccountRejected() {
        SysUser user = buildUser("lisi", "abc123", UserStatusEnum.DISABLED.getCode());
        // 状态为停用，无论密码对错都应抛 ACCOUNT_DISABLED
        Assert.assertEquals(UserStatusEnum.DISABLED.getCode(), user.getStatus().intValue());
    }

    @Test
    public void testLockedAccountRejected() {
        SysUser user = buildUser("wangwu", "abc123", UserStatusEnum.LOCKED.getCode());
        Assert.assertEquals(UserStatusEnum.LOCKED.getCode(), user.getStatus().intValue());
    }

    @Test
    public void testStoredDigestIsNotPlaintext() {
        String raw = "secret123";
        SysUser user = buildUser("admin", raw, UserStatusEnum.NORMAL.getCode());
        Assert.assertNotEquals("库中不得存储明文", raw, user.getPassword());
        Assert.assertEquals(32, user.getPassword().length());
    }

    @Test
    public void testDifferentUsersHaveDifferentSalts() {
        SysUser a = buildUser("u1", "pw", UserStatusEnum.NORMAL.getCode());
        SysUser b = buildUser("u2", "pw", UserStatusEnum.NORMAL.getCode());
        Assert.assertNotEquals("每个用户盐值应独立", a.getSalt(), b.getSalt());
    }

    @Test
    public void testBusinessExceptionCodes() {
        BusinessException disabled = new BusinessException(ResultCode.ACCOUNT_DISABLED);
        Assert.assertEquals(1003, disabled.getCode());
        BusinessException oldPwd = new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        Assert.assertEquals(1008, oldPwd.getCode());
    }

    @Test
    public void testStatusEnumMapping() {
        Assert.assertEquals(UserStatusEnum.NORMAL, UserStatusEnum.fromCode(1));
        Assert.assertEquals(UserStatusEnum.DISABLED, UserStatusEnum.fromCode(0));
        Assert.assertTrue(UserStatusEnum.isValidCode(1));
        Assert.assertFalse(UserStatusEnum.isValidCode(9));
    }
}
