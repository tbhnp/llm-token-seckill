package com.tokenseckill.consumer;

import cn.hutool.json.JSONUtil;
import com.tokenseckill.dto.TokenGrantMessage;
import com.tokenseckill.entity.TokenGrantOrder;
import com.tokenseckill.service.ITokenGrantOrderService;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

import static com.tokenseckill.utils.RedisConstants.TOKEN_GRANT_LOCK_KEY;
import static com.tokenseckill.utils.RedisConstants.TOKEN_GRANT_TOPIC;

@Slf4j
@Component
public class TokenGrantKafkaConsumer {

    @Resource
    private ITokenGrantOrderService tokenGrantOrderService;

    @Resource
    private RedissonClient redissonClient;

    @KafkaListener(topics = TOKEN_GRANT_TOPIC, groupId = "token-grant-group")
    public void consume(String messageBody) {
        TokenGrantMessage message = JSONUtil.toBean(messageBody, TokenGrantMessage.class);
        Long userId = message.getUserId();
        Long skuId = message.getSkuId();
        Long orderId = message.getOrderId();

        RLock lock = redissonClient.getLock(TOKEN_GRANT_LOCK_KEY + userId);
        boolean locked = false;
        try {
            locked = lock.tryLock(1, 10, TimeUnit.SECONDS);
            if (!locked) {
                log.warn("Token 发放用户锁获取失败，userId={}, orderId={}", userId, orderId);
                return;
            }

            TokenGrantOrder order = new TokenGrantOrder();
            order.setId(orderId);
            order.setUserId(userId);
            order.setSkuId(skuId);
            tokenGrantOrderService.createTokenGrantOrder(order);
        } catch (Exception e) {
            log.error("Kafka Token 发放消费异常，message={}", messageBody, e);
            throw new IllegalStateException("Kafka token grant consume failed", e);
        } finally {
            if (locked && lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
