package com.cms.annotation;

import org.junit.Assert;
import org.junit.Test;

import java.lang.annotation.ElementType;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

/**
 * 新增注解的保留策略与默认属性测试。
 *
 * @author cms-team
 */
public class AnnotationPresenceTest {

    /**
     * 承载注解的测试目标。
     */
    static class AnnotatedTarget {

        @RepeatSubmit
        public void repeat() {
        }

        @RateLimit(time = 30, count = 5, limitType = RateLimit.LimitType.IP)
        public void limited() {
        }

        @DataScope(deptAlias = "d")
        public void scoped() {
        }

        @Anonymous
        public void open() {
        }
    }

    @Test
    public void testRetentionPolicyRuntime() {
        Assert.assertEquals(RetentionPolicy.RUNTIME,
                RepeatSubmit.class.getAnnotation(java.lang.annotation.Retention.class).value());
        Assert.assertEquals(RetentionPolicy.RUNTIME,
                RateLimit.class.getAnnotation(java.lang.annotation.Retention.class).value());
        Assert.assertEquals(RetentionPolicy.RUNTIME,
                DataScope.class.getAnnotation(java.lang.annotation.Retention.class).value());
        Assert.assertEquals(RetentionPolicy.RUNTIME,
                Anonymous.class.getAnnotation(java.lang.annotation.Retention.class).value());
    }

    @Test
    public void testRepeatSubmitDefaults() throws Exception {
        Method method = AnnotatedTarget.class.getMethod("repeat");
        RepeatSubmit annotation = method.getAnnotation(RepeatSubmit.class);
        Assert.assertEquals(5000L, annotation.interval());
        Assert.assertTrue(annotation.includeParams());
    }

    @Test
    public void testRateLimitAttributes() throws Exception {
        Method method = AnnotatedTarget.class.getMethod("limited");
        RateLimit annotation = method.getAnnotation(RateLimit.class);
        Assert.assertEquals(30, annotation.time());
        Assert.assertEquals(5, annotation.count());
        Assert.assertEquals(RateLimit.LimitType.IP, annotation.limitType());
    }

    @Test
    public void testDataScopeAttributes() throws Exception {
        Method method = AnnotatedTarget.class.getMethod("scoped");
        DataScope annotation = method.getAnnotation(DataScope.class);
        Assert.assertEquals("d", annotation.deptAlias());
        Assert.assertEquals("u", annotation.userAlias());
    }

    @Test
    public void testAnonymousOnMethod() throws Exception {
        Method method = AnnotatedTarget.class.getMethod("open");
        Assert.assertNotNull(method.getAnnotation(Anonymous.class));
    }

    @Test
    public void testAnonymousTargetableOnType() {
        ElementType[] targets = Anonymous.class.getAnnotation(
                java.lang.annotation.Target.class).value();
        boolean hasType = false;
        boolean hasMethod = false;
        for (ElementType target : targets) {
            if (target == ElementType.TYPE) {
                hasType = true;
            }
            if (target == ElementType.METHOD) {
                hasMethod = true;
            }
        }
        Assert.assertTrue(hasType);
        Assert.assertTrue(hasMethod);
    }
}
