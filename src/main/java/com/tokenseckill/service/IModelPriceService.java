package com.tokenseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tokenseckill.entity.ModelPrice;

public interface IModelPriceService extends IService<ModelPrice> {

    ModelPrice queryByModelCode(String modelCode);

    void invalidateModelPrice(String modelCode);
}

