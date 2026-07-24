package com.tokenseckill.token.cache;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "token.memcache")
public class MemcacheProperties {

    private String host = "127.0.0.1";

    private int port = 11211;

    private int connectTimeoutMillis = 1000;

    private int readTimeoutMillis = 1000;
}

