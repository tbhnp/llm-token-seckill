param(
    [int]$StartUserId = 1001,
    [int]$EndUserId = 1200
)

$redisContainer = "token-seckill-redis"
$redisPassword = "123456"
$ttlSeconds = 2160000

for ($currentUserId = $StartUserId; $currentUserId -le $EndUserId; $currentUserId++) {
    $tokenValue = "test-token-$currentUserId"
    $redisKey = "login:token:$tokenValue"
    docker exec $redisContainer redis-cli -a $redisPassword HSET $redisKey id $currentUserId nickName "user_$currentUserId" icon default_icon | Out-Null
    docker exec $redisContainer redis-cli -a $redisPassword EXPIRE $redisKey $ttlSeconds | Out-Null
}

Write-Host "Seeded login tokens for user range $StartUserId-$EndUserId"
