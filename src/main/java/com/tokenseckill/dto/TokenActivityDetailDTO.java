package com.tokenseckill.dto;

import com.tokenseckill.entity.ModelPrice;
import com.tokenseckill.entity.TokenActivity;
import com.tokenseckill.entity.TokenSku;
import lombok.Data;

@Data
public class TokenActivityDetailDTO {

    private TokenActivity activity;

    private TokenSku sku;

    private ModelPrice modelPrice;
}

