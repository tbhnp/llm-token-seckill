package com.tokenseckill.token.cache;

import java.util.concurrent.TimeUnit;

public interface MemcacheClient {

    <T> T get(String key, Class<T> type);

    void set(String key, Object value, long timeout, TimeUnit unit);

    void delete(String key);
}

