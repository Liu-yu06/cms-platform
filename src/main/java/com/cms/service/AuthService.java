package com.cms.service;

import com.cms.dto.LoginDTO;
import com.cms.dto.PasswordUpdateDTO;
import com.cms.dto.RegisterDTO;
import com.cms.vo.LoginVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.Map;

/**
 * 认证服务接口。
 * <p>
 * 覆盖登录、注册、退出、当前登录人信息、修改本人密码与算术验证码。
 *
 * @author cms-auth
 */
public interface AuthService {

    /**
     * 账号密码登录。
     *
     * @param dto     登录入参
     * @param request 当前请求，用于取 IP、Session
     * @return 登录成功视图（含用户、角色、权限）
     */
    LoginVO login(LoginDTO dto, HttpServletRequest request);

    /**
     * 自助注册。
     *
     * @param dto 注册入参
     */
    void register(RegisterDTO dto);

    /**
     * 退出登录，销毁会话。
     *
     * @param request 当前请求
     */
    void logout(HttpServletRequest request);

    /**
     * 获取当前登录人信息（含角色与权限标识）。
     *
     * @return 登录视图
     */
    LoginVO currentInfo();

    /**
     * 修改本人密码。
     *
     * @param dto 密码修改入参
     */
    void updatePassword(PasswordUpdateDTO dto);

    /**
     * 生成算术验证码，答案写入 Session。
     *
     * @param session 当前会话
     * @return 验证码表达式（供前端展示）
     */
    Map<String, Object> captcha(HttpSession session);
}
