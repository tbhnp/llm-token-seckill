package com.tokenseckill.token.binlog;

import lombok.Data;

@Data
public class BinlogChangeEvent {

    private String tableName;

    private String eventType;

    private Long primaryId;
}

