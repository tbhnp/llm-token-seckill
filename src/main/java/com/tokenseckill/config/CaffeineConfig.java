package com.tokenseckill.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Caffeine 本地缓存配置
 */
@Configuration
public class CaffeineConfig {

    /**
     * 配置 Caffeine 缓存
     * 作为一级缓存使用
     */
    @Bean
    public Cache<String, Object> caffeineCache() {
        return Caffeine.newBuilder()
                // 初始容量
                .initialCapacity(128)
                // 最大容量（防止内存溢出）
                .maximumSize(1000)
                // 写入后 60 秒过期（比 Redis 短，保证数据相对新鲜）
                .expireAfterWrite(60, TimeUnit.SECONDS)
                .build();
    }
}

