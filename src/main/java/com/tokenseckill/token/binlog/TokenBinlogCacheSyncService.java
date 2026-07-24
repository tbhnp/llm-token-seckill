package com.tokenseckill.token.binlog;

import com.tokenseckill.entity.TokenSku;
import com.tokenseckill.entity.ModelPrice;
import com.tokenseckill.service.IModelPriceService;
import com.tokenseckill.service.ITokenActivityService;
import com.tokenseckill.service.ITokenSkuService;
import com.tokenseckill.token.cache.TokenCacheClient;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

import static com.tokenseckill.utils.RedisConstants.TOKEN_ACTIVITY_DETAIL_KEY;
import static com.tokenseckill.utils.RedisConstants.TOKEN_ACTIVITY_LIST_KEY;
import static com.tokenseckill.utils.RedisConstants.TOKEN_SKU_CACHE_KEY;

@Service
public class TokenBinlogCacheSyncService {

    @Resource
    private ITokenSkuService tokenSkuService;

    @Resource
    private IModelPriceService modelPriceService;

    @Resource
    private ITokenActivityService tokenActivityService;

    @Resource
    private TokenCacheClient tokenCacheClient;

    public void onBinlogChanged(BinlogChangeEvent event) {
        if (event == null || event.getTableName() == null || event.getPrimaryId() == null) {
            return;
        }

        if (isTokenSkuDetailTable(event.getTableName())) {
            syncSkuDetail(event.getPrimaryId());
            return;
        }

        if ("tb_model_price".equals(event.getTableName())) {
            syncModelPrice(event.getPrimaryId());
            return;
        }

        if (isAggregateTable(event.getTableName())) {
            invalidateAggregate(event.getPrimaryId());
        }
    }

    private void syncSkuDetail(Long skuId) {
        TokenSku sku = tokenSkuService.getSkuDetail(skuId);
        if (sku == null) {
            tokenSkuService.invalidateSkuCache(skuId);
            return;
        }
        tokenCacheClient.syncSkuToMemcache(TOKEN_SKU_CACHE_KEY + skuId, sku, 30, TimeUnit.MINUTES);
    }

    private void invalidateAggregate(Long activityId) {
        tokenCacheClient.invalidateKey(TOKEN_ACTIVITY_DETAIL_KEY + activityId);
        tokenCacheClient.invalidateKey(TOKEN_ACTIVITY_LIST_KEY);
        tokenActivityService.invalidateActivityCache(activityId);
    }

    private void syncModelPrice(Long id) {
        ModelPrice modelPrice = modelPriceService.getById(id);
        if (modelPrice == null) {
            return;
        }
        tokenCacheClient.syncSkuToMemcache("cache:model:price:" + modelPrice.getModelCode(),
                modelPrice, 30, TimeUnit.MINUTES);
    }

    private boolean isTokenSkuDetailTable(String tableName) {
        return "tb_token_sku".equals(tableName)
                || "tb_token_seckill_sku".equals(tableName);
    }

    private boolean isAggregateTable(String tableName) {
        return "tb_token_activity".equals(tableName)
                || "tb_model_price".equals(tableName);
    }
}

