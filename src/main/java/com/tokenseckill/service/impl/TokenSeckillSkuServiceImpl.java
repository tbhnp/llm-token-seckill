package com.tokenseckill.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tokenseckill.entity.TokenSeckillSku;
import com.tokenseckill.mapper.TokenSeckillSkuMapper;
import com.tokenseckill.service.ITokenSeckillSkuService;
import org.springframework.stereotype.Service;

@Service
public class TokenSeckillSkuServiceImpl extends ServiceImpl<TokenSeckillSkuMapper, TokenSeckillSku>
        implements ITokenSeckillSkuService {
}

