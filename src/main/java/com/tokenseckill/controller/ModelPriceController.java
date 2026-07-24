package com.tokenseckill.controller;

import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.ModelPrice;
import com.tokenseckill.service.IModelPriceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/token/model-price")
public class ModelPriceController {

    @Resource
    private IModelPriceService modelPriceService;

    @PostMapping
    public Result saveModelPrice(@RequestBody ModelPrice modelPrice) {
        modelPriceService.save(modelPrice);
        modelPriceService.invalidateModelPrice(modelPrice.getModelCode());
        return Result.ok(modelPrice.getId());
    }

    @GetMapping("/{modelCode}")
    public Result queryByModelCode(@PathVariable("modelCode") String modelCode) {
        ModelPrice modelPrice = modelPriceService.queryByModelCode(modelCode);
        return modelPrice == null ? Result.fail("模型价格不存在") : Result.ok(modelPrice);
    }
}

