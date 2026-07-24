package com.tokenseckill.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.tokenseckill.dto.Result;
import com.tokenseckill.dto.TokenGrantMessage;
import com.tokenseckill.entity.TokenGrantOrder;
import com.tokenseckill.entity.TokenLedger;
import com.tokenseckill.entity.TokenSku;
import com.tokenseckill.entity.UserTokenAccount;
import com.tokenseckill.mapper.TokenGrantOrderMapper;
import com.tokenseckill.service.ITokenEntitlementService;
import com.tokenseckill.service.ITokenGrantOrderService;
import com.tokenseckill.service.ITokenLedgerService;
import com.tokenseckill.service.ITokenSeckillSkuService;
import com.tokenseckill.service.ITokenSkuService;
import com.tokenseckill.service.IUserTokenAccountService;
import com.tokenseckill.utils.RedisIdWorker;
import com.tokenseckill.utils.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;

import static com.tokenseckill.utils.RedisConstants.TOKEN_ACCOUNT_CACHE_KEY;
import static com.tokenseckill.utils.RedisConstants.TOKEN_GRANT_TOPIC;

@Slf4j
@Service
public class TokenGrantOrderServiceImpl extends ServiceImpl<TokenGrantOrderMapper, TokenGrantOrder>
        implements ITokenGrantOrderService {

    @Resource
    private RedisIdWorker redisIdWorker;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private ITokenSkuService tokenSkuService;

    @Resource
    private ITokenSeckillSkuService tokenSeckillSkuService;

    @Resource
    private ITokenLedgerService tokenLedgerService;

    @Resource
    private IUserTokenAccountService userTokenAccountService;

    @Resource
    private ITokenEntitlementService tokenEntitlementService;

    @Resource
    private KafkaTemplate<String, String> kafkaTemplate;

    private static final DefaultRedisScript<Long> TOKEN_SECKILL_SCRIPT;

    static {
        TOKEN_SECKILL_SCRIPT = new DefaultRedisScript<>();
        TOKEN_SECKILL_SCRIPT.setLocation(new ClassPathResource("token_seckill.lua"));
        TOKEN_SECKILL_SCRIPT.setResultType(Long.class);
    }

    @Override
    public Result seckillTokenSku(Long skuId) {
        Long userId = UserHolder.getUser().getId();
        long orderId = redisIdWorker.nextId("tokenGrant");

        Long result = stringRedisTemplate.execute(
                TOKEN_SECKILL_SCRIPT,
                Collections.emptyList(),
                skuId.toString(),
                userId.toString(),
                String.valueOf(orderId)
        );
        int code = result == null ? -1 : result.intValue();
        if (code == 1) {
            return Result.fail("Token 包库存不足");
        }
        if (code == 2) {
            return Result.fail("不能重复领取 Token 包");
        }
        if (code != 0) {
            return Result.fail("秒杀请求失败");
        }

        TokenGrantMessage message = new TokenGrantMessage();
        message.setOrderId(orderId);
        message.setUserId(userId);
        message.setSkuId(skuId);
        kafkaTemplate.send(TOKEN_GRANT_TOPIC, userId.toString(), JSONUtil.toJsonStr(message));

        return Result.ok(orderId);
    }

    @Override
    @Transactional
    public void createTokenGrantOrder(TokenGrantOrder order) {
        Long userId = order.getUserId();
        Long skuId = order.getSkuId();

        if (getById(order.getId()) != null) {
            log.info("Token 发放订单已存在，跳过重复消息，orderId={}", order.getId());
            return;
        }

        int count = query().eq("user_id", userId).eq("sku_id", skuId).count();
        if (count > 0) {
            log.info("用户已领取过该 Token 包，跳过重复发放，userId={}, skuId={}", userId, skuId);
            return;
        }

        TokenSku sku = tokenSkuService.getSkuDetail(skuId);
        if (sku == null) {
            throw new IllegalStateException("Token SKU 不存在: " + skuId);
        }

        boolean stockUpdated = tokenSeckillSkuService.update()
                .setSql("stock = stock - 1")
                .eq("sku_id", skuId)
                .gt("stock", 0)
                .update();
        if (!stockUpdated) {
            throw new IllegalStateException("MySQL Token 包库存不足: " + skuId);
        }

        order.setTokenAmount(sku.getTokenAmount());
        order.setStatus("SUCCESS");
        order.setFinishTime(LocalDateTime.now());
        save(order);

        TokenLedger ledger = new TokenLedger();
        ledger.setUserId(userId);
        ledger.setOrderId(order.getId());
        ledger.setSkuId(skuId);
        ledger.setChangeAmount(sku.getTokenAmount());
        ledger.setType("SECKILL_GRANT");
        tokenLedgerService.save(ledger);

        grantToAccount(userId, sku.getTokenAmount());
        stringRedisTemplate.delete(TOKEN_ACCOUNT_CACHE_KEY + userId);
        tokenEntitlementService.invalidateEntitlement(userId);
    }

    @Override
    public Result queryGrantOrder(Long orderId) {
        Long userId = UserHolder.getUser().getId();
        TokenGrantOrder order = getById(orderId);
        if (order == null || !userId.equals(order.getUserId())) {
            return Result.fail("发放订单不存在");
        }
        return Result.ok(order);
    }

    private void grantToAccount(Long userId, Long tokenAmount) {
        UserTokenAccount account = userTokenAccountService.query().eq("user_id", userId).one();
        if (account == null) {
            account = new UserTokenAccount();
            account.setUserId(userId);
            account.setAvailableTokens(tokenAmount);
            account.setTotalGrantedTokens(tokenAmount);
            userTokenAccountService.save(account);
            return;
        }

        boolean updated = userTokenAccountService.update()
                .setSql("available_tokens = available_tokens + " + tokenAmount)
                .setSql("total_granted_tokens = total_granted_tokens + " + tokenAmount)
                .eq("user_id", userId)
                .update();
        if (!updated) {
            throw new IllegalStateException("更新用户 Token 账户失败: " + userId);
        }
    }
}
