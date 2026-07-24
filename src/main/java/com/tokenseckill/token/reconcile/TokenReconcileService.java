package com.tokenseckill.token.reconcile;

import com.tokenseckill.entity.TokenGrantOrder;
import com.tokenseckill.entity.TokenLedger;
import com.tokenseckill.entity.TokenSeckillSku;
import com.tokenseckill.service.ITokenGrantOrderService;
import com.tokenseckill.service.ITokenLedgerService;
import com.tokenseckill.service.ITokenSeckillSkuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Slf4j
@Service
public class TokenReconcileService {

    @Resource
    private ITokenSeckillSkuService tokenSeckillSkuService;

    @Resource
    private ITokenGrantOrderService tokenGrantOrderService;

    @Resource
    private ITokenLedgerService tokenLedgerService;

    public void reconcileAllActivities() {
        List<TokenSeckillSku> seckillSkus = tokenSeckillSkuService.list();
        for (TokenSeckillSku seckillSku : seckillSkus) {
            reconcileSku(seckillSku.getSkuId());
        }
    }

    public void reconcileSku(Long skuId) {
        TokenSeckillSku seckillSku = tokenSeckillSkuService.getById(skuId);
        if (seckillSku == null) {
            return;
        }

        List<TokenGrantOrder> successOrders = tokenGrantOrderService.query()
                .eq("sku_id", skuId)
                .eq("status", "SUCCESS")
                .list();

        int successCount = successOrders.size();
        for (TokenGrantOrder order : successOrders) {
            ensureLedgerExists(order);
        }

        log.info("Token 对账完成 skuId={}, mysqlStock={}, successOrders={}",
                skuId, seckillSku.getStock(), successCount);
    }

    private void ensureLedgerExists(TokenGrantOrder order) {
        TokenLedger ledger = tokenLedgerService.query().eq("order_id", order.getId()).one();
        if (ledger != null) {
            return;
        }

        TokenLedger repairLedger = new TokenLedger();
        repairLedger.setUserId(order.getUserId());
        repairLedger.setOrderId(order.getId());
        repairLedger.setSkuId(order.getSkuId());
        repairLedger.setChangeAmount(order.getTokenAmount());
        repairLedger.setType("SECKILL_GRANT_REPAIR");
        tokenLedgerService.save(repairLedger);
        log.warn("Token 对账补写账本，orderId={}, userId={}, skuId={}",
                order.getId(), order.getUserId(), order.getSkuId());
    }
}

