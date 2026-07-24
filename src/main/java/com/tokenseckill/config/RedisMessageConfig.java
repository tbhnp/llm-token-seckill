package com.tokenseckill.config;

import com.tokenseckill.token.cache.LocalCacheInvalidationListener;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;

import javax.annotation.Resource;

import static com.tokenseckill.utils.RedisConstants.TOKEN_LOCAL_CACHE_INVALIDATE_TOPIC;

@Configuration
public class RedisMessageConfig {

    @Resource
    private LocalCacheInvalidationListener localCacheInvalidationListener;

    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        container.addMessageListener(localCacheInvalidationListener,
                new ChannelTopic(TOKEN_LOCAL_CACHE_INVALIDATE_TOPIC));
        return container;
    }
}

