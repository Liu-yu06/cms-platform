package com.cms.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cms.common.BusinessException;
import com.cms.common.PageResult;
import com.cms.common.ResultCode;
import com.cms.common.SecurityUtils;
import com.cms.common.enums.AttachmentTypeEnum;
import com.cms.common.utils.AttachmentStorage;
import com.cms.common.utils.PageUtils;
import com.cms.common.utils.SortUtils;
import com.cms.dto.AttachmentQueryDTO;
import com.cms.entity.Attachment;
import com.cms.mapper.AttachmentMapper;
import com.cms.service.AttachmentService;
import com.cms.vo.AttachmentVO;
import org.apache.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 附件服务实现。
 * <p>
 * 上传时把物理文件写入独立存储目录，数据库只保存相对路径；
 * 下载时按相对路径在存储根目录内定位文件，并使下载次数原子自增；
 * 删除时同时清理物理文件。
 *
 * @author cms-content
 */
@Service
public class AttachmentServiceImpl extends ServiceImpl<AttachmentMapper, Attachment> implements AttachmentService {

    private static final Logger log = Logger.getLogger(AttachmentServiceImpl.class);

    /** 附件物理文件存储根目录 */
    private final File baseDir = AttachmentStorage.resolveBaseDir();

    /** 附件排序字段白名单 */
    private static final Set<String> ATTACH_SORT_WHITELIST = new HashSet<>();

    static {
        ATTACH_SORT_WHITELIST.add("createTime");
        ATTACH_SORT_WHITELIST.add("downloadCount");
        ATTACH_SORT_WHITELIST.add("fileSize");
        ATTACH_SORT_WHITELIST.add("id");
    }

    /** 单文件大小上限：100MB */
    private static final long MAX_FILE_SIZE = 100L * 1024 * 1024;

    @Override
    public PageResult<AttachmentVO> pageAttachments(AttachmentQueryDTO query) {
        Page<AttachmentVO> page = PageUtils.buildPage(query.getPageNum(), query.getPageSize());
        String orderBySql = buildOrderBySql(query);
        IPage<AttachmentVO> resultPage = baseMapper.selectAttachmentPage(page, query, orderBySql);
        for (AttachmentVO vo : resultPage.getRecords()) {
            decorate(vo);
        }
        return PageResult.of(resultPage);
    }

    @Override
    public AttachmentVO getAttachment(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "附件 ID 不能为空");
        }
        AttachmentVO vo = baseMapper.selectAttachmentDetail(id);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "附件不存在或已删除");
        }
        decorate(vo);
        vo.setStored(locateFile(id) != null);
        return vo;
    }

    @Override
    public java.io.File locateFile(Long id) {
        Attachment attachment = getById(id);
        if (attachment == null) {
            return null;
        }
        File target = AttachmentStorage.resolve(baseDir, attachment.getFilePath());
        return target != null && target.isFile() ? target : null;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long uploadAttachment(MultipartFile file, Long articleId, Integer fileType) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "上传文件不能为空");
        }
        if (!AttachmentStorage.isSizeAllowed(file.getSize(), MAX_FILE_SIZE)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件大小超过 100MB 上限");
        }
        String fileName = AttachmentStorage.sanitizeFileName(file.getOriginalFilename());
        String ext = AttachmentStorage.extractExt(fileName);
        String relativePath = AttachmentStorage.buildRelativePath(ext);
        File target = AttachmentStorage.resolve(baseDir, relativePath);
        if (target == null) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "附件存储目录不可用");
        }
        writePhysicalFile(file, target);
        try {
            Integer realType = (fileType == null || !AttachmentTypeEnum.isValidCode(fileType))
                    ? guessFileType(ext) : fileType;
            Long id = saveAttachmentMeta(articleId, fileName, relativePath, null,
                    file.getSize(), realType, ext, file.getContentType());
            Attachment update = new Attachment();
            update.setId(id);
            update.setFileUrl("/api/attachments/" + id + "/file");
            updateById(update);
            log.info("附件上传成功，id=" + id + "，文件名=" + fileName + "，大小=" + file.getSize() + " 字节");
            return id;
        } catch (RuntimeException e) {
            deleteQuietly(target);
            throw e;
        }
    }

    /**
     * 把上传内容写入目标文件，父目录不存在时自动创建。
     */
    private void writePhysicalFile(MultipartFile file, File target) {
        File parent = target.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "附件存储目录创建失败：" + parent);
        }
        try (java.io.InputStream input = file.getInputStream()) {
            java.nio.file.Files.copy(input, target.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (java.io.IOException e) {
            throw new BusinessException(ResultCode.BUSINESS_ERROR, "附件写入磁盘失败");
        }
    }

    /**
     * 静默删除物理文件，仅记录日志，不向上抛出异常。
     */
    private void deleteQuietly(File target) {
        if (target == null) {
            return;
        }
        try {
            java.nio.file.Files.deleteIfExists(target.toPath());
        } catch (java.io.IOException e) {
            log.warn("物理文件删除失败：" + target, e);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveAttachmentMeta(Long articleId, String fileName, String filePath, String fileUrl,
                                   Long fileSize, Integer fileType, String fileExt, String mimeType) {
        if (fileName == null || fileName.trim().length() == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件名不能为空");
        }
        if (fileSize == null || fileSize < 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件大小非法");
        }
        if (fileSize > MAX_FILE_SIZE) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件大小超过 100MB 上限");
        }
        if (fileType == null || !AttachmentTypeEnum.isValidCode(fileType)) {
            fileType = AttachmentTypeEnum.OTHER.getCode();
        }
        Attachment attachment = new Attachment();
        attachment.setArticleId(articleId);
        attachment.setFileName(fileName.trim());
        attachment.setFilePath(filePath);
        attachment.setFileUrl(fileUrl);
        attachment.setFileSize(fileSize);
        attachment.setFileType(fileType);
        attachment.setFileExt(fileExt);
        attachment.setMimeType(mimeType);
        attachment.setDownloadCount(0);
        attachment.setUploadUserId(SecurityUtils.requireUserId());
        save(attachment);
        log.info("附件元数据保存成功，id=" + attachment.getId() + "，文件名=" + attachment.getFileName());
        return attachment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AttachmentVO downloadAttachment(Long id) {
        Attachment attachment = getExisting(id);
        baseMapper.incrementDownloadCount(id);
        attachment.setDownloadCount(attachment.getDownloadCount() == null
                ? 1 : attachment.getDownloadCount() + 1);
        AttachmentVO vo = convert(attachment);
        decorate(vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAttachment(Long id) {
        getExisting(id);
        java.io.File physical = locateFile(id);
        removeById(id);
        deleteQuietly(physical);
        log.info("删除附件成功，id=" + id);
    }

    /**
     * 按文章 ID 查询附件列表（前台文章详情页用）。
     *
     * @param articleId 文章 ID
     * @return 附件 VO 列表
     */
    public List<AttachmentVO> listByArticleId(Long articleId) {
        if (articleId == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文章 ID 不能为空");
        }
        com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Attachment> wrapper =
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<>();
        wrapper.eq(Attachment::getArticleId, articleId)
                .orderByDesc(Attachment::getCreateTime);
        List<Attachment> list = list(wrapper);
        List<AttachmentVO> result = new java.util.ArrayList<>();
        for (Attachment attachment : list) {
            AttachmentVO vo = convert(attachment);
            decorate(vo);
            result.add(vo);
        }
        return result;
    }

    /**
     * 根据扩展名猜测附件类型编码（纯逻辑，可单测）。
     *
     * @param ext 文件扩展名（可空）
     * @return AttachmentTypeEnum 编码
     */
    public static int guessFileType(String ext) {
        if (ext == null) {
            return AttachmentTypeEnum.OTHER.getCode();
        }
        String e = ext.trim().toLowerCase();
        if (e.isEmpty()) {
            return AttachmentTypeEnum.OTHER.getCode();
        }
        switch (e) {
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
            case "webp":
            case "bmp":
            case "svg":
                return AttachmentTypeEnum.IMAGE.getCode();
            case "mp4":
            case "avi":
            case "mov":
            case "mkv":
            case "flv":
            case "wmv":
                return AttachmentTypeEnum.VIDEO.getCode();
            case "mp3":
            case "wav":
            case "flac":
            case "aac":
            case "ogg":
                return AttachmentTypeEnum.AUDIO.getCode();
            case "zip":
            case "rar":
            case "7z":
            case "tar":
            case "gz":
                return AttachmentTypeEnum.ARCHIVE.getCode();
            case "pdf":
            case "doc":
            case "docx":
            case "txt":
            case "md":
            case "xls":
            case "xlsx":
            case "ppt":
            case "pptx":
            case "csv":
            case "sql":
            case "html":
                return AttachmentTypeEnum.DOCUMENT.getCode();
            default:
                return AttachmentTypeEnum.OTHER.getCode();
        }
    }

    // ==================== 内部辅助 ====================

    private Attachment getExisting(Long id) {
        if (id == null) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "附件 ID 不能为空");
        }
        Attachment attachment = getById(id);
        if (attachment == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "附件不存在或已删除");
        }
        return attachment;
    }

    /**
     * 实体转 VO。
     */
    private AttachmentVO convert(Attachment attachment) {
        AttachmentVO vo = new AttachmentVO();
        vo.setId(attachment.getId());
        vo.setArticleId(attachment.getArticleId());
        vo.setFileName(attachment.getFileName());
        vo.setFileUrl(attachment.getFileUrl());
        vo.setFileSize(attachment.getFileSize());
        vo.setFileType(attachment.getFileType());
        vo.setFileExt(attachment.getFileExt());
        vo.setMimeType(attachment.getMimeType());
        vo.setDownloadCount(attachment.getDownloadCount());
        vo.setUploadUserId(attachment.getUploadUserId());
        vo.setCreateTime(attachment.getCreateTime());
        return vo;
    }

    /**
     * 填充展示字段：类型中文描述与可读文件大小。
     */
    private void decorate(AttachmentVO vo) {
        AttachmentTypeEnum typeEnum = AttachmentTypeEnum.fromCode(vo.getFileType());
        vo.setFileTypeLabel(typeEnum == null ? "其它" : typeEnum.getLabel());
        vo.setFileSizeText(formatFileSize(vo.getFileSize()));
    }

    /**
     * 字节数格式化为可读文本（纯逻辑，可单测）。
     *
     * @param bytes 字节数
     * @return 如 240.0 KB
     */
    public static String formatFileSize(Long bytes) {
        if (bytes == null || bytes < 0) {
            return "0 B";
        }
        if (bytes < 1024) {
            return bytes + " B";
        }
        double kb = bytes / 1024.0;
        if (kb < 1024) {
            return String.format("%.1f KB", kb);
        }
        double mb = kb / 1024.0;
        if (mb < 1024) {
            return String.format("%.1f MB", mb);
        }
        double gb = mb / 1024.0;
        return String.format("%.2f GB", gb);
    }

    /**
     * 白名单排序片段拼接。
     */
    private String buildOrderBySql(AttachmentQueryDTO query) {
        List<SortUtils.OrderItem> items = SortUtils.resolve(
                query.getSortFields(), query.getSortOrder(), ATTACH_SORT_WHITELIST);
        if (items.isEmpty()) {
            return null;
        }
        StringBuilder builder = new StringBuilder();
        for (SortUtils.OrderItem item : items) {
            String column;
            switch (item.getField()) {
                case "downloadCount":
                    column = "download_count";
                    break;
                case "fileSize":
                    column = "file_size";
                    break;
                case "id":
                    column = "id";
                    break;
                default:
                    column = "create_time";
            }
            if (builder.length() > 0) {
                builder.append(", ");
            }
            builder.append(column).append(item.isAsc() ? " ASC" : " DESC");
        }
        return builder.toString();
    }
}
