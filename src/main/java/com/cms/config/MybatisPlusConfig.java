package com.cms.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 内置拦截器配置。
 * <p>
 * 当前启用分页拦截器（MySQL 方言）与乐观锁拦截器，
 * 后续如需数据权限、多租户可在此继续追加 InnerInterceptor。
 *
 * @author cms-team
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 构建 MP 拦截器链。
     *
     * @return 拦截器链 Bean
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件：指定 MySQL 方言，自动改写 SQL 追加 LIMIT 并生成 COUNT 语句
        PaginationInnerInterceptor paginationInnerInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        // 单页最大 500 条，防止恶意超大分页拖垮数据库
        paginationInnerInterceptor.setMaxLimit(500L);
        // 页码超出后自动回到首页，避免空页体验
        paginationInnerInterceptor.setOverflow(false);
        interceptor.addInnerInterceptor(paginationInnerInterceptor);
        // 乐观锁插件，配合实体 @Version 字段使用
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }
}
