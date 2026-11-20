package com.aries.admin.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 插件配置（规范 5.2）
 *
 * <p>必配：分页插件；建议：乐观锁插件、防全表更新删除插件（BlockAttack）。
 * 原 Flex 的 SQL 美化审计日志由 Druid StatFilter（slow-sql-millis=500）承担，不再重复建设。</p>
 *
 * @author aries
 * @version 1.0
 * @since 2026-11-08
 */
@Configuration
public class MybatisPlusConfig {

    /**
     * MP 插件链：分页 → 乐观锁 → 防全表攻击
     *
     * @return MybatisPlusInterceptor
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor pagination = new PaginationInnerInterceptor(DbType.MYSQL);
        // 单页上限（规范 4.4：每页上限 200，防 OOM）
        pagination.setMaxLimit(200L);
        interceptor.addInnerInterceptor(pagination);
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        interceptor.addInnerInterceptor(new BlockAttackInnerInterceptor());
        return interceptor;
    }
}
