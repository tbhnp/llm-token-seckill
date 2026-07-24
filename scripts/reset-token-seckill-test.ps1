param(
    [long]$SkuId = 1,
    [long]$UserId = 1001,
    [int]$Stock = 5000
)

$mysqlContainer = "token-seckill-mysql"
$redisContainer = "token-seckill-redis"
$databaseName = "token_seckill"
$mysqlPassword = "123456"
$redisPassword = "123456"

$mysqlSql = @"
UPDATE tb_token_seckill_sku
SET stock = $Stock
WHERE sku_id = $SkuId;

DELETE FROM tb_token_ledger
WHERE sku_id = $SkuId AND user_id = $UserId;

DELETE FROM tb_token_grant_order
WHERE sku_id = $SkuId AND user_id = $UserId;

DELETE FROM tb_user_token_account
WHERE user_id = $UserId;
"@

docker exec -i $mysqlContainer mysql -h127.0.0.1 -P3306 -uroot -p$mysqlPassword $databaseName -e $mysqlSql

docker exec $redisContainer redis-cli -a $redisPassword SET "token:seckill:stock:$SkuId" $Stock
docker exec $redisContainer redis-cli -a $redisPassword DEL "token:seckill:claimed:$SkuId"
docker exec $redisContainer redis-cli -a $redisPassword DEL "cache:user:token:account:$UserId"
docker exec $redisContainer redis-cli -a $redisPassword DEL "cache:user:entitlement:$UserId"

Write-Host "Token seckill test data reset completed. skuId=$SkuId userId=$UserId stock=$Stock"
