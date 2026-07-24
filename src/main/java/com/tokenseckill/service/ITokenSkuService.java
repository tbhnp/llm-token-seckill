package com.tokenseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.TokenSku;

public interface ITokenSkuService extends IService<TokenSku> {

    Result addSeckillTokenSku(TokenSku tokenSku);

    Result querySkuDetail(Long skuId);

    TokenSku getSkuDetail(Long skuId);

    void invalidateSkuCache(Long skuId);
}

