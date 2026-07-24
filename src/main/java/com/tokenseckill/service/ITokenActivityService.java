package com.tokenseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.TokenActivity;

public interface ITokenActivityService extends IService<TokenActivity> {

    Result createActivity(TokenActivity activity);

    Result queryActivityDetail(Long activityId);

    void invalidateActivityCache(Long activityId);
}

