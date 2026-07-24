package com.tokenseckill.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tokenseckill.dto.Result;
import com.tokenseckill.dto.TokenActivityDetailDTO;
import com.tokenseckill.entity.ModelPrice;
import com.tokenseckill.entity.TokenActivity;
import com.tokenseckill.entity.TokenSku;
import com.tokenseckill.mapper.TokenActivityMapper;
import com.tokenseckill.service.IModelPriceService;
import com.tokenseckill.service.ITokenActivityService;
import com.tokenseckill.service.ITokenSkuService;
import com.tokenseckill.token.cache.TokenCacheClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

import static com.tokenseckill.utils.RedisConstants.TOKEN_ACTIVITY_DETAIL_KEY;

@Service
public class TokenActivityServiceImpl extends ServiceImpl<TokenActivityMapper, TokenActivity>
        implements ITokenActivityService {

    @Resource
    private ITokenSkuService tokenSkuService;

    @Resource
    private IModelPriceService modelPriceService;

    @Resource
    private TokenCacheClient tokenCacheClient;

    @Override
    @Transactional
    public Result createActivity(TokenActivity activity) {
        save(activity);
        invalidateActivityCache(activity.getId());
        return Result.ok(activity.getId());
    }

    @Override
    public Result queryActivityDetail(Long activityId) {
        TokenActivityDetailDTO detail = tokenCacheClient.query(
                TOKEN_ACTIVITY_DETAIL_KEY + activityId,
                TokenActivityDetailDTO.class,
                () -> buildActivityDetail(activityId),
                10,
                TimeUnit.MINUTES
        );
        return detail == null ? Result.fail("Token 活动不存在") : Result.ok(detail);
    }

    @Override
    public void invalidateActivityCache(Long activityId) {
        tokenCacheClient.invalidateKey(TOKEN_ACTIVITY_DETAIL_KEY + activityId);
    }

    private TokenActivityDetailDTO buildActivityDetail(Long activityId) {
        TokenActivity activity = getById(activityId);
        if (activity == null) {
            return null;
        }
        TokenSku sku = tokenSkuService.getSkuDetail(activity.getSkuId());
        ModelPrice modelPrice = sku == null ? null : modelPriceService.queryByModelCode(sku.getModelCode());

        TokenActivityDetailDTO detail = new TokenActivityDetailDTO();
        detail.setActivity(activity);
        detail.setSku(sku);
        detail.setModelPrice(modelPrice);
        return detail;
    }
}

