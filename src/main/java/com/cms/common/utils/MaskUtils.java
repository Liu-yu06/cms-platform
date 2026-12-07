package com.cms.common.utils;

/**
 * 敏感数据脱敏工具，用于列表与日志展示。
 *
 * @author cms-team
 */
public final class MaskUtils {

    /** 邮箱用户名固定脱敏星号，避免暴露原始长度 */
    private static final String EMAIL_MASK = "*****";

    /** 银行卡号固定脱敏星号 */
    private static final String BANK_MASK = "********";

    private MaskUtils() {
    }

    /**
     * 手机号脱敏：保留前 3 位与后 4 位。
     * 例如 13812345678 -> 138****5678
     */
    public static String maskPhone(String phone) {
        if (StringUtils.isBlank(phone) || phone.length() < 7) {
            return phone;
        }
        int prefixLength = 3;
        int suffixLength = 4;
        String prefix = phone.substring(0, prefixLength);
        String suffix = phone.substring(phone.length() - suffixLength);
        // 星号数至少 4 个，避免短号码时中间无掩码
        int maskCount = Math.max(4, phone.length() - prefixLength - suffixLength);
        return prefix + repeatMask(maskCount) + suffix;
    }

    /**
     * 邮箱脱敏：用户名仅保留首字符，域名保留。
     * 例如 zhangsan@corp.com -> z*****@corp.com
     */
    public static String maskEmail(String email) {
        if (StringUtils.isBlank(email) || !email.contains("@")) {
            return email;
        }
        int atIndex = email.indexOf('@');
        String username = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        if (username.length() <= 1) {
            return "*" + domain;
        }
        return username.charAt(0) + EMAIL_MASK + domain;
    }

    /**
     * 身份证号脱敏：保留前 6 位与后 4 位。
     */
    public static String maskIdCard(String idCard) {
        if (StringUtils.isBlank(idCard) || idCard.length() < 10) {
            return idCard;
        }
        String prefix = idCard.substring(0, 6);
        String suffix = idCard.substring(idCard.length() - 4);
        return prefix + repeatMask(idCard.length() - 10) + suffix;
    }

    /**
     * 银行卡号脱敏：保留后 4 位。
     */
    public static String maskBankCard(String bankCard) {
        if (StringUtils.isBlank(bankCard) || bankCard.length() <= 4) {
            return bankCard;
        }
        return BANK_MASK + bankCard.substring(bankCard.length() - 4);
    }

    /**
     * 中文姓名脱敏：两个字保留姓氏，三个字及以上保留首尾。
     */
    public static String maskName(String name) {
        if (StringUtils.isBlank(name)) {
            return name;
        }
        if (name.length() == 1) {
            return name;
        }
        if (name.length() == 2) {
            return name.charAt(0) + "*";
        }
        return name.charAt(0) + repeatMask(name.length() - 2) + name.charAt(name.length() - 1);
    }

    /**
     * 生成指定数量的脱敏星号。
     */
    private static String repeatMask(int count) {
        if (count <= 0) {
            return "";
        }
        StringBuilder builder = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            builder.append('*');
        }
        return builder.toString();
    }
}
