package com.tokenseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.TokenGrantOrder;

public interface ITokenGrantOrderService extends IService<TokenGrantOrder> {

    Result seckillTokenSku(Long skuId);

    void createTokenGrantOrder(TokenGrantOrder order);

    Result queryGrantOrder(Long orderId);
}

