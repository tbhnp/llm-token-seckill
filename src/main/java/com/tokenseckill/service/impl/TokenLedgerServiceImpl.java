package com.tokenseckill.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tokenseckill.entity.TokenLedger;
import com.tokenseckill.mapper.TokenLedgerMapper;
import com.tokenseckill.service.ITokenLedgerService;
import org.springframework.stereotype.Service;

@Service
public class TokenLedgerServiceImpl extends ServiceImpl<TokenLedgerMapper, TokenLedger>
        implements ITokenLedgerService {
}

