package com.cms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.cms.common.PageResult;
import com.cms.dto.AttachmentQueryDTO;
import com.cms.entity.Attachment;
import com.cms.vo.AttachmentVO;

/**
 * 附件服务接口。
 *
 * @author cms-content
 */
public interface AttachmentService extends IService<Attachment> {

    /**
     * 分页查询附件。
     *
     * @param query 查询条件
     * @return 分页结果
     */
    PageResult<AttachmentVO> pageAttachments(AttachmentQueryDTO query);

    /**
     * 查询附件详情。
     *
     * @param id 附件 ID
     * @return 附件 VO
     */
    AttachmentVO getAttachment(Long id);

    /**
     * 记录上传成功的附件元数据。
     *
     * @param articleId   所属文章 ID，可空
     * @param fileName    原始文件名
     * @param filePath    服务器存储路径
     * @param fileUrl     访问 URL
     * @param fileSize    文件大小（字节）
     * @param fileType    文件类型编码
     * @param fileExt     扩展名
     * @param mimeType    MIME 类型
     * @return 新附件 ID
     */
    Long saveAttachmentMeta(Long articleId, String fileName, String filePath, String fileUrl,
                            Long fileSize, Integer fileType, String fileExt, String mimeType);

    /**
     * 下载附件：下载次数 +1 并返回附件信息。
     *
     * @param id 附件 ID
     * @return 附件 VO
     */
    AttachmentVO downloadAttachment(Long id);

    /**
     * 上传附件：物理文件写入存储目录，并登记元数据。
     * <p>
     * 文件按“日期目录/UUID.扩展名”存放，数据库仅保存相对路径；
     * 元数据登记失败时回写删除已写入的物理文件。
     *
     * @param file      上传文件
     * @param articleId 所属文章 ID，可空
     * @param fileType  文件类型编码，为空时按扩展名推断
     * @return 新附件 ID
     */
    Long uploadAttachment(org.springframework.web.multipart.MultipartFile file,
                          Long articleId, Integer fileType);

    /**
     * 定位附件的物理文件。
     *
     * @param id 附件 ID
     * @return 存储目录内的文件对象；文件不存在或路径非法时返回 null
     */
    java.io.File locateFile(Long id);

    /**
     * 删除附件记录。
     *
     * @param id 附件 ID
     */
    void deleteAttachment(Long id);
}
