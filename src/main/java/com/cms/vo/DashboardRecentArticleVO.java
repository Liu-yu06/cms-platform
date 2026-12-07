package com.cms.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 仪表盘「最新文章」视图对象。
 * <p>
 * 只取首页卡片所需的少量字段，避免与内容域详情 VO 耦合。
 *
 * @author cms-customer-domain
 */
public class DashboardRecentArticleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 文章主键 */
    private Long id;

    /** 文章标题 */
    private String title;

    /** 作者姓名 */
    private String authorName;

    /** 文章状态编码 */
    private Integer status;

    /** 文章状态中文名 */
    private String statusName;

    /** 分类名称 */
    private String categoryName;

    /** 发布时间 */
    private Date publishTime;

    /** 创建时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusName() {
        return statusName;
    }

    public void setStatusName(String statusName) {
        this.statusName = statusName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Date getPublishTime() {
        return publishTime;
    }

    public void setPublishTime(Date publishTime) {
        this.publishTime = publishTime;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
