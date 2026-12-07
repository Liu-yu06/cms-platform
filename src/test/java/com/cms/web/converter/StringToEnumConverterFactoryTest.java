package com.cms.web.converter;

import com.cms.common.enums.GenderEnum;
import com.cms.common.enums.UserStatusEnum;
import org.junit.Assert;
import org.junit.Test;
import org.springframework.core.convert.converter.Converter;

/**
 * 字符串到枚举转换器工厂单元测试。
 *
 * @author cms-team
 */
public class StringToEnumConverterFactoryTest {

    private final StringToEnumConverterFactory factory = new StringToEnumConverterFactory();

    @Test
    public void testConvertByConstantName() {
        Converter<String, UserStatusEnum> converter = factory.getConverter(UserStatusEnum.class);
        Assert.assertEquals(UserStatusEnum.NORMAL, converter.convert("NORMAL"));
    }

    @Test
    public void testConvertByNameIgnoringCase() {
        Converter<String, GenderEnum> converter = factory.getConverter(GenderEnum.class);
        Assert.assertEquals(GenderEnum.MALE, converter.convert("male"));
    }

    @Test
    public void testConvertByCode() {
        Converter<String, UserStatusEnum> converter = factory.getConverter(UserStatusEnum.class);
        Assert.assertEquals(UserStatusEnum.NORMAL, converter.convert("1"));
    }

    @Test
    public void testBlankReturnsNull() {
        Converter<String, GenderEnum> converter = factory.getConverter(GenderEnum.class);
        Assert.assertNull(converter.convert(""));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testInvalidValueThrows() {
        factory.getConverter(GenderEnum.class).convert("notAValue");
    }
}
