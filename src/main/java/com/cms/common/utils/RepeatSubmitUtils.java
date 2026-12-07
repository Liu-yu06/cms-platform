package com.cms.common.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 防重复提交工具。
 * <p>
 * 以“用户 + 请求路径 + 参数指纹”作为键，记录其最早可再次提交的时间，
 * 间隔内的重复请求判定为重复提交。指纹采用 SHA-256 摘要压缩，
 * 避免长请求体直接作为键，同时保证相同参数得到稳定指纹。
 *
 * @author cms-team
 */
public final class RepeatSubmitUtils {

    /** 键 -> 过期时间戳（毫秒） */
    private static final Map<String, Long> EXPIRE_MAP = new ConcurrentHashMap<>();

    /** 容量软上限，触发惰性清理 */
    private static final int CLEANUP_THRESHOLD = 2048;

    private RepeatSubmitUtils() {
    }

    /**
     * 判定一次请求是否为重复提交，非重复时登记其过期时间。
     *
     * @param identity   用户身份标识（用户 ID 或会话 ID）
     * @param requestUri 请求路径
     * @param payload    请求参数原始内容，可为空
     * @param intervalMs 允许的最小间隔（毫秒）
     * @return true 表示重复提交应拦截；false 表示首次请求放行
     */
    public static boolean isRepeat(String identity, String requestUri,
                                   String payload, long intervalMs) {
        long now = System.currentTimeMillis();
        String key = buildKey(identity, requestUri, payload);

        Long expireAt = EXPIRE_MAP.get(key);
        if (expireAt != null && expireAt > now) {
            return true;
        }
        EXPIRE_MAP.put(key, now + intervalMs);
        cleanupExpired(now);
        return false;
    }

    /**
     * 组装完整缓存键。
     */
    public static String buildKey(String identity, String requestUri, String payload) {
        String safeIdentity = identity == null ? "anonymous" : identity;
        String safeUri = requestUri == null ? "" : requestUri;
        String digest = sha256(payload == null ? "" : payload);
        return safeIdentity + "|" + safeUri + "|" + digest;
    }

    /**
     * 手动清除某身份的全部提交记录。
     */
    public static void clearIdentity(String identity) {
        if (identity == null) {
            return;
        }
        Iterator<Map.Entry<String, Long>> iterator = EXPIRE_MAP.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Long> entry = iterator.next();
            if (entry.getKey().startsWith(identity + "|")) {
                iterator.remove();
            }
        }
    }

    /**
     * 清空全部记录。
     */
    public static void clear() {
        EXPIRE_MAP.clear();
    }

    /**
     * 惰性清理过期键，控制内存占用。
     */
    private static void cleanupExpired(long now) {
        if (EXPIRE_MAP.size() < CLEANUP_THRESHOLD) {
            return;
        }
        Iterator<Map.Entry<String, Long>> iterator = EXPIRE_MAP.entrySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getValue() <= now) {
                iterator.remove();
            }
        }
    }

    /**
     * 计算文本的 SHA-256 十六进制摘要，失败时退化为简单哈希，保证流程不中断。
     */
    private static String sha256(String text) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(text.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                String part = Integer.toHexString(b & 0xff);
                if (part.length() == 1) {
                    hex.append('0');
                }
                hex.append(part);
            }
            return hex.toString();
        } catch (Exception e) {
            return Integer.toHexString(text.hashCode());
        }
    }
}
