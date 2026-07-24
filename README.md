# llm-token-seckill

一个面向大模型平台促销活动场景的 Token 包秒杀系统。

项目围绕 “限量 Token 包抢购 + 异步发放 + 多级缓存查询 + 缓存一致性治理” 展开，核心覆盖活动库存预热、Redis Lua 原子抢购、Kafka 异步发放、Token 账户与账本落库、多级缓存链路、binlog 驱动缓存同步等典型后端高并发场景。

## 项目特点

- Token 包秒杀链路：活动库存预热、抢购资格判断、一人一单、异步发放、订单状态查询
- 多级缓存链路：ScopeCaching -> JVM Caffeine -> Memcache -> Redis -> MySQL
- Redis Lua 原子控制：库存判断、一人一单、原子扣库存
- Kafka 异步解耦：秒杀入口与订单、账本、账户更新解耦
- 幂等控制：Redisson 用户锁 + MySQL 条件扣库存 + 唯一索引
- 缓存一致性：Canal 监听 binlog，联动 Memcache / Redis / JVM 本地缓存失效

## 技术栈

- Java 8
- Spring Boot
- MyBatis-Plus
- MySQL 5.7
- Redis
- Redis Lua
- Kafka
- Redisson
- Caffeine
- Memcached
- Canal
- Docker Compose

## 核心业务链路

### 1. 查询链路

```text
ScopeCaching -> JVM Caffeine -> Memcache -> Redis -> MySQL
```

适用于 Token SKU 详情、活动页等热点读场景：

- 请求内重复查询优先命中 ScopeCaching
- JVM 本地缓存降低重复热点访问
- Memcache / Redis 承接分布式热点数据读取
- 下层缓存命中后逐层回填，减少重复穿透到数据库

### 2. 秒杀链路

```text
用户请求 -> Redis Lua 原子校验
        -> 库存判断 / 一人一单 / 扣减 Redis 库存
        -> Kafka 投递发放消息
        -> 消费者创建订单
        -> 账本落库
        -> 更新用户 Token 账户
```

### 3. 缓存一致性链路

```text
MySQL binlog -> Canal -> 同步 Memcache / 删除聚合缓存
                         -> Redis Pub/Sub 广播 JVM 本地缓存失效
```

## 主要模块

### Token 商品与活动

- `TokenSkuController` / `TokenSkuServiceImpl`
  - Token SKU 详情查询
  - 多级缓存链路落地

- `TokenActivityController` / `TokenActivityServiceImpl`
  - Token 活动信息管理
  - 活动聚合详情查询

- `ModelPriceController` / `ModelPriceServiceImpl`
  - 模型价格配置查询与维护

### 秒杀与异步发放

- `TokenGrantOrderController`
  - `POST /token/grant/seckill/{skuId}`：抢购 Token 包
  - `GET /token/grant/order/{orderId}`：查询发放订单状态

- `TokenGrantOrderServiceImpl`
  - Redis Lua 执行秒杀资格校验
  - 生成订单号
  - 投递 Kafka 异步发放消息
  - 消费后创建订单、写入账本、更新账户

- `TokenGrantKafkaConsumer`
  - 消费 `token.grant.orders`
  - 使用 Redisson 用户锁控制重复消费

### 缓存与一致性

- `TokenCacheClient`
  - 多级缓存查询封装
  - 缓存失效与重建

- `LocalCacheInvalidationPublisher`
  - 发布本地缓存失效广播

- `LocalCacheInvalidationListener`
  - 监听广播并清理 JVM 本地缓存

- `token/binlog`
  - Canal 监听 binlog
  - 推动详情类缓存同步、聚合类缓存失效

## 本地启动

### 1. 启动依赖服务

```bash
docker compose up -d
```

当前依赖包括：

- MySQL: `3307`
- Redis: `6379`
- Kafka: `9093`
- Memcached: `11211`
- Canal: `11111`

### 2. 启动项目

```bash
mvn spring-boot:run
```

启动后默认访问地址：

```text
http://localhost:8081
```

## 测试数据与压测辅助脚本

项目中提供了秒杀压测相关脚本：

- `scripts/seed-token-seckill-users.ps1`
  - 批量生成登录 token 测试用户

- `scripts/reset-token-seckill-test.ps1`
  - 重置秒杀库存
  - 清理已抢记录
  - 清理测试账户 / 订单 / 账本数据

## 压测结果

### 查询链路压测（非 GUI，同口径）

围绕 Token 包详情查询场景，对 MySQL、Redis、多级缓存三种模式进行了同口径压测：

| 模式 | Throughput | Average |
|---|---:|---:|
| MySQL 直查 | 1522 req/s | 287.01 ms |
| Redis 缓存 | 6501 req/s | 33.21 ms |
| 多级缓存 | 10219 req/s | 4.04 ms |

结论：

- Redis 相比 MySQL 吞吐提升约 4.27 倍
- 多级缓存相比 MySQL 吞吐提升约 6.71 倍
- 多级缓存相比 Redis 吞吐再提升约 57%

### 秒杀链路验证

基于并发用户压测，对秒杀入口进行了链路验证：

- Redis 库存扣减符合预期
- 一人一单逻辑生效
- 防超卖控制逻辑生效

## 项目亮点

- 基于 Redis Lua 原子完成库存判断、一人一单和扣库存，避免高并发场景下超卖与重复抢购
- 基于 Kafka 异步处理 Token 发放订单，解耦秒杀入口与订单、账本、账户落库流程
- 结合 Redisson 用户锁、MySQL 条件扣库存和幂等校验，保证重复消费不重复发放 Token
- 基于 ScopeCaching + Caffeine + Memcache + Redis + MySQL 构建多级缓存体系，承接热点读流量
- 基于 Canal 监听 binlog 变更，同步详情类缓存并失效聚合类缓存，降低缓存一致性维护成本

## 当前说明

该仓库主要用于展示 Token 场景下的核心后端链路设计与实现，包括：

- 高并发秒杀链路
- 多级缓存链路
- 异步消息解耦
- 幂等与一致性控制

更适合作为后端项目学习、面试展示和高并发系统设计实践样例。
