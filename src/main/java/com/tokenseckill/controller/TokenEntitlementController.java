package com.tokenseckill.controller;

import com.tokenseckill.dto.Result;
import com.tokenseckill.service.ITokenEntitlementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/token/entitlement")
public class TokenEntitlementController {

    @Resource
    private ITokenEntitlementService tokenEntitlementService;

    @GetMapping("/me")
    public Result queryCurrentUserEntitlement() {
        return tokenEntitlementService.queryCurrentUserEntitlement();
    }
}

