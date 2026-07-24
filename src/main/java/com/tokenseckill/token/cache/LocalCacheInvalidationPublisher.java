package com.tokenseckill.token.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

import static com.tokenseckill.utils.RedisConstants.TOKEN_LOCAL_CACHE_INVALIDATE_TOPIC;

@Component
public class LocalCacheInvalidationPublisher {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    public void publish(String cacheKey) {
        stringRedisTemplate.convertAndSend(TOKEN_LOCAL_CACHE_INVALIDATE_TOPIC, cacheKey);
    }
}

