package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 文章历史版本实体，对应物理表 cms_article_history。
 * <p>
 * 每次文章修改成功后由切面自动写入一条快照，记录修改后的完整内容；
 * 回滚时先把当前内容存为一条新快照，再把目标版本写回文章，保证任何内容都不会丢失。
 * 快照记录一经写入不再更新，与文章本体解耦，文章删除后仍可按需追溯。
 *
 * @author cms-content
 */
@TableName("cms_article_history")
public class ArticleHistory extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 版本产生方式：编辑保存 */
    public static final String CHANGE_TYPE_EDIT = "edit";

    /** 版本产生方式：回滚前自动存档 */
    public static final String CHANGE_TYPE_ROLLBACK = "rollback";

    /** 所属文章 ID */
    @TableField("article_id")
    private Long articleId;

    /** 版本号，同一文章内从 1 开始递增 */
    @TableField("version_no")
    private Integer versionNo;

    /** 快照时的文章标题 */
    @TableField("title")
    private String title;

    /** 快照时的分类 ID */
    @TableField("category_id")
    private Long categoryId;

    /** 快照时的摘要 */
    @TableField("summary")
    private String summary;

    /** 快照时的正文 */
    @TableField("content")
    private String content;

    /** 快照时的封面图 */
    @TableField("cover_image")
    private String coverImage;

    /** 快照时的文章类型 */
    @TableField("article_type")
    private Integer articleType;

    /** 快照时的转载来源 */
    @TableField("source")
    private String source;

    /** 快照时的转载链接 */
    @TableField("source_url")
    private String sourceUrl;

    /** 产生该版本的操作人 ID */
    @TableField("editor_id")
    private Long editorId;

    /** 产生该版本的操作人姓名 */
    @TableField("editor_name")
    private String editorName;

    /** 版本产生方式：edit 编辑保存 / rollback 回滚前存档 */
    @TableField("change_type")
    private String changeType;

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

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCoverImage() {
        return coverImage;
    }

    public void setCoverImage(String coverImage) {
        this.coverImage = coverImage;
    }

    public Integer getArticleType() {
        return articleType;
    }

    public void setArticleType(Integer articleType) {
        this.articleType = articleType;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSourceUrl() {
        return sourceUrl;
    }

    public void setSourceUrl(String sourceUrl) {
        this.sourceUrl = sourceUrl;
    }

    public Long getEditorId() {
        return editorId;
    }

    public void setEditorId(Long editorId) {
        this.editorId = editorId;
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
}
