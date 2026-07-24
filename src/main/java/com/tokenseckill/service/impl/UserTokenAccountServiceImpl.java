package com.tokenseckill.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tokenseckill.entity.UserTokenAccount;
import com.tokenseckill.mapper.UserTokenAccountMapper;
import com.tokenseckill.service.IUserTokenAccountService;
import org.springframework.stereotype.Service;

@Service
public class UserTokenAccountServiceImpl extends ServiceImpl<UserTokenAccountMapper, UserTokenAccount>
        implements IUserTokenAccountService {
}

