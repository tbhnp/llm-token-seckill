package com.tokenseckill.config;

import com.tokenseckill.utils.LoginInterceptor;
import com.tokenseckill.utils.RefreshTokenInterceptor;
import com.tokenseckill.token.cache.ScopeCache;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;


@Configuration
public class MvcConfig implements WebMvcConfigurer {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private ScopeCache scopeCache;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(scopeCache)
                .addPathPatterns("/**")
                .order(-1);
        // 添加登录拦截器
        registry.addInterceptor(new LoginInterceptor())
                // 设置放行请求
                .excludePathPatterns(
                        "/token/sku/detail/**",
                        "/token/activity/**",
                        "/token/model-price/**",
                        "/user/code",
                        "/user/login")
                .order(1);
        // 添加刷新token的拦截器
        registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate))
                .addPathPatterns("/**")
                .order(0);
    }
}

