package com.cms.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 标签新增入参。
 * <p>
 * 标签名称全库唯一，重复名称由服务端拒绝。
 *
 * @author cms-content
 */
public class TagCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 标签名称 */
    @NotBlank(message = "标签名称不能为空")
    @Size(max = 50, message = "标签名称长度不能超过 50 个字符")
    private String tagName;

    /** 标签展示颜色，十六进制色值 */
    @Pattern(regexp = "^$|^#[0-9a-fA-F]{6}$", message = "标签颜色须为 # 开头的 6 位十六进制色值")
    private String tagColor;

    /** 备注 */
    @Size(max = 255, message = "标签备注长度不能超过 255 个字符")
    private String remark;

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
