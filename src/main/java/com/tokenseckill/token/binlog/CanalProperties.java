package com.tokenseckill.token.binlog;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "token.canal")
public class CanalProperties {

    private boolean enabled = true;

    private String host = "127.0.0.1";

    private int port = 11111;

    private String destination = "example";

    private String username = "";

    private String password = "";

    private String filter = ".*\\.tb_token_sku,.*\\.tb_token_seckill_sku,.*\\.tb_model_price,.*\\.tb_token_activity";

    private int batchSize = 100;
}

