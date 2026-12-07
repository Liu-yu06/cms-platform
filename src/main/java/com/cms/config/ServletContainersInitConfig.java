package com.cms.config;

import com.alibaba.druid.support.http.StatViewServlet;
import com.alibaba.druid.support.http.WebStatFilter;
import org.springframework.web.filter.CharacterEncodingFilter;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

import javax.servlet.Filter;
import javax.servlet.FilterRegistration;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.ServletRegistration;

/**
 * 全注解 SSM 容器初始化配置。
 * <p>
 * 替代传统 web.xml：负责注册根容器（Spring）、子容器（Spring MVC）、
 * DispatcherServlet 映射、字符编码过滤器以及 Druid 监控组件。
 *
 * @author cms-team
 */
public class ServletContainersInitConfig extends AbstractAnnotationConfigDispatcherServletInitializer {

    /** 单个上传文件的大小上限（字节），与附件服务的校验保持一致 */
    private static final long MAX_FILE_SIZE_BYTES = 100L * 1024 * 1024;

    /** 整个 multipart 请求的大小上限（字节），为表单字段预留 10MB */
    private static final long MAX_REQUEST_SIZE_BYTES = 110L * 1024 * 1024;

    /** 文内容超过该阈值即写入磁盘；取 0 表示上传文件一律落盘，避免占用堆内存 */
    private static final int FILE_SIZE_THRESHOLD = 0;

    /**
     * 根容器：承载数据源、MyBatis、Service、AOP 等非 Web 组件。
     */
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[]{SpringConfig.class};
    }

    /**
     * 子容器：承载 Controller、拦截器、消息转换器等 Web 组件。
     */
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[]{SpringMvcConfig.class};
    }

    /**
     * DispatcherServlet 拦截全部请求，交由 MVC 分发。
     */
    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }

    /**
     * 统一 UTF-8 编码过滤器，解决中文请求与响应乱码。
     */
    @Override
    protected Filter[] getServletFilters() {
        CharacterEncodingFilter encodingFilter = new CharacterEncodingFilter();
        encodingFilter.setEncoding("UTF-8");
        encodingFilter.setForceEncoding(true);
        return new Filter[]{encodingFilter};
    }

    /**
     * 为 DispatcherServlet 启用 Servlet 3.0 标准的 multipart 解析：
     * 单文件上限 100MB，整次请求上限 110MB，上传内容落盘到临时目录。
     */
    @Override
    protected void customizeRegistration(ServletRegistration.Dynamic registration) {
        String tempDir = System.getProperty("java.io.tmpdir");
        registration.setMultipartConfig(new javax.servlet.MultipartConfigElement(
                tempDir, MAX_FILE_SIZE_BYTES, MAX_REQUEST_SIZE_BYTES, FILE_SIZE_THRESHOLD));
    }

    /**
     * 容器启动时额外注册 Druid 监控 Servlet 与 Web 统计过滤器。
     */
    @Override
    public void onStartup(ServletContext servletContext) throws ServletException {
        // 先完成标准 DispatcherServlet 注册
        super.onStartup(servletContext);
        registerDruidStatComponents(servletContext);
    }

    /**
     * 注册 Druid 监控页（/druid/*）与 URL 访问统计过滤器。
     */
    private void registerDruidStatComponents(ServletContext servletContext) {
        // Druid 内置监控页面 Servlet
        ServletRegistration.Dynamic statServlet = servletContext.addServlet(
                "druidStatView", StatViewServlet.class);
        statServlet.setLoadOnStartup(2);
        statServlet.addMapping("/druid/*");
        statServlet.setInitParameter("loginUsername", "cmsadmin");
        statServlet.setInitParameter("loginPassword", "cmsadmin123");
        statServlet.setInitParameter("resetEnable", "false");

        // URL 与 SQL 关联统计过滤器
        FilterRegistration.Dynamic webStatFilter = servletContext.addFilter(
                "druidWebStat", WebStatFilter.class);
        webStatFilter.addMappingForUrlPatterns(null, true, "/*");
        webStatFilter.setInitParameter("exclusions", "*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*");
        webStatFilter.setInitParameter("profileEnable", "true");
    }
}
