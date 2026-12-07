package com.cms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.Constants;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.enums.CommonStatusEnum;
import com.cms.common.utils.StringUtils;
import com.cms.common.utils.TreeUtils;
import com.cms.dto.CategoryCreateDTO;
import com.cms.dto.CategoryQueryDTO;
import com.cms.dto.CategoryUpdateDTO;
import com.cms.entity.Category;
import com.cms.mapper.ArticleMapper;
import com.cms.mapper.CategoryMapper;
import com.cms.service.CategoryService;
import com.cms.vo.CategoryTreeVO;
import com.cms.vo.CategoryVO;
import org.apache.log4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 分类服务实现。
 * <p>
 * 分类为多级树，删除前必须同时校验：
 * <ul>
 *   <li>是否存在直属子分类；</li>
 *   <li>是否仍有关联文章。</li>
 * </ul>
 * 任一存在则抛 DATA_IN_USE，防止误删导致文章悬空。
 *
 * @author cms-content
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    private static final Logger log = Logger.getLogger(CategoryServiceImpl.class);

    private final ArticleMapper articleMapper;

    public CategoryServiceImpl(ArticleMapper articleMapper) {
        this.articleMapper = articleMapper;
    }

    @Override
    public List<CategoryTreeVO> treeCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Category::getSortNo).orderByAsc(Category::getId);
        List<Category> categories = list(wrapper);
        List<CategoryTreeVO> nodes = new ArrayList<>();
        for (Category category : categories) {
            nodes.add(convertToTreeVO(category));
        }
        List<CategoryTreeVO> tree = TreeUtils.buildTree(nodes, Constants.ROOT_PARENT_ID);
        for (CategoryTreeVO root : tree) {
            accumulateArticleCount(root);
        }
        return tree;
    }

    /**
     * 把节点的直属文章数累加为“自身 + 全部子孙分类”的文章数（纯逻辑，可单测）。
     * <p>
     * 数据库中的 article_count 只保存直属文章数，由文章增删改时刷新；
     * 父分类展示的文章数在组装分类树时逐级向上累加得到。
     *
     * @param node 当前节点
     * @return 以该节点为根的子树文章总数
     */
    @SuppressWarnings("unchecked")
    public static int accumulateArticleCount(CategoryTreeVO node) {
        if (node == null) {
            return 0;
        }
        int total = node.getArticleCount() == null ? 0 : node.getArticleCount();
        List<CategoryTreeVO> children = (List<CategoryTreeVO>) (List<?>) node.getChildren();
        if (children != null) {
            for (CategoryTreeVO child : children) {
                total += accumulateArticleCount(child);
            }
        }
        node.setArticleCount(total);
        return total;
    }

    @Override
    public PageResult<CategoryVO> pageCategories(CategoryQueryDTO query) {
        Page<Category> page = query.toPage();
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.isNotBlank(query.getCategoryName()),
                        Category::getCategoryName, query.getCategoryName())
                .eq(StringUtils.isNotBlank(query.getCategoryCode()),
                        Category::getCategoryCode, query.getCategoryCode())
                .eq(query.getStatus() != null, Category::getStatus, query.getStatus())
                .eq(query.getParentId() != null, Category::getParentId, query.getParentId())
                .orderByAsc(Category::getSortNo).orderByAsc(Category::getId);
        Page<Category> resultPage = page(page, wrapper);
        List<CategoryVO> voList = new ArrayList<>();
        for (Category category : resultPage.getRecords()) {
            voList.add(convertToVO(category));
        }
        return PageResult.of(resultPage, voList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCategory(CategoryCreateDTO dto) {
        if (dto.getParentId() != null && dto.getParentId() > 0) {
            Category parent = getById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException(ResultCode.NOT_FOUND, "父分类不存在");
            }
        }
        Category category = new Category();
        category.setCategoryName(dto.getCategoryName());
        category.setParentId(dto.getParentId() == null ? Constants.ROOT_PARENT_ID : dto.getParentId());
        category.setCategoryCode(dto.getCategoryCode());
        category.setSortNo(dto.getSortNo() == null ? 0 : dto.getSortNo());
        category.setIcon(dto.getIcon());
        category.setDescription(dto.getDescription());
        category.setArticleCount(0);
        category.setStatus(CommonStatusEnum.ENABLED.getCode());
        save(category);
        log.info("新增分类成功，id=" + category.getId() + "，名称=" + category.getCategoryName());
        return category.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(CategoryUpdateDTO dto) {
        Category category = getExisting(dto.getId());
        checkNoCycle(dto.getId(), dto.getParentId());
        category.setCategoryName(dto.getCategoryName());
        category.setParentId(dto.getParentId());
        category.setCategoryCode(dto.getCategoryCode());
        category.setSortNo(dto.getSortNo() == null ? category.getSortNo() : dto.getSortNo());
        category.setIcon(dto.getIcon());
        category.setDescription(dto.getDescription());
        updateById(category);
        log.info("修改分类成功，id=" + dto.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        Category category = getExisting(id);
        // 存在子分类则拒绝
        int children = baseMapper.countDirectChildren(id);
        if (children > 0) {
            throw new BusinessException(ResultCode.DATA_IN_USE,
                    "分类[" + category.getCategoryName() + "]下存在 " + children + " 个子分类，不能删除");
        }
        // 存在关联文章则拒绝
        Long articleCount = articleMapper.countByCategoryId(id);
        if (articleCount != null && articleCount > 0) {
            throw new BusinessException(ResultCode.DATA_IN_USE,
                    "分类[" + category.getCategoryName() + "]下关联 " + articleCount + " 篇文章，不能删除");
        }
        removeById(id);
        log.info("删除分类成功，id=" + id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类状态只能是 0（停用）或 1（启用）");
        }
        Category category = getExisting(id);
        category.setStatus(status);
        updateById(category);
        log.info("分类状态变更，id=" + id + "，status=" + status);
    }

    @Override
    public void refreshArticleCount(Long id) {
        Long count = articleMapper.countByCategoryId(id);
        baseMapper.updateArticleCount(id, count == null ? 0 : count.intValue());
    }

    // ==================== 内部辅助 ====================

    /**
     * 校验分类存在。
     */
    private Category getExisting(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "分类 ID 不能为空");
        }
        Category category = getById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在或已删除");
        }
        return category;
    }

    /**
     * 防止把分类挂到自身或自身后代下造成树成环。
     *
     * @param categoryId 被调整的分类 ID
     * @param parentId   新的父分类 ID
     */
    private void checkNoCycle(Long categoryId, Long parentId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        if (parentId.equals(categoryId)) {
            throw new BusinessException(ResultCode.CONFLICT, "父分类不能选择自身");
        }
        // 沿 parentId 链向上追溯，若再次遇到自身则说明形成环
        Set<Long> visited = new HashSet<>();
        Long cursor = parentId;
        while (cursor != null && cursor != 0L) {
            if (!visited.add(cursor)) {
                break;
            }
            if (cursor.equals(categoryId)) {
                throw new BusinessException(ResultCode.CONFLICT, "不能将分类移动到其子分类下，否则会形成循环");
            }
            Category parent = getById(cursor);
            cursor = parent == null ? null : parent.getParentId();
        }
    }

    /**
     * 实体转树节点 VO。
     */
    private CategoryTreeVO convertToTreeVO(Category category) {
        CategoryTreeVO node = new CategoryTreeVO();
        BeanUtils.copyProperties(category, node);
        return node;
    }

    /**
     * 实体转普通 VO。
     */
    private CategoryVO convertToVO(Category category) {
        CategoryVO vo = new CategoryVO();
        BeanUtils.copyProperties(category, vo);
        return vo;
    }
}
