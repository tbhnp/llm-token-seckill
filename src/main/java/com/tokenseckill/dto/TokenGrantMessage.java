package com.tokenseckill.dto;

import lombok.Data;

@Data
public class TokenGrantMessage {

    private Long orderId;

    private Long userId;

    private Long skuId;
}
