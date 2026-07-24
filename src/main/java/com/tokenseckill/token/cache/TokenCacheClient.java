package com.tokenseckill.token.cache;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.tokenseckill.utils.RedisConstants;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
public class TokenCacheClient {

    @Resource
    private ScopeCache scopeCache;

    @Resource
    private Cache<String, Object> caffeineCache;

    @Resource
    private MemcacheClient memcacheClient;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RedissonClient redissonClient;

    @Resource
    private LocalCacheInvalidationPublisher localCacheInvalidationPublisher;

    @SuppressWarnings("unchecked")
    public <T> T query(String key, Class<T> type, Supplier<T> dbFallback, long timeout, TimeUnit unit) {
        return scopeCache.get("scope:" + key, () -> {
            Object jvmValue = caffeineCache.getIfPresent(key);
            if (jvmValue != null) {
                return (T) jvmValue;
            }

            T memcacheValue = memcacheClient.get("mc:" + key, type);
            if (memcacheValue != null) {
                caffeineCache.put(key, memcacheValue);
                scopeCache.put("scope:" + key, memcacheValue);
                return memcacheValue;
            }

            String redisValue = stringRedisTemplate.opsForValue().get(key);
            if (StrUtil.isNotBlank(redisValue)) {
                T value = JSONUtil.toBean(redisValue, type);
                memcacheClient.set("mc:" + key, value, timeout, unit);
                caffeineCache.put(key, value);
                scopeCache.put("scope:" + key, value);
                return value;
            }
            if (redisValue != null) {
                return null;
            }

            T dbValue = dbFallback.get();
            if (Objects.isNull(dbValue)) {
                stringRedisTemplate.opsForValue().set(key, "", 2, TimeUnit.MINUTES);
                return null;
            }

            stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(dbValue), timeout, unit);
            memcacheClient.set("mc:" + key, dbValue, timeout, unit);
            caffeineCache.put(key, dbValue);
            return dbValue;
        });
    }

    public void invalidateSku(Long skuId) {
        String key = RedisConstants.TOKEN_SKU_CACHE_KEY + skuId;
        invalidateKey(key);
    }

    public void invalidateKey(String key) {
        stringRedisTemplate.delete(key);
        memcacheClient.delete("mc:" + key);
        caffeineCache.invalidate(key);
        localCacheInvalidationPublisher.publish(key);
    }

    public void syncSkuToMemcache(String key, Object value, long timeout, TimeUnit unit) {
        memcacheClient.set("mc:" + key, value, timeout, unit);
        stringRedisTemplate.delete(key);
        caffeineCache.invalidate(key);
        localCacheInvalidationPublisher.publish(key);
    }

    public void rebuildWithMutex(String key, Runnable rebuildTask) {
        RLock lock = redissonClient.getLock(RedisConstants.TOKEN_SKU_LOCK_KEY + key);
        if (!lock.tryLock()) {
            return;
        }
        try {
            rebuildTask.run();
        } finally {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}

