package com.demo.mpb.web.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 插件配置。
 *
 * <p>唯一必须装的是分页拦截器：{@code PaginationInnerInterceptor} 不注册的话，
 * 语料里所有 {@code IPage<T> selectPageByTenant(IPage<T>, Wrapper<T>)} 都不会真的拼
 * limit/offset，插件在运行态就看不到分页 SQL，压测面缺一大块。</p>
 *
 * <p>方言固定 {@link DbType#H2}，与 application.yml 里的内存库保持一致。</p>
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * 分页拦截器。注意 MybatisPlusInterceptor 是拦截器链的容器，
     * 多个 InnerInterceptor 要按顺序 add，这里目前只需要分页。
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.H2);
        // 单页最大条数兜底，避免调试时空表也去算超大 count。
        pagination.setMaxLimit(500L);
        // count 语句溢出时不做额外优化，保持生成的 SQL 直观，便于插件走查。
        pagination.setOverflow(false);
        interceptor.addInnerInterceptor(pagination);
        return interceptor;
    }
}
