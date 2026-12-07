package com.cms.web.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;
import org.springframework.util.StringUtils;

/**
 * 字符串到枚举的通用转换工厂。
 * <p>
 * 支持按枚举常量名（忽略大小写）或业务编码（反射调用 fromCode）两种方式，
 * 使查询参数中的数字编码或名称都能绑定到枚举字段。
 *
 * @author cms-team
 */
public class StringToEnumConverterFactory implements ConverterFactory<String, Enum<?>> {

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public <T extends Enum<?>> Converter<String, T> getConverter(Class<T> targetType) {
        return new StringToEnum(targetType);
    }

    /**
     * 单个枚举类型的转换器。
     */
    private static final class StringToEnum<T extends Enum<?>> implements Converter<String, T> {

        private final Class<T> enumType;

        private StringToEnum(Class<T> enumType) {
            this.enumType = enumType;
        }

        @Override
        public T convert(String source) {
            if (!StringUtils.hasText(source)) {
                return null;
            }
            String trimmed = source.trim();
            T byName = matchByName(trimmed);
            if (byName != null) {
                return byName;
            }
            T byCode = matchByCode(trimmed);
            if (byCode != null) {
                return byCode;
            }
            throw new IllegalArgumentException("无法转换为枚举 " + enumType.getSimpleName()
                    + "：" + source);
        }

        /**
         * 按枚举常量名匹配，忽略大小写。
         */
        private T matchByName(String source) {
            for (T constant : enumType.getEnumConstants()) {
                if (constant.name().equalsIgnoreCase(source)) {
                    return constant;
                }
            }
            return null;
        }

        /**
         * 反射调用静态 fromCode 方法按编码匹配。
         */
        private T matchByCode(String source) {
            try {
                Integer code = Integer.valueOf(source);
                java.lang.reflect.Method method = enumType.getMethod("fromCode", Integer.class);
                Object result = method.invoke(null, code);
                return enumType.cast(result);
            } catch (Exception ignored) {
                return null;
            }
        }
    }
}
