package com.tokenseckill.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tokenseckill.entity.ModelPrice;
import com.tokenseckill.mapper.ModelPriceMapper;
import com.tokenseckill.service.IModelPriceService;
import com.tokenseckill.token.cache.TokenCacheClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

import static com.tokenseckill.utils.RedisConstants.TOKEN_MODEL_PRICE_KEY;

@Service
public class ModelPriceServiceImpl extends ServiceImpl<ModelPriceMapper, ModelPrice>
        implements IModelPriceService {

    @Resource
    private TokenCacheClient tokenCacheClient;

    @Override
    public ModelPrice queryByModelCode(String modelCode) {
        return tokenCacheClient.query(
                TOKEN_MODEL_PRICE_KEY + modelCode,
                ModelPrice.class,
                () -> query().eq("model_code", modelCode).eq("status", 1).one(),
                30,
                TimeUnit.MINUTES
        );
    }

    @Override
    public void invalidateModelPrice(String modelCode) {
        tokenCacheClient.invalidateKey(TOKEN_MODEL_PRICE_KEY + modelCode);
    }
}

