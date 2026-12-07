package com.cms.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * 文章附件实体。
 * <p>
 * 对应物理表 cms_attachment，记录上传文件的元数据：
 * 文件名、存储路径、访问 URL、大小、类型、MIME 与下载次数。
 * 该表没有独立的业务状态列，对父类 status 做存在性遮蔽。
 *
 * @author cms-content
 */
@TableName("cms_attachment")
public class Attachment extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 所属文章 ID，可空（未关联文章的临时资源） */
    @TableField("article_id")
    private Long articleId;

    /** 原始文件名 */
    @TableField("file_name")
    private String fileName;

    /** 服务器存储路径 */
    @TableField("file_path")
    private String filePath;

    /** 对外访问 URL */
    @TableField("file_url")
    private String fileUrl;

    /** 文件大小，单位字节 */
    @TableField("file_size")
    private Long fileSize;

    /** 文件类型：1 图片 2 文档 3 视频 4 音频 5 压缩包 6 其它 */
    @TableField("file_type")
    private Integer fileType;

    /** 文件扩展名，如 pdf、zip */
    @TableField("file_ext")
    private String fileExt;

    /** MIME 类型 */
    @TableField("mime_type")
    private String mimeType;

    /** 累计下载次数 */
    @TableField("download_count")
    private Integer downloadCount;

    /** 上传人用户 ID */
    @TableField("upload_user_id")
    private Long uploadUserId;

    /**
     * 遮蔽父类 status 映射：cms_attachment 表无 status 列。
     * 子类同名字段在 MyBatis-Plus 字段解析中覆盖父类，
     * exist=false 使其不参与任何 SQL 列映射。
     */
    @TableField(exist = false)
    private Integer status;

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

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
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

    public Integer getFileType() {
        return fileType;
    }

    public void setFileType(Integer fileType) {
        this.fileType = fileType;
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

    @Override
    public Integer getStatus() {
        return status;
    }

    @Override
    public void setStatus(Integer status) {
        this.status = status;
    }
}
