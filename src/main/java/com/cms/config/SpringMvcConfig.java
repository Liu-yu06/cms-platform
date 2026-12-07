package com.cms.config;

import com.cms.interceptor.LoginInterceptor;
import com.cms.web.converter.StringToDateConverter;
import com.cms.web.converter.StringToEnumConverterFactory;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.ByteArrayHttpMessageConverter;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.validation.Validator;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;

import javax.annotation.Resource;
import java.text.SimpleDateFormat;
import java.util.List;

/**
 * Spring MVC 子容器配置。
 * <p>
 * 负责 Controller 扫描、JSON 消息转换、multipart 文件上传解析、JSR-303 校验器、
 * 登录拦截器与静态资源映射。
 *
 * @author cms-team
 */
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = {"com.cms.controller", "com.cms.interceptor", "com.cms.aspect"})
@EnableAspectJAutoProxy(exposeProxy = true)
public class SpringMvcConfig implements WebMvcConfigurer {

    @Resource
    private LoginInterceptor loginInterceptor;

    /**
     * 自定义 Jackson 消息转换器，统一日期格式并容忍未知字段；
     * 同时注册字节流转换器，用于附件下载等直接返回二进制内容的接口。
     */
    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        ObjectMapper objectMapper = Jackson2ObjectMapperBuilder.json().build();
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.setSerializationInclusion(JsonInclude.Include.ALWAYS);
        MappingJackson2HttpMessageConverter jacksonConverter =
                new MappingJackson2HttpMessageConverter(objectMapper);
        // 字节流转换器需排在 JSON 转换器之前，否则 byte[] 会被当作对象做 Base64 编码
        converters.add(new ByteArrayHttpMessageConverter());
        converters.add(jacksonConverter);
    }

    /**
     * 注册登录拦截器，放行认证接口、静态资源与 Druid 监控页。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        // 认证放行接口
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/auth/captcha",
                        // 前端静态资源与页面
                        "/",
                        "/login",
                        "/favicon.ico",
                        "/pages/**",
                        "/static/**",
                        // Druid 自带监控页（内置登录口令）
                        "/druid/**"
                );
    }

    /**
     * 将 webapp 下的静态目录映射为可直接访问的 URL。
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**").addResourceLocations("/static/");
        registry.addResourceHandler("/pages/**").addResourceLocations("/pages/");
    }

    /**
     * Servlet 3.0 标准的 multipart 解析器，驱动 @RequestParam("file") MultipartFile 参数绑定。
     * 大小限制由 ServletContainersInitConfig 中的 MultipartConfigElement 控制。
     */
    @Bean
    public StandardServletMultipartResolver multipartResolver() {
        StandardServletMultipartResolver resolver = new StandardServletMultipartResolver();
        resolver.setResolveLazily(false);
        return resolver;
    }

    /**
     * JSP 视图解析器：将逻辑视图名映射到 /WEB-INF/views 下的 JSP，
     * 使用 JstlView 以支持 JSTL 标签与 EL 表达式。
     */
    @Bean
    public InternalResourceViewResolver jspViewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setViewClass(JstlView.class);
        resolver.setPrefix("/WEB-INF/views/");
        resolver.setSuffix(".jsp");
        resolver.setOrder(1);
        return resolver;
    }

    /**
     * JSR-303 校验工厂，驱动 @Valid / @Validated 注解校验。
     */
    @Bean
    public LocalValidatorFactoryBean validatorFactory() {
        return new LocalValidatorFactoryBean();
    }

    @Override
    public Validator getValidator() {
        return validatorFactory();
    }

    /**
     * 注册自定义类型转换器，统一处理日期与枚举参数绑定。
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addConverter(new StringToDateConverter());
        registry.addConverterFactory(new StringToEnumConverterFactory());
    }
}
