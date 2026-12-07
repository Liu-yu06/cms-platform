package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 分类新增入参。
 *
 * @author cms-content
 */
public class CategoryCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 分类名称 */
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称长度不能超过 100 个字符")
    private String categoryName;

    /** 父分类 ID，0 表示顶级分类 */
    private Long parentId;

    /** 分类编码，仅允许小写字母、数字与短横线 */
    @Pattern(regexp = "^[a-z0-9-]{0,50}$", message = "分类编码仅允许小写字母、数字与短横线")
    private String categoryCode;

    /** 显示排序号 */
    private Integer sortNo;

    /** 分类图标 */
    @Size(max = 100, message = "分类图标长度不能超过 100 个字符")
    private String icon;

    /** 分类描述 */
    @Size(max = 255, message = "分类描述长度不能超过 255 个字符")
    private String description;

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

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
}
