package com.cms.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 附件 VO。
 *
 * @author cms-content
 */
public class AttachmentVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 附件 ID */
    private Long id;

    /** 所属文章 ID */
    private Long articleId;

    /** 原始文件名 */
    private String fileName;

    /** 访问 URL */
    private String fileUrl;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 可读的文件大小描述，如 240.0 KB */
    private String fileSizeText;

    /** 文件类型 */
    private Integer fileType;

    /** 文件类型中文描述 */
    private String fileTypeLabel;

    /** 扩展名 */
    private String fileExt;

    /** MIME 类型 */
    private String mimeType;

    /** 下载次数 */
    private Integer downloadCount;

    /** 上传人 ID */
    private Long uploadUserId;

    /** 上传人姓名（列表与详情页展示用） */
    private String uploadUserName;

    /** 所属文章标题 */
    private String articleTitle;

    /** 物理文件是否存在：true 已存储，false 未存储或缺失 */
    private Boolean stored;

    /** 创建时间 */
    private Date createTime;

    public String getUploadUserName() {
        return uploadUserName;
    }

    public void setUploadUserName(String uploadUserName) {
        this.uploadUserName = uploadUserName;
    }

    public String getArticleTitle() {
        return articleTitle;
    }

    public void setArticleTitle(String articleTitle) {
        this.articleTitle = articleTitle;
    }

    public Boolean getStored() {
        return stored;
    }

    public void setStored(Boolean stored) {
        this.stored = stored;
    }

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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getFileSizeText() {
        return fileSizeText;
    }

    public void setFileSizeText(String fileSizeText) {
        this.fileSizeText = fileSizeText;
    }

    public Integer getFileType() {
        return fileType;
    }

    public void setFileType(Integer fileType) {
        this.fileType = fileType;
    }

    public String getFileTypeLabel() {
        return fileTypeLabel;
    }

    public void setFileTypeLabel(String fileTypeLabel) {
        this.fileTypeLabel = fileTypeLabel;
    }

    public String getFileExt() {
        return fileExt;
    }

    public void setFileExt(String fileExt) {
        this.fileExt = fileExt;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public Integer getDownloadCount() {
        return downloadCount;
    }

    public void setDownloadCount(Integer downloadCount) {
        this.downloadCount = downloadCount;
    }

    public Long getUploadUserId() {
        return uploadUserId;
    }

    public void setUploadUserId(Long uploadUserId) {
        this.uploadUserId = uploadUserId;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
