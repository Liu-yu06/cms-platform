package com.cms.dto;

import javax.validation.constraints.Size;
import java.io.Serializable;

/**
 * 文章多条件分页查询入参。
 * <p>
 * 支持标题模糊、作者模糊、分类、状态、标签 ID 与时间区间组合检索，
 * 排序字段必须命中服务端白名单。
 *
 * @author cms-content
 */
public class ArticleQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 当前页码 */
    private Long pageNum;

    /** 每页条数 */
    private Long pageSize;

    /** 文章标题（模糊匹配） */
    @Size(max = 200, message = "标题关键字长度不能超过 200 个字符")
    private String title;

    /** 作者姓名（模糊匹配） */
    @Size(max = 50, message = "作者关键字长度不能超过 50 个字符")
    private String authorName;

    /** 分类 ID（含子分类由服务端展开） */
    private Long categoryId;

    /** 文章状态：0 草稿 1 待审核 2 已发布 3 驳回 4 已下架 */
    private Integer status;

    /** 标签 ID，按标签过滤文章 */
    private Long tagId;

    /** 创建时间起始（含），格式 yyyy-MM-dd HH:mm:ss */
    private String beginTime;

    /** 创建时间截止（含），格式 yyyy-MM-dd HH:mm:ss */
    private String endTime;

    /** 是否置顶：0 否 1 是 */
    private Integer isTop;

    /** 是否推荐：0 否 1 是 */
    private Integer isRecommend;

    /** 排序字段，多个以逗号分隔，须命中白名单 */
    private String sortFields;

    /** 排序方向，asc 或 desc */
    private String sortOrder;

    public Long getPageNum() {
        return pageNum;
    }

    public void setPageNum(Long pageNum) {
        this.pageNum = pageNum;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public void setPageSize(Long pageSize) {
        this.pageSize = pageSize;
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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public String getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(String beginTime) {
        this.beginTime = beginTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public Integer getIsTop() {
        return isTop;
    }

    public void setIsTop(Integer isTop) {
        this.isTop = isTop;
    }

    public Integer getIsRecommend() {
        return isRecommend;
    }

    public void setIsRecommend(Integer isRecommend) {
        this.isRecommend = isRecommend;
    }

    public String getSortFields() {
        return sortFields;
    }

    public void setSortFields(String sortFields) {
        this.sortFields = sortFields;
    }

    public String getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }
}
