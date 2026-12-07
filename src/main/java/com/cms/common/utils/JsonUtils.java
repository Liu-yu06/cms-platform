package com.cms.common.utils;

import com.cms.common.SystemException;
import com.cms.common.ResultCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON 序列化工具，统一封装 Jackson ObjectMapper。
 *
 * @author cms-team
 */
public final class JsonUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static {
        OBJECT_MAPPER.setDateFormat(new SimpleDateFormat(DateUtils.DATETIME_PATTERN));
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private JsonUtils() {
    }

    /**
     * 获取共享 ObjectMapper，便于高级场景直接使用。
     */
    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    /**
     * 对象序列化为 JSON 字符串。
     */
    public static String toJson(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new SystemException("JSON 序列化失败：" + e.getMessage(), e);
        }
    }

    /**
     * JSON 字符串解析为指定类型对象。
     */
    public static <T> T parseObject(String json, Class<T> clazz) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            throw new SystemException("JSON 反序列化失败：" + e.getMessage(), e);
        }
    }

    /**
     * JSON 字符串解析为带泛型的复杂对象。
     */
    public static <T> T parseObject(String json, TypeReference<T> typeReference) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            throw new SystemException("JSON 泛型反序列化失败：" + e.getMessage(), e);
        }
    }

    /**
     * 解析为列表。
     */
    public static <T> List<T> parseList(String json, Class<T> elementClass) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json,
                    OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, elementClass));
        } catch (JsonProcessingException e) {
            throw new SystemException("JSON 列表解析失败：" + e.getMessage(), e);
        }
    }

    /**
     * 解析为 Map 结构。
     */
    public static Map<String, Object> parseMap(String json) {
        if (StringUtils.isBlank(json)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<Map<String, Object>>() {
            });
        } catch (JsonProcessingException e) {
            throw new SystemException("JSON Map 解析失败：" + e.getMessage(), e);
        }
    }

    /**
     * 同类型体系下的对象转换（如实体转 VO）。
     */
    public static <T> T convertValue(Object source, Class<T> targetClass) {
        if (source == null) {
            return null;
        }
        return OBJECT_MAPPER.convertValue(source, targetClass);
    }

    /**
     * 静默序列化，失败时返回兜底字符串，用于日志等不能抛异常的场景。
     */
    public static String toJsonQuiet(Object object) {
        try {
            return toJson(object);
        } catch (Exception e) {
            return "[unserializable:" + object.getClass().getSimpleName() + "]";
        }
    }

    /**
     * 把对象替换为适合写入日志的形式，避免二进制内容进入日志。
     * <p>
     * 上传文件只保留文件名与大小，字节数组与文件流只记录长度或类型，
     * HTTP 响应体只保留状态码与已净化的正文；数组、集合与 Map 递归处理，其余对象原样返回。
     *
     * @param value 待净化的对象
     * @return 可安全序列化的替代对象
     */
    public static Object sanitizeForLog(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof byte[]) {
            return "[binary " + ((byte[]) value).length + " bytes]";
        }
        if (value instanceof MultipartFile) {
            MultipartFile file = (MultipartFile) value;
            return "[file name=" + file.getOriginalFilename() + ", size=" + file.getSize() + " bytes]";
        }
        if (value instanceof ResponseEntity) {
            ResponseEntity<?> response = (ResponseEntity<?>) value;
            return "[http status=" + response.getStatusCodeValue()
                    + ", body=" + sanitizeForLog(response.getBody()) + "]";
        }
        if (value instanceof InputStream) {
            return "[input stream]";
        }
        if (value instanceof Object[]) {
            Object[] source = (Object[]) value;
            Object[] target = new Object[source.length];
            for (int i = 0; i < source.length; i++) {
                target[i] = sanitizeForLog(source[i]);
            }
            return target;
        }
        if (value instanceof Collection) {
            List<Object> target = new ArrayList<>();
            for (Object item : (Collection<?>) value) {
                target.add(sanitizeForLog(item));
            }
            return target;
        }
        if (value instanceof Map) {
            Map<Object, Object> target = new LinkedHashMap<>();
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) value).entrySet()) {
                target.put(entry.getKey(), sanitizeForLog(entry.getValue()));
            }
            return target;
        }
        return value;
    }

    /**
     * 净化后静默序列化，专用于日志场景。
     *
     * @param object 待记录的对象
     * @return JSON 文本
     */
    public static String toJsonQuietForLog(Object object) {
        return toJsonQuiet(sanitizeForLog(object));
    }
}
