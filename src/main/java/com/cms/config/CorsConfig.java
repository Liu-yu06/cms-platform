package com.cms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域资源共享配置。
 * <p>
 * 允许前端独立部署时跨域携带 Session 访问 REST 接口，
 * 生产环境可收敛 allowedOriginPatterns 为指定域名。
 *
 * @author cms-team
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * 全局 CORS 策略。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
                .allowedHeaders("*")
                .exposedHeaders("Authorization", "Content-Disposition")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
