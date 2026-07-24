package com.tokenseckill.controller;

import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.TokenSku;
import com.tokenseckill.service.ITokenSkuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/token/sku")
public class TokenSkuController {

    @Resource
    private ITokenSkuService tokenSkuService;

    @PostMapping("/seckill")
    public Result addSeckillTokenSku(@RequestBody TokenSku tokenSku) {
        return tokenSkuService.addSeckillTokenSku(tokenSku);
    }

    @GetMapping("/detail/{id}")
    public Result querySkuDetail(@PathVariable("id") Long skuId) {
        return tokenSkuService.querySkuDetail(skuId);
    }
}

