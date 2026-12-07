package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 标签修改入参。
 *
 * @author cms-content
 */
public class TagUpdateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 标签主键 */
    @NotNull(message = "标签 ID 不能为空")
    private Long id;

    /** 标签名称 */
    @NotBlank(message = "标签名称不能为空")
    @Size(max = 50, message = "标签名称长度不能超过 50 个字符")
    private String tagName;

    /** 标签展示颜色 */
    @Pattern(regexp = "^$|^#[0-9a-fA-F]{6}$", message = "标签颜色须为 # 开头的 6 位十六进制色值")
    private String tagColor;

    /** 备注 */
    @Size(max = 255, message = "标签备注长度不能超过 255 个字符")
    private String remark;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTagName() {
        return tagName;
    }

    public void setTagName(String tagName) {
        this.tagName = tagName;
    }

    public String getTagColor() {
        return tagColor;
    }

    public void setTagColor(String tagColor) {
        this.tagColor = tagColor;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }
}
