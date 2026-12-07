package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.UserCreateDTO;
import com.cms.dto.UserQueryDTO;
import com.cms.dto.UserResetPasswordDTO;
import com.cms.dto.UserRoleAssignDTO;
import com.cms.dto.UserUpdateDTO;
import com.cms.entity.SysUser;
import com.cms.vo.UserDetailVO;
import com.cms.vo.UserOptionVO;
import com.cms.vo.UserProfileVO;
import com.cms.vo.UserVO;

import java.util.List;

/**
 * 系统用户服务接口。
 *
 * @author cms-auth
 */
public interface SysUserService extends IService<SysUser> {

    /**
     * 分页查询用户。
     *
     * @param query 查询条件
     * @return 分页用户视图
     */
    PageResult<UserVO> pageUsers(UserQueryDTO query);

    /**
     * 查询用户详情（含已分配角色）。
     *
     * @param id 用户 ID
     * @return 用户详情
     */
    UserDetailVO getUserDetail(Long id);

    /**
     * 查询用户编辑表单回显数据，手机号与邮箱为未脱敏的真实值。
     * 仅用于管理员编辑表单，展示用详情仍使用 {@link #getUserDetail(Long)}。
     *
     * @param id 用户 ID
     * @return 未脱敏的用户详情
     */
    UserDetailVO getUserDetailForEdit(Long id);

    /**
     * 新增用户。
     *
     * @param dto 新增入参
     * @return 新用户 ID
     */
    Long createUser(UserCreateDTO dto);

    /**
     * 修改用户。
     *
     * @param dto 修改入参
     */
    void updateUser(UserUpdateDTO dto);

    /**
     * 逻辑删除单个用户。
     *
     * @param id 用户 ID
     */
    void deleteUser(Long id);

    /**
     * 批量逻辑删除用户。
     *
     * @param ids 用户 ID 集合
     */
    void deleteUsers(List<Long> ids);

    /**
     * 启用/停用用户。
     *
     * @param id     用户 ID
     * @param status 目标状态
     */
    void changeStatus(Long id, Integer status);

    /**
     * 管理员重置用户密码。
     *
     * @param dto 重置入参
     */
    void resetPassword(UserResetPasswordDTO dto);

    /**
     * 为用户分配角色。
     *
     * @param dto 分配入参
     */
    void assignRoles(UserRoleAssignDTO dto);

    /**
     * 查询全部启用用户的下拉选项。
     *
     * @return 选项集合
     */
    List<UserOptionVO> listUserOptions();

    /**
     * 获取当前登录人个人资料。
     *
     * @return 个人资料
     */
    UserProfileVO getProfile();

    /**
     * 修改当前登录人个人资料。
     *
     * @param vo 资料入参
     */
    void updateProfile(UserProfileVO vo);
}
