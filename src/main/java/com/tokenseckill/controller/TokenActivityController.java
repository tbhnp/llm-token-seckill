package com.tokenseckill.controller;

import com.tokenseckill.dto.Result;
import com.tokenseckill.entity.TokenActivity;
import com.tokenseckill.service.ITokenActivityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/token/activity")
public class TokenActivityController {

    @Resource
    private ITokenActivityService tokenActivityService;

    @PostMapping
    public Result createActivity(@RequestBody TokenActivity activity) {
        return tokenActivityService.createActivity(activity);
    }

    @GetMapping("/{id}")
    public Result queryActivityDetail(@PathVariable("id") Long activityId) {
        return tokenActivityService.queryActivityDetail(activityId);
    }
}

