package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RateLimit;
import com.cms.annotation.RepeatSubmit;
import com.cms.common.Result;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.dto.LoginDTO;
import com.cms.dto.PasswordUpdateDTO;
import com.cms.dto.RegisterDTO;
import com.cms.service.AuthService;
import com.cms.vo.LoginVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;
import java.util.Map;

/**
 * 认证控制器。
 * <p>
 * 对外提供登录、注册、退出、当前登录人信息、修改密码与算术验证码；
 * 登录与验证码接口不要求权限注解。
 *
 * @author cms-auth
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 账号密码登录。
     */
    @PostMapping("/login")
    @Log(title = "认证登录", businessType = LogBusinessTypeEnum.LOGIN)
    public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto, HttpServletRequest request) {
        return Result.success(authService.login(dto, request));
    }

    /**
     * 自助注册。
     */
    @PostMapping("/register")
    @Log(title = "自助注册", businessType = LogBusinessTypeEnum.INSERT)
    // 按 IP 限流：同一地址每分钟最多 20 次注册请求，延缓批量注册
    @RateLimit(time = 60, count = 20, limitType = RateLimit.LimitType.IP)
    @RepeatSubmit(interval = 5000L, message = "注册请求正在处理，请勿重复提交")
    public Result<Void> register(@Valid @RequestBody RegisterDTO dto) {
        authService.register(dto);
        return Result.success();
    }

    /**
     * 退出登录。
     */
    @PostMapping("/logout")
    @Log(title = "退出登录", businessType = LogBusinessTypeEnum.LOGOUT)
    public Result<Void> logout(HttpServletRequest request) {
        authService.logout(request);
        return Result.success();
    }

    /**
     * 当前登录人信息（含角色与权限）。
     */
    @GetMapping("/info")
    public Result<LoginVO> info() {
        return Result.success(authService.currentInfo());
    }

    /**
     * 修改本人密码。
     */
    @PutMapping("/password")
    @Log(title = "修改密码", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<Void> updatePassword(@Valid @RequestBody PasswordUpdateDTO dto) {
        authService.updatePassword(dto);
        return Result.success();
    }

    /**
     * 获取算术验证码。
     */
    @GetMapping("/captcha")
    public Result<Map<String, Object>> captcha(HttpSession session) {
        return Result.success(authService.captcha(session));
    }
}
