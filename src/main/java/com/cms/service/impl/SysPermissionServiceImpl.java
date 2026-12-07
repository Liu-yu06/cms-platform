package com.cms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.Constants;
import com.cms.common.SecurityUtils;
import com.cms.common.enums.CommonStatusEnum;
import com.cms.common.enums.PermissionTypeEnum;
import com.cms.common.ResultCode;
import com.cms.common.utils.TreeUtils;
import com.cms.common.utils.StringUtils;
import com.cms.dto.PermissionCreateDTO;
import com.cms.dto.PermissionUpdateDTO;
import com.cms.entity.SysPermission;
import com.cms.mapper.SysPermissionMapper;
import com.cms.service.SysPermissionService;
import com.cms.vo.PermissionTreeVO;
import com.cms.vo.PermissionVO;
import com.cms.vo.RouterVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统权限服务实现。
 * <p>
 * 负责权限树构建、节点增删改以及当前登录用户的动态路由生成；
 * 按钮级权限仅作为标识返回，不进入路由树。
 *
 * @author cms-auth
 */
@Service
public class SysPermissionServiceImpl extends ServiceImpl<SysPermissionMapper, SysPermission>
        implements SysPermissionService {

    @Override
    public List<PermissionTreeVO> permissionTree() {
        List<SysPermission> permissions = baseMapper.selectAllMenuList();
        List<PermissionTreeVO> nodes = new ArrayList<>();
        for (SysPermission permission : permissions) {
            nodes.add(convertToTreeVO(permission));
        }
        return TreeUtils.buildTree(nodes, Constants.ROOT_PARENT_ID);
    }

    @Override
    public List<PermissionVO> listAll() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, CommonStatusEnum.ENABLED.getCode());
        wrapper.orderByAsc(SysPermission::getParentId).orderByAsc(SysPermission::getSortNo);
        List<SysPermission> permissions = baseMapper.selectList(wrapper);
        List<PermissionVO> voList = new ArrayList<>();
        for (SysPermission permission : permissions) {
            voList.add(convertToVO(permission));
        }
        return voList;
    }

    @Override
    public PermissionVO getPermission(Long id) {
        SysPermission permission = requirePermission(id);
        return convertToVO(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPermission(PermissionCreateDTO dto) {
        validateParent(dto.getParentId());
        if (!PermissionTypeEnum.isValidCode(dto.getPermissionType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "权限类型取值不合法");
        }
        // 按钮级必须有权限标识
        if (PermissionTypeEnum.BUTTON.getCode() == dto.getPermissionType()
                && dto.getPermissionCode() == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "按钮级权限必须填写权限标识");
        }
        if (StringUtils.isNotBlank(dto.getPermissionCode())) {
            validatePermissionCode(dto.getPermissionCode());
        }
        SysPermission permission = new SysPermission();
        permission.setParentId(dto.getParentId());
        permission.setPermissionName(dto.getPermissionName());
        permission.setPermissionCode(dto.getPermissionCode());
        permission.setPermissionType(dto.getPermissionType());
        permission.setPath(dto.getPath());
        permission.setComponent(dto.getComponent());
        permission.setIcon(dto.getIcon());
        permission.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        permission.setVisible(dto.getVisible() == null ? 1 : dto.getVisible());
        permission.setStatus(dto.getStatus() == null ? CommonStatusEnum.ENABLED.getCode() : dto.getStatus());
        permission.setRemark(dto.getRemark());
        baseMapper.insert(permission);
        return permission.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(PermissionUpdateDTO dto) {
        requirePermission(dto.getId());
        validateParent(dto.getParentId());
        // 禁止把节点挂到自己下面造成环
        if (dto.getId().equals(dto.getParentId())) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "上级节点不能选择自身");
        }
        if (!PermissionTypeEnum.isValidCode(dto.getPermissionType())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "权限类型取值不合法");
        }
        if (StringUtils.isNotBlank(dto.getPermissionCode())) {
            validatePermissionCode(dto.getPermissionCode());
        }
        SysPermission update = new SysPermission();
        update.setId(dto.getId());
        update.setParentId(dto.getParentId());
        update.setPermissionName(dto.getPermissionName());
        update.setPermissionCode(dto.getPermissionCode());
        update.setPermissionType(dto.getPermissionType());
        update.setPath(dto.getPath());
        update.setComponent(dto.getComponent());
        update.setIcon(dto.getIcon());
        update.setSortNo(dto.getSortNo());
        update.setVisible(dto.getVisible());
        update.setStatus(dto.getStatus());
        update.setRemark(dto.getRemark());
        baseMapper.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long id) {
        requirePermission(id);
        // 收集子树并一并逻辑删除
        List<PermissionTreeVO> flat = new ArrayList<>();
        List<SysPermission> all = baseMapper.selectAllMenuList();
        for (SysPermission p : all) {
            PermissionTreeVO node = new PermissionTreeVO();
            node.setId(p.getId());
            node.setParentId(p.getParentId());
            flat.add(node);
        }
        List<Long> subtreeIds = TreeUtils.collectSubtreeIds(flat, id);
        baseMapper.deleteBatchIds(subtreeIds);
    }

    @Override
    public List<RouterVO> currentRouters() {
        Long userId = SecurityUtils.requireUserId();
        List<SysPermission> menus;
        // 超级管理员直接返回全部可见菜单
        if (SecurityUtils.isAdmin()) {
            menus = baseMapper.selectAllMenuList();
        } else {
            menus = baseMapper.selectMenuListByUserId(userId);
        }
        // 仅目录与菜单参与路由，按钮剔除
        List<SysPermission> menuNodes = new ArrayList<>();
        for (SysPermission menu : menus) {
            if (PermissionTypeEnum.BUTTON.getCode() != menu.getPermissionType()) {
                menuNodes.add(menu);
            }
        }
        return buildRouterTree(menuNodes);
    }

    /**
     * 将菜单扁平列表组装为路由树。
     */
    private List<RouterVO> buildRouterTree(List<SysPermission> menuNodes) {
        Map<Long, RouterVO> routerIndex = new LinkedHashMap<>();
        for (SysPermission menu : menuNodes) {
            RouterVO router = new RouterVO();
            router.setName(menu.getPermissionName());
            router.setPath(menu.getPath());
            router.setComponent(menu.getComponent());
            router.setIcon(menu.getIcon());
            router.setHidden(menu.getVisible() != null && menu.getVisible() == 0);
            router.setChildren(new ArrayList<>());
            routerIndex.put(menu.getId(), router);
        }
        List<RouterVO> roots = new ArrayList<>();
        for (SysPermission menu : menuNodes) {
            RouterVO router = routerIndex.get(menu.getId());
            Long parentId = menu.getParentId();
            if (parentId == null || Constants.ROOT_PARENT_ID.equals(parentId)
                    || !routerIndex.containsKey(parentId)) {
                // 目录节点设置默认重定向到第一个子菜单
                if (PermissionTypeEnum.DIRECTORY.getCode() == menu.getPermissionType()
                        && !router.getChildren().isEmpty()) {
                    router.setRedirect(router.getChildren().get(0).getPath());
                }
                roots.add(router);
            } else {
                routerIndex.get(parentId).getChildren().add(router);
            }
        }
        return roots;
    }

    /**
     * 校验上级节点存在。
     */
    private void validateParent(Long parentId) {
        if (parentId == null || Constants.ROOT_PARENT_ID.equals(parentId)) {
            return;
        }
        SysPermission parent = baseMapper.selectById(parentId);
        if (parent == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "上级权限节点不存在");
        }
    }

    /**
     * 校验权限标识格式：模块:资源:动作，仅允许字母、数字、冒号与下划线。
     */
    private void validatePermissionCode(String code) {
        if (!code.matches("^[A-Za-z0-9_:]+$")) {
            throw new BusinessException(ResultCode.PARAM_ERROR,
                    "权限标识仅允许字母、数字、冒号与下划线");
        }
    }

    /**
     * 加载权限节点，不存在则抛异常。
     */
    private SysPermission requirePermission(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "权限 ID 不能为空");
        }
        SysPermission permission = baseMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "权限节点不存在或已删除");
        }
        return permission;
    }

    /**
     * 实体转权限视图。
     */
    private PermissionVO convertToVO(SysPermission permission) {
        PermissionVO vo = new PermissionVO();
        vo.setId(permission.getId());
        vo.setParentId(permission.getParentId());
        vo.setPermissionName(permission.getPermissionName());
        vo.setPermissionCode(permission.getPermissionCode());
        vo.setPermissionType(permission.getPermissionType());
        vo.setPermissionTypeName(PermissionTypeEnum.fromCode(permission.getPermissionType()) == null
                ? "" : PermissionTypeEnum.fromCode(permission.getPermissionType()).getLabel());
        vo.setPath(permission.getPath());
        vo.setComponent(permission.getComponent());
        vo.setIcon(permission.getIcon());
        vo.setSortNo(permission.getSortNo());
        vo.setVisible(permission.getVisible());
        vo.setStatus(permission.getStatus());
        vo.setRemark(permission.getRemark());
        vo.setCreateTime(permission.getCreateTime());
        return vo;
    }

    /**
     * 实体转树节点视图。
     */
    private PermissionTreeVO convertToTreeVO(SysPermission permission) {
        PermissionTreeVO node = new PermissionTreeVO();
        node.setId(permission.getId());
        node.setParentId(permission.getParentId());
        node.setPermissionName(permission.getPermissionName());
        node.setPermissionCode(permission.getPermissionCode());
        node.setPermissionType(permission.getPermissionType());
        node.setPermissionTypeName(PermissionTypeEnum.fromCode(permission.getPermissionType()) == null
                ? "" : PermissionTypeEnum.fromCode(permission.getPermissionType()).getLabel());
        node.setPath(permission.getPath());
        node.setComponent(permission.getComponent());
        node.setIcon(permission.getIcon());
        node.setSortNo(permission.getSortNo());
        node.setVisible(permission.getVisible());
        return node;
    }
}
