package com.tokenseckill.utils;

public class RedisConstants {
    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final Long LOGIN_CODE_TTL = 2L;
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final Long LOGIN_USER_TTL = 36000L;

    public static final Long CACHE_NULL_TTL = 30L;

    public static final Long CACHE_SHOP_TTL = 30L;
    public static final String CACHE_SHOP_KEY = "cache:shop:";
    public static final String CACHE_SHOP_TYPE_KEY = "cache:shop:type:list";

    public static final String LOCK_SHOP_KEY = "lock:shop:";
    public static final Long LOCK_SHOP_TTL = 10L;

    public static final String SECKILL_STOCK_KEY = "seckill:stock:";
    public static final String BLOG_LIKED_KEY = "blog:liked:";
    public static final String FEED_KEY = "feed:";
    public static final String SHOP_GEO_KEY = "shop:geo:";
    public static final String USER_SIGN_KEY = "sign:";

    public static final String TOKEN_SKU_CACHE_KEY = "cache:token:sku:";
    public static final String TOKEN_ACTIVITY_DETAIL_KEY = "activity:token:detail:";
    public static final String TOKEN_ACTIVITY_LIST_KEY = "activity:token:list";
    public static final String TOKEN_MODEL_PRICE_KEY = "cache:model:price:";
    public static final String TOKEN_ENTITLEMENT_KEY = "cache:user:entitlement:";
    public static final String TOKEN_ACCOUNT_CACHE_KEY = "cache:user:token:account:";
    public static final String TOKEN_LOCAL_CACHE_INVALIDATE_TOPIC = "topic:token:local-cache:invalidate";
    public static final String TOKEN_SECKILL_STOCK_KEY = "token:seckill:stock:";
    public static final String TOKEN_SECKILL_CLAIMED_KEY = "token:seckill:claimed:";
    public static final String TOKEN_GRANT_TOPIC = "token.grant.orders";
    public static final String TOKEN_GRANT_LOCK_KEY = "lock:token:grant:";
    public static final String TOKEN_SKU_LOCK_KEY = "lock:token:sku:";
}

