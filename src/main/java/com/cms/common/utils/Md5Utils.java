package com.cms.common.utils;

import com.cms.common.Constants;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * 密码加盐哈希工具。
 * <p>
 * 自实现 MD5 + 随机盐 + 多轮迭代方案，用户密码永不明文存储；
 * 盐值按用户独立生成并落库，校验时取该用户盐值重新计算比对。
 *
 * @author cms-team
 */
public final class Md5Utils {

    /** 随机盐候选字符（去除易混淆字符） */
    private static final char[] SALT_ALPHABET =
            "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789".toCharArray();

    /** 十六进制输出字符 */
    private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private Md5Utils() {
    }

    /**
     * 生成指定长度的随机盐。
     */
    public static String generateSalt() {
        StringBuilder salt = new StringBuilder(Constants.SALT_LENGTH);
        for (int i = 0; i < Constants.SALT_LENGTH; i++) {
            int index = SECURE_RANDOM.nextInt(SALT_ALPHABET.length);
            salt.append(SALT_ALPHABET[index]);
        }
        return salt.toString();
    }

    /**
     * 对原始密码加盐并多轮哈希。
     *
     * @param rawPassword 明文密码
     * @param salt        用户专属盐值
     * @return 十六进制摘要字符串
     */
    public static String encrypt(String rawPassword, String salt) {
        if (rawPassword == null || salt == null) {
            throw new IllegalArgumentException("密码与盐值均不能为空");
        }
        String digestInput = salt + rawPassword;
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            byte[] digestBytes = digestInput.getBytes(StandardCharsets.UTF_8);
            for (int round = 0; round < Constants.PASSWORD_HASH_ITERATIONS; round++) {
                digestBytes = messageDigest.digest(digestBytes);
                messageDigest.reset();
            }
            return bytesToHex(digestBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前 JDK 不支持 MD5 摘要算法", e);
        }
    }

    /**
     * 校验明文密码与库中摘要是否匹配。
     *
     * @param rawPassword   待校验明文
     * @param salt          用户盐值
     * @param storedDigest  库中存储的摘要
     * @return 匹配返回 true
     */
    public static boolean matches(String rawPassword, String salt, String storedDigest) {
        if (rawPassword == null || salt == null || storedDigest == null) {
            return false;
        }
        String actualDigest = encrypt(rawPassword, salt);
        return slowEquals(actualDigest, storedDigest);
    }

    /**
     * 字节数组转十六进制字符串。
     */
    private static String bytesToHex(byte[] bytes) {
        char[] output = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int value = bytes[i] & 0xFF;
            output[i * 2] = HEX_DIGITS[value >>> 4];
            output[i * 2 + 1] = HEX_DIGITS[value & 0x0F];
        }
        return new String(output);
    }

    /**
     * 定长比较，降低时序侧信道风险。
     */
    private static boolean slowEquals(String first, String second) {
        if (first.length() != second.length()) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < first.length(); i++) {
            diff |= first.charAt(i) ^ second.charAt(i);
        }
        return diff == 0;
    }
}
