package com.tokenseckill.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.tokenseckill.dto.LoginFormDTO;
import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.UserDTO;

import javax.servlet.http.HttpSession;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author 虎哥
 * @since 2021-12-22
 */
public interface IUserService extends IService<UserDTO> {

    Result sendCode(String phone, HttpSession session);

    Result login(LoginFormDTO loginForm, HttpSession session);

    Result sign();

    Result signCount();
}

