package com.tokenseckill.controller;

import com.tokenseckill.dto.Result;
import com.tokenseckill.service.ITokenGrantOrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/token/grant")
public class TokenGrantOrderController {

    @Resource
    private ITokenGrantOrderService tokenGrantOrderService;

    @PostMapping("/seckill/{skuId}")
    public Result seckillTokenSku(@PathVariable("skuId") Long skuId) {
        return tokenGrantOrderService.seckillTokenSku(skuId);
    }

    @GetMapping("/order/{orderId}")
    public Result queryGrantOrder(@PathVariable("orderId") Long orderId) {
        return tokenGrantOrderService.queryGrantOrder(orderId);
    }
}

