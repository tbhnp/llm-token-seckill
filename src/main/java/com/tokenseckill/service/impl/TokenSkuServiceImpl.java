package com.tokenseckill.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.TokenSeckillSku;
import com.tokenseckill.entity.TokenSku;
import com.tokenseckill.mapper.TokenSkuMapper;
import com.tokenseckill.service.ITokenSeckillSkuService;
import com.tokenseckill.service.ITokenSkuService;
import com.tokenseckill.token.cache.TokenCacheClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

import static com.tokenseckill.utils.RedisConstants.TOKEN_SECKILL_STOCK_KEY;
import static com.tokenseckill.utils.RedisConstants.TOKEN_SKU_CACHE_KEY;

@Service
public class TokenSkuServiceImpl extends ServiceImpl<TokenSkuMapper, TokenSku> implements ITokenSkuService {

    @Resource
    private ITokenSeckillSkuService tokenSeckillSkuService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private TokenCacheClient tokenCacheClient;

    @Override
    @Transactional
    public Result addSeckillTokenSku(TokenSku tokenSku) {
        save(tokenSku);

        TokenSeckillSku seckillSku = new TokenSeckillSku();
        seckillSku.setSkuId(tokenSku.getId());
        seckillSku.setStock(tokenSku.getStock());
        seckillSku.setBeginTime(tokenSku.getBeginTime());
        seckillSku.setEndTime(tokenSku.getEndTime());
        tokenSeckillSkuService.save(seckillSku);

        stringRedisTemplate.opsForValue().set(
                TOKEN_SECKILL_STOCK_KEY + tokenSku.getId(),
                String.valueOf(tokenSku.getStock())
        );
        invalidateSkuCache(tokenSku.getId());
        return Result.ok(tokenSku.getId());
    }

    @Override
    public Result querySkuDetail(Long skuId) {
        TokenSku sku = getSkuDetail(skuId);
        return sku == null ? Result.fail("Token SKU 不存在") : Result.ok(sku);
    }

    @Override
    public TokenSku getSkuDetail(Long skuId) {
        return tokenCacheClient.query(
                TOKEN_SKU_CACHE_KEY + skuId,
                TokenSku.class,
                () -> {
                    TokenSku sku = getById(skuId);
                    TokenSeckillSku seckillSku = tokenSeckillSkuService.getById(skuId);
                    if (sku != null && seckillSku != null) {
                        sku.setStock(seckillSku.getStock());
                        sku.setBeginTime(seckillSku.getBeginTime());
                        sku.setEndTime(seckillSku.getEndTime());
                    }
                    return sku;
                },
                30,
                TimeUnit.MINUTES
        );
    }

    @Override
    public void invalidateSkuCache(Long skuId) {
        tokenCacheClient.invalidateSku(skuId);
    }
}

