package com.tokenseckill.token.cache;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class ScopeCache implements HandlerInterceptor {

    private static final ThreadLocal<Map<String, Object>> LOCAL_CACHE =
            ThreadLocal.withInitial(HashMap::new);

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Supplier<T> fallback) {
        Map<String, Object> cache = LOCAL_CACHE.get();
        if (cache.containsKey(key)) {
            return (T) cache.get(key);
        }
        T value = fallback.get();
        cache.put(key, value);
        return value;
    }

    public void put(String key, Object value) {
        LOCAL_CACHE.get().put(key, value);
    }

    public void remove() {
        LOCAL_CACHE.remove();
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        remove();
    }
}

