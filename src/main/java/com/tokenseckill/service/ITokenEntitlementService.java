package com.tokenseckill.service;

import com.tokenseckill.dto.Result;
import com.tokenseckill.dto.TokenEntitlementDTO;

public interface ITokenEntitlementService {

    Result queryCurrentUserEntitlement();

    TokenEntitlementDTO queryEntitlement(Long userId);

    void invalidateEntitlement(Long userId);
}

