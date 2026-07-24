package com.tokenseckill.dto;

import lombok.Data;

@Data
public class TokenEntitlementDTO {

    private Long userId;

    private Long availableTokens;

    private Long totalGrantedTokens;
}

