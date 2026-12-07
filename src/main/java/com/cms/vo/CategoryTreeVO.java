package com.cms.vo;

import com.cms.common.utils.TreeUtils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 分类树节点 VO。
 * <p>
 * 实现 {@link TreeUtils.TreeNode} 适配接口，
 * 由 TreeUtils.buildTree 把扁平分类列表组装为多级树返回前端。
 * 注意：TreeUtils 约定的 setChildren 形参泛型绑定主键类型 Long，
 * 内部以原始类型方式写入子节点集合。
 *
 * @author cms-content
 */
public class CategoryTreeVO implements TreeUtils.TreeNode<Long>, Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类 ID */
    private Long id;

    /** 分类名称 */
    private String categoryName;

    /** 父分类 ID */
    private Long parentId;

    /** 分类编码 */
    private String categoryCode;

    /** 排序号 */
    private Integer sortNo;

    /** 图标 */
    private String icon;

    /** 描述 */
    private String description;

    /** 文章数 */
    private Integer articleCount;

    /** 状态 */
    private Integer status;

    /** 子分类集合，初始化为空集合便于 TreeUtils 直接追加 */
    private List<CategoryTreeVO> children = new ArrayList<>();

    @Override
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getCategoryCode() {
        return categoryCode;
    }

    public void setCategoryCode(String categoryCode) {
        this.categoryCode = categoryCode;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getArticleCount() {
        return articleCount;
    }

    public void setArticleCount(Integer articleCount) {
        this.articleCount = articleCount;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    @Override
    public List<?> getChildren() {
        return children;
    }

    /**
     * TreeUtils 内部以原始类型调用此方法写入子节点，
     * 此处做泛型擦除后的兼容赋值。
     */
    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void setChildren(List<Long> children) {
        if (children == null) {
            this.children = new ArrayList<>();
        } else {
            this.children = (List<CategoryTreeVO>) (List) children;
        }
    }

    /**
     * 供业务代码类型安全地读取子节点。
     */
    public List<CategoryTreeVO> getChildList() {
        return children;
    }
}
