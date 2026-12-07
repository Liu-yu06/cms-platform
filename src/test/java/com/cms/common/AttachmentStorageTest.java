package com.cms.common;

import com.cms.common.utils.AttachmentStorage;
import com.cms.common.utils.JsonUtils;
import org.junit.Test;
import org.springframework.http.ResponseEntity;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * 附件物理存储工具与日志净化的纯逻辑测试，不启动 Spring 容器。
 *
 * @author cms-content
 */
public class AttachmentStorageTest {

    // ==================== 扩展名 ====================

    /** 扩展名规范化：去空白、转小写 */
    @Test
    public void normalizeExt_lowerAndTrim() {
        assertEquals("pdf", AttachmentStorage.normalizeExt(" PDF "));
        assertEquals("", AttachmentStorage.normalizeExt("tar.gz"));
    }

    /** 扩展名规范化：非法字符或超长返回空串 */
    @Test
    public void normalizeExt_invalidReturnsEmpty() {
        assertEquals("", AttachmentStorage.normalizeExt("ex e"));
        assertEquals("", AttachmentStorage.normalizeExt("a.b"));
        assertEquals("", AttachmentStorage.normalizeExt("abcdefghijklmnopq"));
        assertEquals("", AttachmentStorage.normalizeExt(null));
    }

    /** 从文件名提取扩展名 */
    @Test
    public void extractExt_fromFileName() {
        assertEquals("docx", AttachmentStorage.extractExt("实验报告.DOCX"));
        assertEquals("", AttachmentStorage.extractExt("README"));
        assertEquals("", AttachmentStorage.extractExt("archive."));
        assertEquals("", AttachmentStorage.extractExt(null));
    }

    // ==================== 文件名清洗 ====================

    /** 文件名清洗：去掉浏览器可能携带的路径前缀 */
    @Test
    public void sanitizeFileName_stripsPath() {
        assertEquals("报告.pdf", AttachmentStorage.sanitizeFileName("C:\\Users\\test\\报告.pdf"));
        assertEquals("a.txt", AttachmentStorage.sanitizeFileName("/tmp/dir/a.txt"));
    }

    /** 文件名清洗：空名回退为 unnamed，超长名截断并保留扩展名 */
    @Test
    public void sanitizeFileName_fallbackAndTruncate() {
        assertEquals("unnamed", AttachmentStorage.sanitizeFileName("   "));
        assertEquals("unnamed", AttachmentStorage.sanitizeFileName(null));
        StringBuilder longName = new StringBuilder();
        for (int i = 0; i < 300; i++) {
            longName.append('a');
        }
        String truncated = AttachmentStorage.sanitizeFileName(longName + ".pdf");
        assertEquals(AttachmentStorage.MAX_FILE_NAME_LENGTH, truncated.length());
        assertTrue(truncated.endsWith(".pdf"));
    }

    // ==================== 相对路径 ====================

    /** 相对路径形如 yyyy/MM/dd/uuid.ext，且同秒内两次生成不重名 */
    @Test
    public void buildRelativePath_uniqueWithDateDir() {
        String first = AttachmentStorage.buildRelativePath("pdf");
        String second = AttachmentStorage.buildRelativePath("pdf");
        assertTrue(first.matches("\\d{4}/\\d{2}/\\d{2}/[0-9a-f]{32}\\.pdf"));
        assertFalse(first.equals(second));
        assertFalse(AttachmentStorage.buildRelativePath("").endsWith("."));
    }

    /** 路径解析：根目录内的相对路径可定位，穿越路径返回 null */
    @Test
    public void resolve_rejectsTraversal() {
        File base = new File(System.getProperty("java.io.tmpdir"), "cms-storage-test");
        File inside = AttachmentStorage.resolve(base, "2026/12/04/abc.pdf");
        assertNotNull(inside);
        assertTrue(inside.getAbsolutePath().startsWith(base.getAbsolutePath()));
        assertNull(AttachmentStorage.resolve(base, "../secret.txt"));
        assertNull(AttachmentStorage.resolve(base, "/etc/passwd"));
        assertNull(AttachmentStorage.resolve(base, "C:/windows/win.ini"));
        assertNull(AttachmentStorage.resolve(base, null));
        assertNull(AttachmentStorage.resolve(null, "a.txt"));
    }

    /** 文件大小范围判断 */
    @Test
    public void isSizeAllowed_boundary() {
        long limit = 1024L;
        assertTrue(AttachmentStorage.isSizeAllowed(0L, limit));
        assertTrue(AttachmentStorage.isSizeAllowed(1024L, limit));
        assertFalse(AttachmentStorage.isSizeAllowed(1025L, limit));
        assertFalse(AttachmentStorage.isSizeAllowed(-1L, limit));
        assertFalse(AttachmentStorage.isSizeAllowed(null, limit));
    }

    // ==================== 下载响应头 ====================

    /** 下载响应头：同时给出 ASCII 回退名与 UTF-8 编码名 */
    @Test
    public void buildContentDisposition_chineseName() {
        String header = AttachmentStorage.buildContentDisposition("测试 报告.pdf");
        assertTrue(header.startsWith("attachment; filename=\""));
        assertTrue(header.contains("; filename*=UTF-8''"));
        assertFalse(header.contains("测试"));
        assertTrue(header.contains("%20"));
    }

    /** 下载响应头：引号与换行不会破坏响应头结构 */
    @Test
    public void buildContentDisposition_stripsHeaderBreakers() {
        String header = AttachmentStorage.buildContentDisposition("a\"b\r\nc.txt");
        assertFalse(header.contains("\r"));
        assertFalse(header.contains("\n"));
        assertEquals(2, countChar(header, '"'));
        assertTrue(header.contains("filename=\"abc.txt\""));
    }

    // ==================== 日志净化 ====================

    /** 字节数组与响应体只记录长度，不进入日志 */
    @Test
    public void sanitizeForLog_binaryAndResponse() {
        byte[] bytes = new byte[10];
        assertEquals("[binary 10 bytes]", JsonUtils.sanitizeForLog(bytes));
        ResponseEntity<byte[]> response = ResponseEntity.ok(bytes);
        String text = JsonUtils.toJsonQuietForLog(response);
        assertEquals("\"[http status=200, body=[binary 10 bytes]]\"", text);
    }

    /** 数组、集合与 Map 递归净化，普通对象保持不变 */
    @Test
    public void sanitizeForLog_recursive() {
        List<Object> list = new ArrayList<>();
        list.add(new byte[3]);
        list.add("ok");
        Map<String, Object> map = new HashMap<>();
        map.put("items", list);
        String text = JsonUtils.toJsonQuietForLog(new Object[]{map, 7L});
        assertTrue(text.contains("\"[binary 3 bytes]\""));
        assertTrue(text.contains("\"ok\""));
        assertTrue(text.contains("7"));
        assertEquals("plain", JsonUtils.sanitizeForLog("plain"));
        assertNull(JsonUtils.sanitizeForLog(null));
    }

    private int countChar(String text, char target) {
        int count = 0;
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == target) {
                count++;
            }
        }
        return count;
    }
}
