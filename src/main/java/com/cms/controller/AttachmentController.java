package com.cms.controller;

import com.cms.annotation.Log;
import com.cms.annotation.RequiresPermission;
import com.cms.common.BusinessException;
import com.cms.common.PageResult;
import com.cms.common.Result;
import com.cms.common.ResultCode;
import com.cms.common.enums.LogBusinessTypeEnum;
import com.cms.common.utils.AttachmentStorage;
import com.cms.dto.AttachmentQueryDTO;
import com.cms.service.AttachmentService;
import com.cms.vo.AttachmentVO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * 附件管理控制器。
 * <p>
 * 提供附件列表、上传登记、文件流下载、下载计数与删除接口。
 * 依赖通过构造器注入。
 *
 * @author cms-content
 */
@RestController
@RequestMapping("/api/attachments")
public class AttachmentController {

    private final AttachmentService attachmentService;

    public AttachmentController(AttachmentService attachmentService) {
        this.attachmentService = attachmentService;
    }

    /**
     * 分页查询附件。
     */
    @GetMapping
    @RequiresPermission("content:attachment:list")
    public Result<PageResult<AttachmentVO>> page(AttachmentQueryDTO query) {
        return Result.success(attachmentService.pageAttachments(query));
    }

    /**
     * 查询附件详情。
     */
    @GetMapping("/{id}")
    @RequiresPermission("content:attachment:list")
    public Result<AttachmentVO> detail(@PathVariable("id") Long id) {
        return Result.success(attachmentService.getAttachment(id));
    }

    /**
     * 上传附件（登录即可）。
     * <p>
     * 物理文件写入存储目录，同时登记文件元数据。
     */
    @PostMapping("/upload")
    @Log(title = "附件上传", businessType = LogBusinessTypeEnum.INSERT)
    public Result<Long> upload(@RequestParam("file") MultipartFile file,
                               @RequestParam(value = "articleId", required = false) Long articleId,
                               @RequestParam(value = "fileType", required = false) Integer fileType) {
        return Result.success("附件上传成功",
                attachmentService.uploadAttachment(file, articleId, fileType));
    }

    /**
     * 下载附件（登录即可）：以文件流返回物理文件，并使下载次数 +1。
     */
    @GetMapping("/{id}/file")
    @Log(title = "附件下载", businessType = LogBusinessTypeEnum.UPDATE)
    public ResponseEntity<byte[]> downloadFile(@PathVariable("id") Long id) throws IOException {
        File file = attachmentService.locateFile(id);
        if (file == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "附件文件不存在或尚未上传");
        }
        byte[] bytes = Files.readAllBytes(file.toPath());
        AttachmentVO vo = attachmentService.downloadAttachment(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        AttachmentStorage.buildContentDisposition(vo.getFileName()))
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .contentLength(bytes.length)
                .body(bytes);
    }

    /**
     * 下载附件：下载次数 +1（仅返回附件信息，不传输文件内容）。
     */
    @PutMapping("/{id}/download")
    @Log(title = "附件下载", businessType = LogBusinessTypeEnum.UPDATE)
    public Result<AttachmentVO> download(@PathVariable("id") Long id) {
        return Result.success(attachmentService.downloadAttachment(id));
    }

    /**
     * 删除附件记录。
     */
    @DeleteMapping("/{id}")
    @Log(title = "附件管理", businessType = LogBusinessTypeEnum.DELETE)
    @RequiresPermission("content:attachment:delete")
    public Result<Void> delete(@PathVariable("id") Long id) {
        attachmentService.deleteAttachment(id);
        return Result.success();
    }
}
