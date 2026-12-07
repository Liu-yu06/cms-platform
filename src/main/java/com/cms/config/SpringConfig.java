package com.cms.config;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.config.GlobalConfig;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.spring.MybatisSqlSessionFactoryBean;
import org.mybatis.spring.mapper.MapperScannerConfigurer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import javax.sql.DataSource;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * Spring 根容器配置。
 * <p>
 * 负责组件扫描（排除 Web 层）、数据源接入、MyBatis-Plus 会话工厂、
 * Mapper 扫描、声明式事务与 AOP 开关。
 *
 * @author cms-team
 */
@Configuration
@PropertySource("classpath:jdbc.properties")
@ComponentScan(basePackages = "com.cms",
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ANNOTATION,
                classes = {Controller.class, RestController.class, EnableWebMvc.class}))
@EnableTransactionManagement
@EnableAspectJAutoProxy(exposeProxy = true)
@EnableAsync
public class SpringConfig {

    /**
     * MyBatis-Plus 分页与内置拦截器链（由 MybatisPlusConfig 提供）。
     */
    @Autowired
    private MybatisPlusInterceptor mybatisPlusInterceptor;

    /**
     * 审计字段自动填充处理器。
     */
    @Autowired
    private MyMetaObjectHandler metaObjectHandler;

    /**
     * 构建 MyBatis-Plus 会话工厂，整合数据源、XML 映射、插件与全局逻辑删除策略。
     *
     * @param dataSource Druid 数据源
     * @return 会话工厂 Bean
     * @throws Exception 资源解析异常
     */
    @Bean
    public MybatisSqlSessionFactoryBean sqlSessionFactory(DataSource dataSource) throws Exception {
        MybatisSqlSessionFactoryBean factory = new MybatisSqlSessionFactoryBean();
        factory.setDataSource(dataSource);
        factory.setTypeAliasesPackage("com.cms.entity");

        // 加载 resources/mapper 下的全部 XML 映射文件
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        factory.setMapperLocations(resolver.getResources("classpath*:mapper/*.xml"));

        // MyBatis 原生配置：下划线转驼峰
        MybatisConfiguration configuration = new MybatisConfiguration();
        configuration.setMapUnderscoreToCamelCase(true);
        configuration.setCacheEnabled(false);
        factory.setConfiguration(configuration);

        // MP 全局配置：主键策略、逻辑删除、审计填充
        GlobalConfig globalConfig = new GlobalConfig();
        GlobalConfig.DbConfig dbConfig = new GlobalConfig.DbConfig();
        dbConfig.setIdType(IdType.AUTO);
        dbConfig.setTableUnderline(true);
        dbConfig.setLogicDeleteField("deleted");
        dbConfig.setLogicDeleteValue("1");
        dbConfig.setLogicNotDeleteValue("0");
        globalConfig.setDbConfig(dbConfig);
        globalConfig.setMetaObjectHandler(metaObjectHandler);
        factory.setGlobalConfig(globalConfig);

        // 注册分页等内置插件
        factory.setPlugins(mybatisPlusInterceptor);
        return factory;
    }

    /**
     * Mapper 接口扫描，绑定到上面的会话工厂。
     * 使用静态 Bean 避免过早初始化导致属性占位符无法解析。
     */
    @Bean
    public static MapperScannerConfigurer mapperScannerConfigurer() {
        MapperScannerConfigurer scanner = new MapperScannerConfigurer();
        scanner.setBasePackage("com.cms.mapper");
        scanner.setSqlSessionFactoryBeanName("sqlSessionFactory");
        return scanner;
    }

    /**
     * 基于数据源的声明式事务管理器。
     */
    @Bean
    public DataSourceTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    /**
     * 日志专用异步线程池。
     * <p>
     * 与 Tomcat 工作线程隔离：日志写入变慢时只堆积在本队列中，
     * 不占用处理请求的线程；队列满时退化为调用线程同步执行，避免日志丢失。
     *
     * @return 日志异步执行器
     */
    @Bean("logExecutor")
    public ThreadPoolTaskExecutor logExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(4);
        executor.setQueueCapacity(2000);
        executor.setKeepAliveSeconds(60);
        executor.setThreadNamePrefix("cms-log-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 关闭时等待队列中的日志写完，避免停机丢日志
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(10);
        executor.initialize();
        return executor;
    }
}
