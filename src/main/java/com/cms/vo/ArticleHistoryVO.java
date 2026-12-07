package com.cms.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 文章历史版本列表 VO。
 * <p>
 * 列表只携带版本概要信息，不携带正文，避免一次加载多个大字段。
 *
 * @author cms-content
 */
public class ArticleHistoryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 快照 ID */
    private Long id;

    /** 所属文章 ID */
    private Long articleId;

    /** 版本号 */
    private Integer versionNo;

    /** 快照时的标题 */
    private String title;

    /** 快照时的分类名称 */
    private String categoryName;

    /** 快照时的摘要 */
    private String summary;

    /** 操作人姓名 */
    private String editorName;

    /** 版本产生方式编码 */
    private String changeType;

    /** 版本产生方式中文名 */
    private String changeTypeName;

    /** 存档时间 */
    private Date createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getArticleId() {
        return articleId;
    }

    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }

    public Integer getVersionNo() {
        return versionNo;
    }

    public void setVersionNo(Integer versionNo) {
        this.versionNo = versionNo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getEditorName() {
        return editorName;
    }

    public void setEditorName(String editorName) {
        this.editorName = editorName;
    }

    public String getChangeType() {
        return changeType;
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public String getChangeTypeName() {
        return changeTypeName;
    }

    public void setChangeTypeName(String changeTypeName) {
        this.changeTypeName = changeTypeName;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
