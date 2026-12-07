package com.cms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.Constants;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.SecurityUtils;
import com.cms.common.enums.GenderEnum;
import com.cms.common.enums.UserStatusEnum;
import com.cms.common.utils.MaskUtils;
import com.cms.common.utils.Md5Utils;
import com.cms.common.utils.PageUtils;
import com.cms.common.utils.SortUtils;
import com.cms.common.utils.StringUtils;
import com.cms.dto.UserCreateDTO;
import com.cms.dto.UserQueryDTO;
import com.cms.dto.UserResetPasswordDTO;
import com.cms.dto.UserRoleAssignDTO;
import com.cms.dto.UserUpdateDTO;
import com.cms.entity.SysRole;
import com.cms.entity.SysUser;
import com.cms.entity.SysUserRole;
import com.cms.mapper.SysRoleMapper;
import com.cms.mapper.SysUserMapper;
import com.cms.mapper.SysUserRoleMapper;
import com.cms.service.SysUserService;
import com.cms.vo.UserDetailVO;
import com.cms.vo.UserOptionVO;
import com.cms.vo.UserProfileVO;
import com.cms.vo.UserVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 系统用户服务实现。
 * <p>
 * 提供用户分页、详情、增删改、状态启停、重置密码、角色分配与个人中心；
 * 所有写操作均做唯一性、存在性与越权保护校验。
 *
 * @author cms-auth
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    /** 用户排序白名单 */
    private static final Set<String> USER_SORT_WHITELIST = new HashSet<>(
            Arrays.asList("createTime", "lastLoginTime", "username", "id"));

    private final SysUserRoleMapper sysUserRoleMapper;

    private final SysRoleMapper sysRoleMapper;

    public SysUserServiceImpl(SysUserRoleMapper sysUserRoleMapper, SysRoleMapper sysRoleMapper) {
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
    }

    @Override
    public PageResult<UserVO> pageUsers(UserQueryDTO query) {
        Page<SysUser> page = PageUtils.buildPage(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getUsername()),
                SysUser::getUsername, query.getUsername());
        wrapper.like(StringUtils.isNotBlank(query.getPhone()),
                SysUser::getPhone, query.getPhone());
        wrapper.eq(query.getStatus() != null, SysUser::getStatus, query.getStatus());
        wrapper.eq(query.getGender() != null, SysUser::getGender, query.getGender());
        wrapper.ge(StringUtils.isNotBlank(query.getBeginTime()),
                SysUser::getCreateTime, query.getBeginTime());
        wrapper.le(StringUtils.isNotBlank(query.getEndTime()),
                SysUser::getCreateTime, query.getEndTime());

        // 排序白名单校验，非法字段直接拒绝
        List<SortUtils.OrderItem> orders = SortUtils.resolve(
                query.getSortFields(), query.getSortOrder(), USER_SORT_WHITELIST);
        if (orders.isEmpty()) {
            wrapper.orderByDesc(SysUser::getCreateTime);
        } else {
            for (SortUtils.OrderItem item : orders) {
                appendUserOrder(wrapper, item);
            }
        }

        IPage<SysUser> resultPage = baseMapper.selectPage(page, wrapper);
        List<UserVO> voList = new ArrayList<>();
        for (SysUser user : resultPage.getRecords()) {
            voList.add(convertToVO(user));
        }
        return PageResult.of(resultPage, voList);
    }

    @Override
    public UserDetailVO getUserDetail(Long id) {
        SysUser user = requireUser(id);
        UserDetailVO detail = new UserDetailVO();
        detail.setId(user.getId());
        detail.setUsername(user.getUsername());
        detail.setNickname(user.getNickname());
        detail.setRealName(user.getRealName());
        detail.setGender(user.getGender());
        detail.setGenderName(GenderEnum.fromCode(user.getGender()) == null
                ? GenderEnum.UNKNOWN.getLabel() : GenderEnum.fromCode(user.getGender()).getLabel());
        detail.setEmail(MaskUtils.maskEmail(user.getEmail()));
        detail.setPhone(MaskUtils.maskPhone(user.getPhone()));
        detail.setAvatar(user.getAvatar());
        detail.setDepartment(user.getDepartment());
        detail.setPosition(user.getPosition());
        detail.setStatus(user.getStatus());
        detail.setStatusName(UserStatusEnum.fromCode(user.getStatus()) == null
                ? "" : UserStatusEnum.fromCode(user.getStatus()).getLabel());
        detail.setRemark(user.getRemark());
        detail.setLastLoginTime(user.getLastLoginTime());
        detail.setCreateTime(user.getCreateTime());

        // 已分配角色 ID 与名称
        List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(id);
        detail.setRoleIds(roleIds);
        List<SysRole> roles = sysRoleMapper.selectRolesByUserId(id);
        List<String> roleNames = new ArrayList<>();
        for (SysRole role : roles) {
            roleNames.add(role.getRoleName());
        }
        detail.setRoleNames(roleNames);
        return detail;
    }

    @Override
    public UserDetailVO getUserDetailForEdit(Long id) {
        SysUser user = requireUser(id);
        UserDetailVO detail = getUserDetail(id);
        // 编辑表单必须回显真实值，覆盖详情视图中的脱敏值
        detail.setPhone(user.getPhone());
        detail.setEmail(user.getEmail());
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUser(UserCreateDTO dto) {
        // 用户名唯一
        SysUser exist = baseMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername()));
        if (exist != null) {
            throw new BusinessException(ResultCode.CONFLICT, "登录账号已存在");
        }
        // 邮箱唯一（非空时）
        if (StringUtils.isNotBlank(dto.getEmail())) {
            Long emailCount = baseMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getEmail, dto.getEmail()));
            if (emailCount != null && emailCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "邮箱已被其他用户使用");
            }
        }
        // 手机号唯一（非空时）
        if (StringUtils.isNotBlank(dto.getPhone())) {
            Long phoneCount = baseMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getPhone, dto.getPhone()));
            if (phoneCount != null && phoneCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "手机号已被其他用户使用");
            }
        }
        String salt = Md5Utils.generateSalt();
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setNickname(StringUtils.isBlank(dto.getNickname()) ? dto.getUsername() : dto.getNickname());
        user.setRealName(dto.getRealName());
        user.setGender(dto.getGender() == null ? GenderEnum.UNKNOWN.getCode() : dto.getGender());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setDepartment(dto.getDepartment());
        user.setPosition(dto.getPosition());
        user.setRemark(dto.getRemark());
        user.setStatus(dto.getStatus() == null ? UserStatusEnum.NORMAL.getCode() : dto.getStatus());
        user.setSalt(salt);
        user.setPassword(Md5Utils.encrypt(dto.getPassword(), salt));
        baseMapper.insert(user);
        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserUpdateDTO dto) {
        SysUser exist = requireUser(dto.getId());
        // 不允许把用户改为停用状态影响自己
        if (exist.getUsername().equals(Constants.SUPER_ADMIN_ROLE)
                && dto.getStatus() != null && UserStatusEnum.DISABLED.getCode() == dto.getStatus()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "不允许停用超级管理员");
        }
        // 邮箱唯一（排除自身）
        if (StringUtils.isNotBlank(dto.getEmail())) {
            Long emailCount = baseMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getEmail, dto.getEmail())
                    .ne(SysUser::getId, dto.getId()));
            if (emailCount != null && emailCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "邮箱已被其他用户使用");
            }
        }
        // 手机号唯一（排除自身）
        if (StringUtils.isNotBlank(dto.getPhone())) {
            Long phoneCount = baseMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getPhone, dto.getPhone())
                    .ne(SysUser::getId, dto.getId()));
            if (phoneCount != null && phoneCount > 0) {
                throw new BusinessException(ResultCode.CONFLICT, "手机号已被其他用户使用");
            }
        }
        SysUser update = new SysUser();
        update.setId(dto.getId());
        update.setNickname(dto.getNickname());
        update.setRealName(dto.getRealName());
        update.setGender(dto.getGender());
        update.setEmail(dto.getEmail());
        update.setPhone(dto.getPhone());
        update.setDepartment(dto.getDepartment());
        update.setPosition(dto.getPosition());
        update.setRemark(dto.getRemark());
        if (dto.getStatus() != null) {
            if (!UserStatusEnum.isValidCode(dto.getStatus())) {
                throw new BusinessException(ResultCode.PARAM_ERROR, "用户状态取值不合法");
            }
            update.setStatus(dto.getStatus());
        }
        baseMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        SysUser user = requireUser(id);
        Long currentUserId = SecurityUtils.requireUserId();
        if (id.equals(currentUserId)) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "不允许删除当前登录账号");
        }
        if (Constants.SUPER_ADMIN_ROLE.equals(user.getUsername())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "不允许删除超级管理员");
        }
        // 逻辑删除由 @TableLogic 自动拼接
        baseMapper.deleteById(id);
        // 清理用户-角色关联
        sysUserRoleMapper.deleteByUserId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUsers(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "待删除用户 ID 集合不能为空");
        }
        Long currentUserId = SecurityUtils.requireUserId();
        for (Long id : ids) {
            if (id.equals(currentUserId)) {
                throw new BusinessException(ResultCode.BUSINESS_ERROR, "不允许删除当前登录账号");
            }
            SysUser user = baseMapper.selectById(id);
            if (user != null && Constants.SUPER_ADMIN_ROLE.equals(user.getUsername())) {
                throw new BusinessException(ResultCode.BUSINESS_ERROR, "不允许删除超级管理员");
            }
            sysUserRoleMapper.deleteByUserId(id);
        }
        baseMapper.deleteBatchIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        requireUser(id);
        if (status == null
                || (UserStatusEnum.DISABLED.getCode() != status
                && UserStatusEnum.NORMAL.getCode() != status)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户状态取值不合法，仅支持启用/停用");
        }
        SysUser update = new SysUser();
        update.setId(id);
        update.setStatus(status);
        baseMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(UserResetPasswordDTO dto) {
        SysUser user = requireUser(dto.getUserId());
        if (Constants.SUPER_ADMIN_ROLE.equals(user.getUsername())
                && !SecurityUtils.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权重置超级管理员密码");
        }
        String salt = Md5Utils.generateSalt();
        SysUser update = new SysUser();
        update.setId(user.getId());
        update.setSalt(salt);
        update.setPassword(Md5Utils.encrypt(dto.getNewPassword(), salt));
        baseMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(UserRoleAssignDTO dto) {
        SysUser user = requireUser(dto.getUserId());
        if (Constants.SUPER_ADMIN_ROLE.equals(user.getUsername()) && !SecurityUtils.isAdmin()) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权调整超级管理员角色");
        }
        // 先清空旧关联
        sysUserRoleMapper.deleteByUserId(dto.getUserId());
        List<Long> roleIds = dto.getRoleIds();
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        // 校验角色存在
        int roleCount = sysRoleMapper.selectBatchIds(roleIds).size();
        if (roleCount != roleIds.size()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "存在无效的角色 ID，授权失败");
        }
        for (Long roleId : roleIds) {
            sysUserRoleMapper.insert(new SysUserRole(dto.getUserId(), roleId));
        }
    }

    @Override
    public List<UserOptionVO> listUserOptions() {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getStatus, UserStatusEnum.NORMAL.getCode());
        wrapper.orderByAsc(SysUser::getId);
        List<SysUser> users = baseMapper.selectList(wrapper);
        List<UserOptionVO> options = new ArrayList<>();
        for (SysUser user : users) {
            options.add(new UserOptionVO(user.getId(), user.getUsername(), user.getNickname()));
        }
        return options;
    }

    @Override
    public UserProfileVO getProfile() {
        Long userId = SecurityUtils.requireUserId();
        SysUser user = requireUser(userId);
        UserProfileVO vo = new UserProfileVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRealName(user.getRealName());
        vo.setGender(user.getGender());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setDepartment(user.getDepartment());
        vo.setPosition(user.getPosition());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(UserProfileVO vo) {
        Long userId = SecurityUtils.requireUserId();
        requireUser(userId);
        SysUser update = new SysUser();
        update.setId(userId);
        update.setNickname(vo.getNickname());
        update.setRealName(vo.getRealName());
        update.setGender(vo.getGender());
        update.setEmail(vo.getEmail());
        update.setPhone(vo.getPhone());
        update.setAvatar(vo.getAvatar());
        baseMapper.updateById(update);
    }

    /**
     * 加载用户，不存在或已删除则抛业务异常。
     */
    private SysUser requireUser(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户 ID 不能为空");
        }
        SysUser user = baseMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在或已删除");
        }
        return user;
    }

    /**
     * 应用排序项。
     */
    private void appendUserOrder(LambdaQueryWrapper<SysUser> wrapper, SortUtils.OrderItem item) {
        switch (item.getField()) {
            case "username":
                wrapper.orderBy(true, item.isAsc(), SysUser::getUsername);
                break;
            case "lastLoginTime":
                wrapper.orderBy(true, item.isAsc(), SysUser::getLastLoginTime);
                break;
            case "id":
                wrapper.orderBy(true, item.isAsc(), SysUser::getId);
                break;
            default:
                wrapper.orderBy(true, item.isAsc(), SysUser::getCreateTime);
        }
    }

    /**
     * 实体转视图，手机号与邮箱脱敏。
     */
    private UserVO convertToVO(SysUser user) {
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
}
