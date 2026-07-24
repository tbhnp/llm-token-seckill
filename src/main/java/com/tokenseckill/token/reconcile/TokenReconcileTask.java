package com.tokenseckill.token.reconcile;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
public class TokenReconcileTask {

    @Resource
    private TokenReconcileService tokenReconcileService;

    @Scheduled(cron = "0 */10 * * * ?")
    public void reconcile() {
        tokenReconcileService.reconcileAllActivities();
    }
}

