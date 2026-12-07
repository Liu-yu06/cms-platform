package com.cms.web.dict;

import com.cms.common.enums.ArticleStatusEnum;
import com.cms.common.enums.CommentStatusEnum;
import com.cms.common.enums.ContactTypeEnum;
import com.cms.common.enums.CustomerLevelEnum;
import com.cms.common.enums.CustomerSourceEnum;
import com.cms.common.enums.CustomerStatusEnum;
import com.cms.common.enums.GenderEnum;
import com.cms.common.enums.UserStatusEnum;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Web 字典支持工具。
 * <p>
 * 将业务枚举统一转换为 {@link DictOption} 列表，内部对反射结果做缓存，
 * JSP 页面可直接遍历列表渲染下拉，避免在视图层硬编码字典项。
 *
 * @author cms-team
 */
public final class WebDictSupport {

    /** 字典缓存，键为枚举类名，保证同一枚举只做一次反射转换 */
    private static final Map<String, List<DictOption>> CACHE = new LinkedHashMap<>();

    /** 常用字典名到枚举类型的映射，页面可用简短名称取用 */
    private static final Map<String, Class<? extends Enum<?>>> NAME_MAPPING = new LinkedHashMap<>();

    static {
        NAME_MAPPING.put("userStatus", UserStatusEnum.class);
        NAME_MAPPING.put("gender", GenderEnum.class);
        NAME_MAPPING.put("articleStatus", ArticleStatusEnum.class);
        NAME_MAPPING.put("commentStatus", CommentStatusEnum.class);
        NAME_MAPPING.put("customerLevel", CustomerLevelEnum.class);
        NAME_MAPPING.put("customerSource", CustomerSourceEnum.class);
        NAME_MAPPING.put("customerStatus", CustomerStatusEnum.class);
        NAME_MAPPING.put("contactType", ContactTypeEnum.class);
    }

    private WebDictSupport() {
    }

    /**
     * 按字典短名获取选项列表。
     *
     * @param dictName 字典名，例如 userStatus
     * @return 不可变选项列表，未知名称返回空列表
     */
    public static List<DictOption> options(String dictName) {
        Class<? extends Enum<?>> enumClass = NAME_MAPPING.get(dictName);
        if (enumClass == null) {
            return Collections.emptyList();
        }
        return fromEnum(enumClass);
    }

    /**
     * 将任意符合 getCode/getLabel 约定的枚举转换为选项列表。
     *
     * @param enumClass 枚举类型
     * @return 不可变选项列表
     */
    public static List<DictOption> fromEnum(Class<? extends Enum<?>> enumClass) {
        String key = enumClass.getName();
        synchronized (CACHE) {
            List<DictOption> cached = CACHE.get(key);
            if (cached != null) {
                return cached;
            }
            List<DictOption> converted = convert(enumClass);
            CACHE.put(key, converted);
            return converted;
        }
    }

    /**
     * 反射读取枚举常量的 code 与 label。
     */
    private static List<DictOption> convert(Class<? extends Enum<?>> enumClass) {
        try {
            Enum<?>[] constants = enumClass.getEnumConstants();
            Method codeMethod = enumClass.getMethod("getCode");
            Method labelMethod = enumClass.getMethod("getLabel");
            List<DictOption> result = new ArrayList<>(constants.length);
            for (Enum<?> constant : constants) {
                Object code = codeMethod.invoke(constant);
                Object label = labelMethod.invoke(constant);
                Integer codeValue = ((Number) code).intValue();
                result.add(new DictOption(codeValue, String.valueOf(label)));
            }
            return Collections.unmodifiableList(result);
        } catch (Exception ex) {
            throw new IllegalStateException("转换枚举字典失败：" + enumClass.getName(), ex);
        }
    }

    /**
     * 在指定字典中按编码解析文本，常用于表格展示。
     *
     * @param dictName 字典名
     * @param code 编码
     * @return 命中文本，未命中返回空字符串
     */
    public static String labelOf(String dictName, Integer code) {
        if (code == null) {
            return "";
        }
        for (DictOption option : options(dictName)) {
            if (code.equals(option.getCode())) {
                return option.getLabel();
            }
        }
        return "";
    }

    /**
     * 清空缓存，主要用于测试与热更新场景。
     */
    public static void clearCache() {
        synchronized (CACHE) {
            CACHE.clear();
        }
    }
}
