package com.cms.common.utils;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 基于固定时间窗的内存限流器。
 * <p>
 * 每个限流键独立维护一个窗口，窗口内累计访问次数，达到阈值后拒绝；
 * 窗口过期后自动重置。本实现为单机教学方案，线程安全，
 * 不依赖 Redis 等外部中间件，集群部署时需替换为分布式实现。
 *
 * @author cms-team
 */
public final class RateLimitUtils {

    /** 窗口容器，键为限流维度，值为当前窗口计数 */
    private static final Map<String, Window> WINDOW_MAP = new ConcurrentHashMap<>();

    /** 容器容量软上限，超过后触发一次过期清理，避免键无限增长 */
    private static final int CLEANUP_THRESHOLD = 2048;

    private RateLimitUtils() {
    }

    /**
     * 尝试获取一次访问许可。
     *
     * @param key          限流键
     * @param timeSeconds  时间窗口（秒）
     * @param maxCount     窗口内最大允许次数
     * @return true 放行；false 已达上限被限流
     */
    public static boolean tryAcquire(String key, int timeSeconds, int maxCount) {
        if (key == null || timeSeconds <= 0 || maxCount <= 0) {
            // 参数非法时不做限流，避免误伤正常请求
            return true;
        }
        long windowMillis = timeSeconds * 1000L;
        long now = System.currentTimeMillis();

        Window window = WINDOW_MAP.compute(key, (k, current) -> {
            if (current == null || current.isExpired(now, windowMillis)) {
                return new Window(now);
            }
            return current;
        });

        boolean allowed = window.incrementAndCheck(maxCount);
        cleanupIfNecessary(now, windowMillis);
        return allowed;
    }

    /**
     * 查询某键当前窗口已用次数，主要用于监控与测试。
     */
    public static int currentCount(String key) {
        Window window = WINDOW_MAP.get(key);
        return window == null ? 0 : window.count.get();
    }

    /**
     * 移除指定键的限流状态，测试或手动解封时使用。
     */
    public static void remove(String key) {
        if (key != null) {
            WINDOW_MAP.remove(key);
        }
    }

    /**
     * 清空全部限流状态。
     */
    public static void clear() {
        WINDOW_MAP.clear();
    }

    /**
     * 超过容量阈值时清理所有已过期窗口。
     */
    private static void cleanupIfNecessary(long now, long windowMillis) {
        if (WINDOW_MAP.size() < CLEANUP_THRESHOLD) {
            return;
        }
        Iterator<Map.Entry<String, Window>> iterator = WINDOW_MAP.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Window> entry = iterator.next();
            if (entry.getValue().isExpired(now, windowMillis)) {
                iterator.remove();
            }
        }
    }

    /**
     * 固定时间窗内部结构。
     */
    private static final class Window {

        /** 窗口起始时间戳 */
        private final long startTime;

        /** 窗口内访问计数 */
        private final AtomicInteger count = new AtomicInteger(0);

        private Window(long startTime) {
            this.startTime = startTime;
        }

        /**
         * 自增并判断是否仍在阈值内。
         */
        private boolean incrementAndCheck(int maxCount) {
            return count.incrementAndGet() <= maxCount;
        }

        /**
         * 判断窗口是否已过期。
         */
        private boolean isExpired(long now, long windowMillis) {
            return now - startTime >= windowMillis;
        }
    }
}
