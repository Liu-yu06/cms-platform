package com.cms.common.utils;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

/**
 * Bean 属性拷贝工具测试。
 *
 * @author cms-team
 */
public class BeanCopyUtilsTest {

    /**
     * 测试用源对象。
     */
    public static class SourcePojo {
        private String name;
        private Integer age;
        private String onlyInSource;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }

        public String getOnlyInSource() {
            return onlyInSource;
        }

        public void setOnlyInSource(String onlyInSource) {
            this.onlyInSource = onlyInSource;
        }
    }

    /**
     * 测试用目标对象。
     */
    public static class TargetPojo {
        private String name;
        private Integer age;
        private String extra;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }

        public String getExtra() {
            return extra;
        }

        public void setExtra(String extra) {
            this.extra = extra;
        }
    }

    @Test
    public void testCopyMatchingProperties() {
        SourcePojo source = new SourcePojo();
        source.setName("tom");
        source.setAge(20);
        TargetPojo target = BeanCopyUtils.copy(source, TargetPojo.class);
        Assert.assertEquals("tom", target.getName());
        Assert.assertEquals(Integer.valueOf(20), target.getAge());
    }

    @Test
    public void testCopyNullSource() {
        Assert.assertNull(BeanCopyUtils.copy(null, TargetPojo.class));
    }

    @Test
    public void testCopyList() {
        SourcePojo s1 = new SourcePojo();
        s1.setName("a");
        SourcePojo s2 = new SourcePojo();
        s2.setName("b");
        List<TargetPojo> result = BeanCopyUtils.copyList(
                Arrays.asList(s1, s2), TargetPojo.class);
        Assert.assertEquals(2, result.size());
        Assert.assertEquals("a", result.get(0).getName());
    }

    @Test
    public void testCopyEmptyList() {
        Assert.assertTrue(BeanCopyUtils.copyList(null, TargetPojo.class).isEmpty());
    }

    @Test
    public void testUnmatchedFieldIgnored() {
        SourcePojo source = new SourcePojo();
        source.setOnlyInSource("x");
        TargetPojo target = new TargetPojo();
        BeanCopyUtils.copyProperties(source, target);
        Assert.assertNull(target.getExtra());
    }
}
