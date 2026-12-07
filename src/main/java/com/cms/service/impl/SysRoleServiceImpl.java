package com.cms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.Constants;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.enums.CommonStatusEnum;
import com.cms.common.utils.PageUtils;
import com.cms.common.utils.StringUtils;
import com.cms.dto.RoleCreateDTO;
import com.cms.dto.RolePermissionAssignDTO;
import com.cms.dto.RoleQueryDTO;
import com.cms.dto.RoleUpdateDTO;
import com.cms.entity.SysRole;
import com.cms.entity.SysRolePermission;
import com.cms.mapper.SysRoleMapper;
import com.cms.mapper.SysRolePermissionMapper;
import com.cms.service.SysRoleService;
import com.cms.vo.RoleDetailVO;
import com.cms.vo.RoleOptionVO;
import com.cms.vo.RoleVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统角色服务实现。
 * <p>
 * 提供角色分页、详情、增删改、状态启停与权限分配；
 * 角色编码唯一，超级管理员角色不可删除/停用。
 *
 * @author cms-auth
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRolePermissionMapper sysRolePermissionMapper;

    public SysRoleServiceImpl(SysRolePermissionMapper sysRolePermissionMapper) {
        this.sysRolePermissionMapper = sysRolePermissionMapper;
    }

    @Override
    public PageResult<RoleVO> pageRoles(RoleQueryDTO query) {
        Page<SysRole> page = PageUtils.buildPage(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getRoleName()),
                SysRole::getRoleName, query.getRoleName());
        wrapper.like(StringUtils.isNotBlank(query.getRoleCode()),
                SysRole::getRoleCode, query.getRoleCode());
        wrapper.eq(query.getStatus() != null, SysRole::getStatus, query.getStatus());
        wrapper.orderByAsc(SysRole::getRoleSort);
        IPage<SysRole> resultPage = baseMapper.selectPage(page, wrapper);
        List<RoleVO> voList = new ArrayList<>();
        for (SysRole role : resultPage.getRecords()) {
            voList.add(convertToVO(role));
        }
        return PageResult.of(resultPage, voList);
    }

    @Override
    public RoleDetailVO getRoleDetail(Long id) {
        SysRole role = requireRole(id);
        RoleDetailVO detail = new RoleDetailVO();
        detail.setId(role.getId());
        detail.setRoleName(role.getRoleName());
        detail.setRoleCode(role.getRoleCode());
        detail.setRoleSort(role.getRoleSort());
        detail.setDataScope(role.getDataScope());
        detail.setStatus(role.getStatus());
        detail.setStatusName(CommonStatusEnum.fromCode(role.getStatus()) == null
                ? "" : CommonStatusEnum.fromCode(role.getStatus()).getLabel());
        detail.setRemark(role.getRemark());
        detail.setCreateTime(role.getCreateTime());
        detail.setPermissionIds(sysRolePermissionMapper.selectPermissionIdsByRoleId(id));
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createRole(RoleCreateDTO dto) {
        // 角色编码唯一
        SysRole exist = baseMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, dto.getRoleCode()));
        if (exist != null) {
            throw new BusinessException(ResultCode.CONFLICT, "角色编码已存在");
        }
        SysRole role = new SysRole();
        role.setRoleName(dto.getRoleName());
        role.setRoleCode(dto.getRoleCode());
        role.setRoleSort(dto.getRoleSort() == null ? 0 : dto.getRoleSort());
        Integer dataScope = dto.getDataScope() == null ? 1 : dto.getDataScope();
        validateDataScope(dataScope);
        role.setDataScope(dataScope);
        role.setStatus(dto.getStatus() == null ? CommonStatusEnum.ENABLED.getCode() : dto.getStatus());
        role.setRemark(dto.getRemark());
        baseMapper.insert(role);
        return role.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(RoleUpdateDTO dto) {
        SysRole exist = requireRole(dto.getId());
        if (Constants.SUPER_ADMIN_ROLE.equals(exist.getRoleCode())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "不允许修改超级管理员角色");
        }
        // 编码唯一（排除自身）
        SysRole sameCode = baseMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, dto.getRoleCode())
                .ne(SysRole::getId, dto.getId()));
        if (sameCode != null) {
            throw new BusinessException(ResultCode.CONFLICT, "角色编码已存在");
        }
        SysRole update = new SysRole();
        update.setId(dto.getId());
        update.setRoleName(dto.getRoleName());
        update.setRoleCode(dto.getRoleCode());
        update.setRoleSort(dto.getRoleSort());
        if (dto.getDataScope() != null) {
            validateDataScope(dto.getDataScope());
        }
        update.setDataScope(dto.getDataScope());
        update.setStatus(dto.getStatus());
        update.setRemark(dto.getRemark());
        baseMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        SysRole role = requireRole(id);
        if (Constants.SUPER_ADMIN_ROLE.equals(role.getRoleCode())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "不允许删除超级管理员角色");
        }
        // 逻辑删除角色本身
        baseMapper.deleteById(id);
        // 清理角色-权限关联
        sysRolePermissionMapper.deleteByRoleId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRoles(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "待删除角色 ID 集合不能为空");
        }
        for (Long id : ids) {
            SysRole role = baseMapper.selectById(id);
            if (role != null && Constants.SUPER_ADMIN_ROLE.equals(role.getRoleCode())) {
                throw new BusinessException(ResultCode.BUSINESS_ERROR, "不允许删除超级管理员角色");
            }
            sysRolePermissionMapper.deleteByRoleId(id);
        }
        baseMapper.deleteBatchIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Integer status) {
        requireRole(id);
        if (status == null
                || (CommonStatusEnum.DISABLED.getCode() != status
                && CommonStatusEnum.ENABLED.getCode() != status)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "角色状态取值不合法，仅支持启用/停用");
        }
        SysRole update = new SysRole();
        update.setId(id);
        update.setStatus(status);
        baseMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(RolePermissionAssignDTO dto) {
        SysRole role = requireRole(dto.getRoleId());
        if (Constants.SUPER_ADMIN_ROLE.equals(role.getRoleCode())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "超级管理员角色无需分配权限");
        }
        sysRolePermissionMapper.deleteByRoleId(dto.getRoleId());
        List<Long> permissionIds = dto.getPermissionIds();
        if (permissionIds == null || permissionIds.isEmpty()) {
            return;
        }
        for (Long permissionId : permissionIds) {
            sysRolePermissionMapper.insert(new SysRolePermission(dto.getRoleId(), permissionId));
        }
    }

    @Override
    public List<RoleOptionVO> listRoleOptions() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, CommonStatusEnum.ENABLED.getCode());
        wrapper.orderByAsc(SysRole::getRoleSort);
        List<SysRole> roles = baseMapper.selectList(wrapper);
        List<RoleOptionVO> options = new ArrayList<>();
        for (SysRole role : roles) {
            options.add(new RoleOptionVO(role.getId(), role.getRoleName(), role.getRoleCode()));
        }
        return options;
    }

    /**
     * 校验数据范围取值：1 全部 2 本部门 3 本人。
     */
    private void validateDataScope(Integer dataScope) {
        if (dataScope == null
                || (dataScope != 1 && dataScope != 2 && dataScope != 3)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "数据范围取值不合法，仅支持 1/2/3");
        }
    }

    /**
     * 加载角色，不存在则抛业务异常。
     */
    private SysRole requireRole(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "角色 ID 不能为空");
        }
        SysRole role = baseMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在或已删除");
        }
        return role;
    }

    /**
     * 实体转视图。
     */
    private RoleVO convertToVO(SysRole role) {
        RoleVO vo = new RoleVO();
        vo.setId(role.getId());
        vo.setRoleName(role.getRoleName());
        vo.setRoleCode(role.getRoleCode());
        vo.setRoleSort(role.getRoleSort());
        vo.setDataScope(role.getDataScope());
        vo.setStatus(role.getStatus());
        vo.setStatusName(CommonStatusEnum.fromCode(role.getStatus()) == null
                ? "" : CommonStatusEnum.fromCode(role.getStatus()).getLabel());
        vo.setRemark(role.getRemark());
        vo.setCreateTime(role.getCreateTime());
        return vo;
    }
}
