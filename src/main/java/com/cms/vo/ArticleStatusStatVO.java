package com.cms.vo;

import java.io.Serializable;

/**
 * 文章状态分布统计 VO。
 * <p>
 * 仪表盘按文章状态分组统计各状态数量。
 *
 * @author cms-content
 */
public class ArticleStatusStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 文章状态：0 草稿 1 待审核 2 已发布 3 驳回 4 已下架 */
    private Integer status;

    /** 状态中文描述 */
    private String statusLabel;

    /** 该状态下文章数量 */
    private Long count;

    public ArticleStatusStatVO() {
    }

    public ArticleStatusStatVO(Integer status, String statusLabel, Long count) {
        this.status = status;
        this.statusLabel = statusLabel;
        this.count = count;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusLabel() {
        return statusLabel;
    }

    public void setStatusLabel(String statusLabel) {
        this.statusLabel = statusLabel;
    }

    public Long getCount() {
        return count;
    }

    public void setCount(Long count) {
        this.count = count;
    }
}
