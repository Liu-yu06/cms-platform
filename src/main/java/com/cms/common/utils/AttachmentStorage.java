package com.cms.common.utils;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

/**
 * 附件物理文件存储工具。
 * <p>
 * 附件的物理文件统一存放在独立的存储根目录下，数据库只保存相对路径；
 * 根目录按“系统属性 {@value #DIR_PROPERTY} → 环境变量 {@value #DIR_ENV} →
 * 用户目录下 {@value #DEFAULT_RELATIVE_DIR}”的顺序解析。
 * 所有方法均为纯逻辑，不依赖 Spring 容器，便于单元测试。
 *
 * @author cms-content
 */
public final class AttachmentStorage {

    /** 存储根目录系统属性名 */
    public static final String DIR_PROPERTY = "cms.upload.dir";

    /** 存储根目录环境变量名 */
    public static final String DIR_ENV = "CMS_UPLOAD_DIR";

    /** 未显式配置时，相对用户目录的默认存储位置 */
    public static final String DEFAULT_RELATIVE_DIR = "cms-platform/upload";

    /** 扩展名最大长度，超长视为非法扩展名 */
    public static final int MAX_EXT_LENGTH = 16;

    /** 原始文件名最大保留长度 */
    public static final int MAX_FILE_NAME_LENGTH = 200;

    private AttachmentStorage() {
    }

    /**
     * 解析存储根目录。
     *
     * @return 存储根目录（可能尚未创建）
     */
    public static File resolveBaseDir() {
        String configured = System.getProperty(DIR_PROPERTY);
        if (isBlank(configured)) {
            configured = System.getenv(DIR_ENV);
        }
        if (isBlank(configured)) {
            return new File(new File(System.getProperty("user.home")), DEFAULT_RELATIVE_DIR);
        }
        return new File(configured.trim());
    }

    /**
     * 规范化扩展名：去空白、转小写、只保留字母数字，非法或为空时返回空串。
     *
     * @param ext 原始扩展名
     * @return 规范化后的扩展名
     */
    public static String normalizeExt(String ext) {
        if (ext == null) {
            return "";
        }
        String value = ext.trim().toLowerCase();
        if (value.isEmpty() || value.length() > MAX_EXT_LENGTH) {
            return "";
        }
        StringBuilder builder = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if ((ch >= 'a' && ch <= 'z') || (ch >= '0' && ch <= '9')) {
                builder.append(ch);
            } else {
                return "";
            }
        }
        return builder.toString();
    }

    /**
     * 从文件名中提取扩展名并规范化。
     *
     * @param fileName 文件名
     * @return 扩展名，没有合法扩展名时返回空串
     */
    public static String extractExt(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        if (dot < 0 || dot == fileName.length() - 1) {
            return "";
        }
        return normalizeExt(fileName.substring(dot + 1));
    }

    /**
     * 清洗原始文件名：去掉路径分隔符与控制字符，超长时截断并保留扩展名。
     *
     * @param originalName 上传时的原始文件名
     * @return 可安全展示与保存的文件名
     */
    public static String sanitizeFileName(String originalName) {
        if (isBlank(originalName)) {
            return "unnamed";
        }
        String name = originalName.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }
        StringBuilder builder = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char ch = name.charAt(i);
            if (ch >= 0x20 && ch != 0x7f && ch != '"' && ch != ';') {
                builder.append(ch);
            }
        }
        name = builder.toString().trim();
        if (name.isEmpty()) {
            return "unnamed";
        }
        if (name.length() > MAX_FILE_NAME_LENGTH) {
            String ext = extractExt(name);
            int keep = MAX_FILE_NAME_LENGTH - (ext.isEmpty() ? 0 : ext.length() + 1);
            name = name.substring(0, keep) + (ext.isEmpty() ? "" : "." + ext);
        }
        return name;
    }

    /**
     * 生成存储相对路径：按日期分目录，文件名使用随机 UUID，避免重名覆盖。
     *
     * @param ext 已规范化的扩展名，可空
     * @return 形如 2026/12/04/uuid.pdf 的相对路径
     */
    public static String buildRelativePath(String ext) {
        String dayPath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        String safeExt = normalizeExt(ext);
        return dayPath + "/" + UUID.randomUUID().toString().replace("-", "")
                + (safeExt.isEmpty() ? "" : "." + safeExt);
    }

    /**
     * 在存储根目录下定位文件。
     * <p>
     * 相对路径为空、包含“..”、或规范化后逃逸出根目录时返回 null，防止路径穿越。
     *
     * @param baseDir       存储根目录
     * @param relativePath  相对路径
     * @return 根目录内的文件对象；路径非法时返回 null
     */
    public static File resolve(File baseDir, String relativePath) {
        if (baseDir == null || isBlank(relativePath)) {
            return null;
        }
        String normalized = relativePath.replace('\\', '/');
        if (normalized.startsWith("/") || normalized.contains("..") || normalized.contains(":")) {
            return null;
        }
        try {
            File root = baseDir.getCanonicalFile();
            File target = new File(root, normalized).getCanonicalFile();
            String rootPath = root.getAbsolutePath();
            String targetPath = target.getAbsolutePath();
            if (!targetPath.startsWith(rootPath + File.separator)) {
                return null;
            }
            return target;
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * 判断指定字节大小是否在允许范围内。
     *
     * @param size         文件字节数
     * @param maxSizeBytes 上限字节数
     * @return 在范围内返回 true
     */
    public static boolean isSizeAllowed(Long size, long maxSizeBytes) {
        return size != null && size >= 0 && size <= maxSizeBytes;
    }

    /**
     * 构造 Content-Disposition 响应头的取值，同时给出 ASCII 回退文件名与 UTF-8 编码文件名。
     *
     * @param fileName 展示用文件名
     * @return 形如 attachment; filename="a.pdf"; filename*=UTF-8''%E6%B5%8B.pdf
     */
    public static String buildContentDisposition(String fileName) {
        String safeName = sanitizeFileName(fileName);
        StringBuilder ascii = new StringBuilder(safeName.length());
        for (int i = 0; i < safeName.length(); i++) {
            char ch = safeName.charAt(i);
            ascii.append(ch < 0x20 || ch > 0x7e ? '_' : ch);
        }
        String encoded;
        try {
            encoded = URLEncoder.encode(safeName, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            encoded = ascii.toString();
        }
        return "attachment; filename=\"" + ascii + "\"; filename*=UTF-8''" + encoded;
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
