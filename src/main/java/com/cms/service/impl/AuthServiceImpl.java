package com.cms.service.impl;

import com.cms.common.BusinessException;
import com.cms.common.Constants;
import com.cms.common.LoginLockPolicy;
import com.cms.common.ResultCode;
import com.cms.common.SecurityUtils;
import com.cms.common.SessionUser;
import com.cms.common.enums.GenderEnum;
import com.cms.common.enums.UserStatusEnum;
import com.cms.common.utils.IpUtils;
import com.cms.common.utils.MaskUtils;
import com.cms.common.utils.Md5Utils;
import com.cms.common.utils.StringUtils;
import com.cms.dto.LoginDTO;
import com.cms.dto.PasswordUpdateDTO;
import com.cms.dto.RegisterDTO;
import com.cms.entity.SysUser;
import com.cms.mapper.SysUserMapper;
import com.cms.service.AuthService;
import com.cms.service.SysLoginLogService;
import com.cms.vo.LoginVO;
import com.cms.vo.UserVO;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * 认证服务实现。
 * <p>
 * 负责账号密码校验、算术验证码、会话构建与登录日志记录；
 * 密码一律加盐哈希校验，禁止明文存储与返回。
 *
 * @author cms-auth
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger LOGGER = Logger.getLogger(AuthServiceImpl.class);

    /** Session 中保存算术验证码答案的键 */
    private static final String CAPTCHA_SESSION_KEY = "CMS_CAPTCHA_ANSWER";

    /** 登录结果：成功 */
    private static final int LOGIN_SUCCESS = 0;

    /** 登录结果：失败 */
    private static final int LOGIN_FAIL = 1;

    private final SysUserMapper sysUserMapper;

    private final SysLoginLogService sysLoginLogService;

    /** 算术验证码随机数生成器 */
    private final Random random = new Random();

    public AuthServiceImpl(SysUserMapper sysUserMapper, SysLoginLogService sysLoginLogService) {
        this.sysUserMapper = sysUserMapper;
        this.sysLoginLogService = sysLoginLogService;
    }

    @Override
    public LoginVO login(LoginDTO dto, HttpServletRequest request) {
        HttpSession session = request.getSession();
        // 1. 先校验验证码，避免对未通过人机校验的请求做密码探测
        validateCaptcha(dto.getCaptcha(), session);

        String ip = IpUtils.getClientIp(request);
        String browser = parseBrowser(request);
        String os = parseOs(request);
        String username = dto.getUsername();

        // 2. 查询用户
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            recordFailLog(username, ip, browser, os, "用户名不存在");
            LOGGER.warn("登录失败：用户名不存在 -> " + username);
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        // 3. 账号状态校验
        Integer status = user.getStatus();
        if (status == null || UserStatusEnum.DISABLED.getCode() == status) {
            recordFailLog(username, ip, browser, os, "账号已被停用");
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }
        if (UserStatusEnum.LOCKED.getCode() == status) {
            recordFailLog(username, ip, browser, os, "账号已被锁定");
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED, "账号已被锁定，请联系管理员");
        }

        // 3.1 连续密码错误自动锁定：锁定期内即使密码正确也拒绝，并返回剩余时间
        Date now = new Date();
        if (LoginLockPolicy.isLocked(user.getLockTime(), now)) {
            int remain = LoginLockPolicy.remainingMinutes(user.getLockTime(), now);
            recordFailLog(username, ip, browser, os, "账号处于自动锁定期，剩余 " + remain + " 分钟");
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED,
                    "连续密码错误次数过多，账号已锁定，请 " + remain + " 分钟后重试");
        }

        // 4. 密码加盐哈希校验
        boolean passwordMatches = Md5Utils.matches(dto.getPassword(), user.getSalt(), user.getPassword());
        if (!passwordMatches) {
            // 4.1 失败计数由数据库原子自增，达到阈值写入锁定截止时间
            int failCount = LoginLockPolicy.nextFailCount(user.getFailCount());
            Date lockTime = LoginLockPolicy.shouldLock(failCount)
                    ? LoginLockPolicy.lockDeadline(now) : null;
            sysUserMapper.recordLoginFailure(user.getId(), lockTime);
            recordFailLog(username, ip, browser, os,
                    lockTime == null ? "密码错误（第 " + failCount + " 次）"
                            : "密码错误达到 " + failCount + " 次，账号自动锁定 " + LoginLockPolicy.LOCK_MINUTES + " 分钟");
            LOGGER.warn("登录失败：密码错误 -> " + username + "，累计 " + failCount + " 次");
            if (lockTime != null) {
                throw new BusinessException(ResultCode.ACCOUNT_DISABLED,
                        "连续密码错误 " + failCount + " 次，账号已锁定 " + LoginLockPolicy.LOCK_MINUTES + " 分钟");
            }
            throw new BusinessException(ResultCode.LOGIN_FAILED);
        }

        // 4.2 密码正确即清零失败计数与锁定时间（仅针对锁定期已过的情况）
        sysUserMapper.resetLoginFailure(user.getId());

        // 5. 加载角色编码与权限标识
        Set<String> roleCodes = new HashSet<>(sysUserMapper.selectRoleCodesByUserId(user.getId()));
        Set<String> permissionCodes = new HashSet<>(
                sysUserMapper.selectPermissionCodesByUserId(user.getId()));

        // 6. 构建会话用户
        SessionUser sessionUser = new SessionUser(user.getId(), user.getUsername(), user.getNickname());
        sessionUser.setAvatar(user.getAvatar());
        sessionUser.setEmail(user.getEmail());
        sessionUser.setPhone(user.getPhone());
        sessionUser.setLoginTime(new Date());
        sessionUser.setRoles(roleCodes);
        sessionUser.setPermissions(permissionCodes);
        session.setAttribute(Constants.SESSION_USER_KEY, sessionUser);

        // 7. 回写最近登录时间与 IP
        SysUser lastLoginUpdate = new SysUser();
        lastLoginUpdate.setId(user.getId());
        lastLoginUpdate.setLastLoginTime(new Date());
        lastLoginUpdate.setLastLoginIp(ip);
        sysUserMapper.updateById(lastLoginUpdate);

        // 8. 记录成功日志
        sysLoginLogService.recordLoginLog(username, ip, browser, os, LOGIN_SUCCESS, "登录成功");

        // 9. 组装返回视图
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(session.getId());
        loginVO.setRoles(roleCodes);
        loginVO.setPermissions(permissionCodes);
        loginVO.setUser(buildUserVO(user));
        return loginVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto) {
        // 两次密码一致性校验
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "两次输入的密码不一致");
        }
        // 用户名唯一校验
        SysUser existing = sysUserMapper.selectByUsername(dto.getUsername());
        if (existing != null) {
            throw new BusinessException(ResultCode.CONFLICT, "用户名已被占用，请更换");
        }
        // 生成独立盐值并加盐哈希
        String salt = Md5Utils.generateSalt();
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setNickname(StringUtils.isBlank(dto.getNickname()) ? dto.getUsername() : dto.getNickname());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setGender(GenderEnum.UNKNOWN.getCode());
        user.setStatus(UserStatusEnum.NORMAL.getCode());
        user.setSalt(salt);
        user.setPassword(Md5Utils.encrypt(dto.getPassword(), salt));
        sysUserMapper.insert(user);
        LOGGER.info("新用户注册成功：" + user.getUsername());
    }

    @Override
    public void logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute(Constants.SESSION_USER_KEY);
            session.invalidate();
        }
    }

    @Override
    public LoginVO currentInfo() {
        SessionUser sessionUser = SecurityUtils.requireLoginUser();
        LoginVO loginVO = new LoginVO();
        loginVO.setRoles(sessionUser.getRoles());
        loginVO.setPermissions(sessionUser.getPermissions());

        UserVO userVO = new UserVO();
        userVO.setId(sessionUser.getUserId());
        userVO.setUsername(sessionUser.getUsername());
        userVO.setNickname(sessionUser.getNickname());
        userVO.setAvatar(sessionUser.getAvatar());
        userVO.setEmail(MaskUtils.maskEmail(sessionUser.getEmail()));
        userVO.setPhone(MaskUtils.maskPhone(sessionUser.getPhone()));
        loginVO.setUser(userVO);
        return loginVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePassword(PasswordUpdateDTO dto) {
        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "两次输入的新密码不一致");
        }
        if (dto.getOldPassword().equals(dto.getNewPassword())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "新密码不能与原密码相同");
        }
        SessionUser sessionUser = SecurityUtils.requireLoginUser();
        SysUser user = sysUserMapper.selectById(sessionUser.getUserId());
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "登录状态已失效，请重新登录");
        }
        // 先校验原密码
        if (!Md5Utils.matches(dto.getOldPassword(), user.getSalt(), user.getPassword())) {
            throw new BusinessException(ResultCode.OLD_PASSWORD_ERROR);
        }
        // 重新生成盐值并更新
        String newSalt = Md5Utils.generateSalt();
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setSalt(newSalt);
        update.setPassword(Md5Utils.encrypt(dto.getNewPassword(), newSalt));
        sysUserMapper.updateById(update);
        LOGGER.info("用户修改密码成功：" + user.getUsername());
    }

    @Override
    public Map<String, Object> captcha(HttpSession session) {
        int left = random.nextInt(10);
        int right = random.nextInt(10);
        // 三种运算符：0 加法、1 减法、2 乘法
        int operator = random.nextInt(3);
        String expression;
        int answer;
        switch (operator) {
            case 1:
                // 减法保证结果非负
                if (left < right) {
                    int temp = left;
                    left = right;
                    right = temp;
                }
                expression = left + " - " + right;
                answer = left - right;
                break;
            case 2:
                // 乘法限定 1-9，避免出现 0 与过大结果
                left = random.nextInt(9) + 1;
                right = random.nextInt(9) + 1;
                expression = left + " × " + right;
                answer = left * right;
                break;
            default:
                expression = left + " + " + right;
                answer = left + right;
        }
        session.setAttribute(CAPTCHA_SESSION_KEY, answer);
        Map<String, Object> result = new HashMap<>(2);
        result.put("captcha", expression + " = ?");
        return result;
    }

    /**
     * 校验算术验证码，校验后立即销毁，防止重放。
     */
    private void validateCaptcha(String input, HttpSession session) {
        Object answer = session.getAttribute(CAPTCHA_SESSION_KEY);
        // 无论成败都先销毁旧验证码
        session.removeAttribute(CAPTCHA_SESSION_KEY);
        if (answer == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "验证码已失效，请重新获取");
        }
        if (StringUtils.isBlank(input)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "验证码不能为空");
        }
        int expected;
        try {
            expected = (Integer) answer;
        } catch (ClassCastException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "验证码状态异常，请重新获取");
        }
        int actual;
        try {
            actual = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "验证码结果须为整数");
        }
        if (actual != expected) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "验证码不正确");
        }
    }

    /**
     * 记录失败登录日志。
     */
    private void recordFailLog(String username, String ip, String browser, String os, String message) {
        sysLoginLogService.recordLoginLog(username, ip, browser, os, LOGIN_FAIL, message);
    }

    /**
     * 实体转用户视图，手机号与邮箱脱敏。
     */
    private UserVO buildUserVO(SysUser user) {
        UserVO vo = new UserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRealName(user.getRealName());
        vo.setGender(user.getGender());
        vo.setGenderName(GenderEnum.fromCode(user.getGender()) == null
                ? GenderEnum.UNKNOWN.getLabel() : GenderEnum.fromCode(user.getGender()).getLabel());
        vo.setEmail(MaskUtils.maskEmail(user.getEmail()));
        vo.setPhone(MaskUtils.maskPhone(user.getPhone()));
        vo.setAvatar(user.getAvatar());
        vo.setDepartment(user.getDepartment());
        vo.setPosition(user.getPosition());
        vo.setStatus(user.getStatus());
        vo.setStatusName(UserStatusEnum.fromCode(user.getStatus()) == null
                ? "" : UserStatusEnum.fromCode(user.getStatus()).getLabel());
        vo.setRemark(user.getRemark());
        vo.setLastLoginTime(user.getLastLoginTime());
        vo.setCreateTime(user.getCreateTime());
        return vo;
    }

    /**
     * 从 User-Agent 解析浏览器标识，按主流厂商优先级匹配。
     */
    private String parseBrowser(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        if (StringUtils.isBlank(ua)) {
            return "未知";
        }
        String lower = ua.toLowerCase();
        if (lower.contains("micromessenger")) {
            return "微信内置浏览器";
        }
        if (lower.contains("edg")) {
            return "Edge";
        }
        if (lower.contains("opr") || lower.contains("opera")) {
            return "Opera";
        }
        if (lower.contains("chrome")) {
            return "Chrome";
        }
        if (lower.contains("firefox")) {
            return "Firefox";
        }
        if (lower.contains("safari") && !lower.contains("chrome")) {
            return "Safari";
        }
        if (lower.contains("msie") || lower.contains("trident")) {
            return "Internet Explorer";
        }
        return "Other";
    }

    /**
     * 从 User-Agent 解析操作系统标识，细化常见 Windows 版本。
     */
    private String parseOs(HttpServletRequest request) {
        String ua = request.getHeader("User-Agent");
        if (StringUtils.isBlank(ua)) {
            return "未知";
        }
        String lower = ua.toLowerCase();
        if (lower.contains("windows nt 10.0")) {
            return "Windows 10/11";
        }
        if (lower.contains("windows nt 6.3")) {
            return "Windows 8.1";
        }
        if (lower.contains("windows nt 6.1")) {
            return "Windows 7";
        }
        if (lower.contains("windows")) {
            return "Windows";
        }
        if (lower.contains("mac os")) {
            return "MacOS";
        }
        if (lower.contains("android")) {
            return "Android";
        }
        if (lower.contains("iphone") || lower.contains("ipad")) {
            return "iOS";
        }
        if (lower.contains("linux")) {
            return "Linux";
        }
        return "Other";
    }
}
