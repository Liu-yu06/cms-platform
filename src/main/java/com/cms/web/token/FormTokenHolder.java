package com.cms.web.token;

import javax.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * 表单令牌持有器。
 * <p>
 * 在服务端生成一次性随机令牌并登记到会话，表单提交时回传令牌做存在性校验，
 * 校验通过立即移除，从而防止重复提交、刷新重放与跨站伪造。
 *
 * @author cms-team
 */
public final class FormTokenHolder {

    /** 会话中令牌集合的属性名 */
    public static final String SESSION_ATTRIBUTE = "CMS_FORM_TOKEN_SET";

    /** 令牌长度（十六进制字符数） */
    private static final int TOKEN_LENGTH = 32;

    /** 安全随机数生成器，避免可预测令牌 */
    private static final SecureRandom RANDOM = new SecureRandom();

    /** 十六进制字符表 */
    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private FormTokenHolder() {
    }

    /**
     * 生成并登记一个新令牌。
     *
     * @param session 当前会话
     * @return 待写入表单隐藏域的令牌
     */
    public static String issue(HttpSession session) {
        Set<String> tokens = tokenSet(session);
        String token = randomToken();
        tokens.add(token);
        session.setAttribute(SESSION_ATTRIBUTE, tokens);
        return token;
    }

    /**
     * 校验令牌，一次性消费：校验成功后立即移除。
     *
     * @param session 当前会话
     * @param token 表单回传令牌
     * @return true 表示令牌有效且已被消费
     */
    public static boolean consume(HttpSession session, String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        Set<String> tokens = tokenSet(session);
        if (!tokens.contains(token)) {
            return false;
        }
        tokens.remove(token);
        session.setAttribute(SESSION_ATTRIBUTE, tokens);
        return true;
    }

    /**
     * 读取会话中的令牌集合，不存在则创建。
     */
    private static Set<String> tokenSet(HttpSession session) {
        Object stored = session.getAttribute(SESSION_ATTRIBUTE);
        if (stored instanceof Set) {
            @SuppressWarnings("unchecked")
            Set<String> existing = (Set<String>) stored;
            return existing;
        }
        Set<String> created = new HashSet<>();
        return created;
    }

    /**
     * 生成密码学安全的十六进制随机令牌。
     */
    private static String randomToken() {
        byte[] bytes = new byte[TOKEN_LENGTH / 2];
        RANDOM.nextBytes(bytes);
        StringBuilder builder = new StringBuilder(TOKEN_LENGTH);
        for (byte b : bytes) {
            builder.append(HEX[(b >> 4) & 0x0F]);
            builder.append(HEX[b & 0x0F]);
        }
        return builder.toString();
    }

    /**
     * 返回当前会话中尚未消费的令牌数量，便于测试与监控。
     */
    public static int outstanding(HttpSession session) {
        Object stored = session.getAttribute(SESSION_ATTRIBUTE);
        if (stored instanceof Set) {
            return ((Set<?>) stored).size();
        }
        return 0;
    }

    /**
     * 清空会话中的全部令牌。
     */
    public static void clear(HttpSession session) {
        session.setAttribute(SESSION_ATTRIBUTE, Collections.emptySet());
    }
}
