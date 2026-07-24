package com.tokenseckill.service.impl;

import com.tokenseckill.dto.Result;
import com.tokenseckill.dto.TokenEntitlementDTO;
import com.tokenseckill.entity.UserTokenAccount;
import com.tokenseckill.service.ITokenEntitlementService;
import com.tokenseckill.service.IUserTokenAccountService;
import com.tokenseckill.token.cache.TokenCacheClient;
import com.tokenseckill.utils.UserHolder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

import static com.tokenseckill.utils.RedisConstants.TOKEN_ENTITLEMENT_KEY;

@Service
public class TokenEntitlementServiceImpl implements ITokenEntitlementService {

    @Resource
    private IUserTokenAccountService userTokenAccountService;

    @Resource
    private TokenCacheClient tokenCacheClient;

    @Override
    public Result queryCurrentUserEntitlement() {
        Long userId = UserHolder.getUser().getId();
        return Result.ok(queryEntitlement(userId));
    }

    @Override
    public TokenEntitlementDTO queryEntitlement(Long userId) {
        return tokenCacheClient.query(
                TOKEN_ENTITLEMENT_KEY + userId,
                TokenEntitlementDTO.class,
                () -> buildEntitlement(userId),
                5,
                TimeUnit.MINUTES
        );
    }

    @Override
    public void invalidateEntitlement(Long userId) {
        tokenCacheClient.invalidateKey(TOKEN_ENTITLEMENT_KEY + userId);
    }

    private TokenEntitlementDTO buildEntitlement(Long userId) {
        UserTokenAccount account = userTokenAccountService.query().eq("user_id", userId).one();
        TokenEntitlementDTO dto = new TokenEntitlementDTO();
        dto.setUserId(userId);
        dto.setAvailableTokens(account == null ? 0L : account.getAvailableTokens());
        dto.setTotalGrantedTokens(account == null ? 0L : account.getTotalGrantedTokens());
        return dto;
    }
}

