package com.cms.common.utils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 轻量级 Bean 属性拷贝工具。
 * <p>
 * 基于反射在同名字段之间拷贝属性，目标字段缺失或类型不兼容时自动跳过，
 * 不依赖 Spring 的 BeanUtils，便于在纯 Java 环境中复用。
 * 仅用于 DTO / VO / Entity 之间的平级转换，不做深层嵌套转换。
 *
 * @author cms-team
 */
public final class BeanCopyUtils {

    /** 类字段缓存，避免每次拷贝都重复反射获取字段 */
    private static final Map<Class<?>, List<Field>> FIELD_CACHE = new HashMap<>();

    private BeanCopyUtils() {
    }

    /**
     * 将源对象属性拷贝到已存在的目标对象。
     *
     * @param source 源对象
     * @param target 目标对象
     */
    public static void copyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        Map<String, Field> targetFields = mapByName(target.getClass());
        for (Field sourceField : collectFields(source.getClass())) {
            Field targetField = targetFields.get(sourceField.getName());
            if (targetField == null || !isAssignable(sourceField, targetField)) {
                continue;
            }
            try {
                sourceField.setAccessible(true);
                targetField.setAccessible(true);
                targetField.set(target, sourceField.get(source));
            } catch (IllegalAccessException e) {
                // 单字段失败不影响其余字段拷贝
                throw new IllegalStateException("属性拷贝失败：" + sourceField.getName(), e);
            }
        }
    }

    /**
     * 拷贝并创建指定类型的目标实例。
     */
    public static <T> T copy(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        try {
            T target = targetClass.getDeclaredConstructor().newInstance();
            copyProperties(source, target);
            return target;
        } catch (Exception e) {
            throw new IllegalStateException("对象实例化失败：" + targetClass.getSimpleName(), e);
        }
    }

    /**
     * 批量拷贝列表。
     */
    public static <S, T> List<T> copyList(List<S> sourceList, Class<T> targetClass) {
        List<T> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(sourceList)) {
            return result;
        }
        for (S source : sourceList) {
            T target = copy(source, targetClass);
            if (target != null) {
                result.add(target);
            }
        }
        return result;
    }

    /**
     * 将字段收集为按名称索引的 Map，含父类字段。
     */
    private static Map<String, Field> mapByName(Class<?> clazz) {
        Map<String, Field> map = new HashMap<>();
        for (Field field : collectFields(clazz)) {
            map.put(field.getName(), field);
        }
        return map;
    }

    /**
     * 递归收集类及其父类的实例字段，跳过静态与瞬态字段。
     */
    private static List<Field> collectFields(Class<?> clazz) {
        synchronized (FIELD_CACHE) {
            List<Field> cached = FIELD_CACHE.get(clazz);
            if (cached != null) {
                return cached;
            }
            List<Field> fields = new ArrayList<>();
            Class<?> current = clazz;
            while (current != null && current != Object.class) {
                for (Field field : current.getDeclaredFields()) {
                    int modifiers = field.getModifiers();
                    if (!Modifier.isStatic(modifiers) && !Modifier.isTransient(modifiers)) {
                        fields.add(field);
                    }
                }
                current = current.getSuperclass();
            }
            FIELD_CACHE.put(clazz, fields);
            return fields;
        }
    }

    /**
     * 判断源字段值是否可赋值给目标字段。
     */
    private static boolean isAssignable(Field source, Field target) {
        Class<?> sourceType = source.getType();
        Class<?> targetType = target.getType();
        if (targetType.isAssignableFrom(sourceType)) {
            return true;
        }
        return wrapperOf(targetType).isAssignableFrom(wrapperOf(sourceType));
    }

    /**
     * 基本类型转包装类型，便于跨基本类型/包装类型比较。
     */
    private static Class<?> wrapperOf(Class<?> type) {
        if (!type.isPrimitive()) {
            return type;
        }
        if (type == int.class) {
            return Integer.class;
        }
        if (type == long.class) {
            return Long.class;
        }
        if (type == boolean.class) {
            return Boolean.class;
        }
        if (type == double.class) {
            return Double.class;
        }
        if (type == float.class) {
            return Float.class;
        }
        if (type == short.class) {
            return Short.class;
        }
        if (type == byte.class) {
            return Byte.class;
        }
        if (type == char.class) {
            return Character.class;
        }
        return type;
    }
}
