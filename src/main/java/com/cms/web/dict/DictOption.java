package com.cms.web.dict;

import java.io.Serializable;

/**
 * 字典选项数据结构。
 * <p>
 * 以统一的编码与文本承载枚举或外部字典项，供 JSP 下拉、单选与标签展示，
 * 与具体业务枚举解耦，便于页面通过 JSTL 直接遍历。
 *
 * @author cms-team
 */
public class DictOption implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 选项编码，对应业务枚举的 code */
    private Integer code;

    /** 选项文本，对应业务枚举的 label */
    private String label;

    public DictOption() {
    }

    public DictOption(Integer code, String label) {
        this.code = code;
        this.label = label;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return "DictOption{code=" + code + ", label='" + label + "'}";
    }
}
