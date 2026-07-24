-- 大模型 Token 包秒杀脚本
-- ARGV[1] = skuId
-- ARGV[2] = userId
-- ARGV[3] = orderId

local skuId = ARGV[1]
local userId = ARGV[2]
local orderId = ARGV[3]

local stockKey = 'token:seckill:stock:' .. skuId
local claimedKey = 'token:seckill:claimed:' .. skuId

local stock = redis.call('GET', stockKey)
if (not stock or tonumber(stock) <= 0) then
    return 1
end

if (redis.call('SISMEMBER', claimedKey, userId) == 1) then
    return 2
end

redis.call('INCRBY', stockKey, -1)
redis.call('SADD', claimedKey, userId)

return 0

