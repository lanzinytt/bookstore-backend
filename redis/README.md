# Redis 缓存系统 - 使用指南

## 概述

本项目集成了基于 **Redis + Nacos + AOP** 的全局缓存系统。通过自定义 `@CacheOperation` 注解，可以轻松实现对数据库查询、更新、删除操作的缓存管理。

## 架构设计

### 核心特性

1. **选择性启用**：当 Redis 未配置时，注解会被自动忽略，系统继续正常工作
2. **自动缓存策略**：
   - **SELECT/QUERY**：先查缓存，缓存未命中则查数据库后缓存结果
   - **UPDATE**：清除相关缓存，确保数据一致性
   - **DELETE**：同样清除相关缓存
   - **INSERT**：不缓存，避免缓存污染
3. **SpEL 表达式支持**：可通过 SpEL 动态生成缓存 key
4. **Nacos 集成**：所有微服务通过 Nacos 统一管理 Redis 配置

## 部署步骤

### 1. 启动 Redis 容器

```bash
cd redis/
docker-compose up -d
```

验证 Redis 运行：
```bash
docker ps | grep bookstore-redis
redis-cli -h localhost -p 6379 -a redis123456 ping
# 返回 PONG 表示成功
```

### 2. 在 Nacos 中配置 Redis

登录 Nacos Web UI：`http://localhost:8848/nacos`

在 `bookstore` namespace 中创建配置：

| Data ID | Group | Content |
|---------|-------|---------|
| `bookstore-product-service` | `DEFAULT_GROUP` | 见下方配置 |
| `bookstore-order-service` | `DEFAULT_GROUP` | 见下方配置 |
| `bookstore-user-service` | `DEFAULT_GROUP` | 见下方配置 |

**Product Service 配置**：
```yaml
spring:
  redis:
    host: bookstore-redis-local
    port: 6379
    password: redis123456
    database: 0
    timeout: 2000ms
    jedis:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
        max-wait: -1ms
```

**Order Service 配置** (修改 database: 1):
```yaml
spring:
  redis:
    host: bookstore-redis-local
    port: 6379
    password: redis123456
    database: 1
    ...
```

**User Service 配置** (修改 database: 2):
```yaml
spring:
  redis:
    host: bookstore-redis-local
    port: 6379
    password: redis123456
    database: 2
    ...
```

### 3. 重新编译构建

```bash
mvn clean install -DskipTests
```

## 使用方式

### 基本用法

在 Service 方法上添加 `@CacheOperation` 注解：

```java
@Service
public class BookServiceImpl implements BookService {

    @CacheOperation(
        type = OperationType.SELECT,
        keyPrefix = "book:#id",
        useSpEl = true,
        expire = 1800
    )
    public Book query(Long id) {
        return bookMapper.selectById(id);
    }

    @CacheOperation(
        type = OperationType.UPDATE,
        keyPrefix = "book:",
        useSpEl = false
    )
    public void update(BookDTO bookDTO) {
        bookMapper.updateById(bookDTO);
    }

    @CacheOperation(
        type = OperationType.DELETE,
        keyPrefix = "book:",
        useSpEl = false
    )
    public void delete(Long id) {
        bookMapper.deleteById(id);
    }
}
```

### 注解参数说明

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| `type` | `OperationType` | `SELECT` | 操作类型：SELECT、INSERT、UPDATE、DELETE |
| `keyPrefix` | `String` | - | 缓存 key 前缀（必填） |
| `useSpEl` | `boolean` | `false` | 是否使用 SpEL 表达式解析 key |
| `expire` | `long` | `3600` | 缓存过期时间（秒），仅对 SELECT 有效 |

### SpEL 表达式示例

```java
// 示例1：使用方法参数
@CacheOperation(
    type = OperationType.SELECT,
    keyPrefix = "book:#id",
    useSpEl = true
)
public Book query(Long id) { ... }

// 示例2：使用对象属性
@CacheOperation(
    type = OperationType.SELECT,
    keyPrefix = "customer:#customer.id",
    useSpEl = true
)
public Customer queryByObject(Customer customer) { ... }

// 示例3：多个参数
@CacheOperation(
    type = OperationType.SELECT,
    keyPrefix = "order:#customerId:#bookId",
    useSpEl = true
)
public OrderDetail queryOrder(Long customerId, Long bookId) { ... }
```

## 缓存键设计规范

### 命名约定

- **实体查询**：`{entity}:{id}` → `book:1`, `customer:100`
- **关联查询**：`{entity}:{ref1_id}:{ref2_id}` → `order:1:5`
- **列表查询**：`{entity}:list:{criteria}` → `book:list:author:老舍`

### 示例

```java
// Book 查询
"book:1" → Book(id=1)
"book:*" → 所有 book 相关的缓存

// Order 查询
"order:1:5" → OrderDetail(customerId=1, bookId=5)
"order:*" → 所有 order 相关的缓存

// Customer 查询
"customer:10" → Customer(id=10)
```

## 工作流程

### SELECT 操作流程

```
请求 → @CacheOperation(type=SELECT) 
    ↓
检查 Redis 中是否存在 key
    ├─ 存在 → 返回缓存数据
    └─ 不存在 ↓
         执行原方法（查询数据库）
         ↓
         将结果存入 Redis（设置过期时间）
         ↓
         返回结果
```

### UPDATE 操作流程

```
请求 → @CacheOperation(type=UPDATE)
    ↓
清除所有匹配的缓存 key（支持通配符）
    ↓
执行原方法（更新数据库）
    ↓
返回结果
```

### DELETE 操作流程

```
请求 → @CacheOperation(type=DELETE)
    ↓
清除所有匹配的缓存 key（支持通配符）
    ↓
执行原方法（删除数据库）
    ↓
返回结果
```

## 故障排查

### Redis 未启动

**症状**：启动微服务时提示 "Redis 连接失败"

**解决**：
```bash
# 启动 Redis 容器
docker-compose -f redis/docker-compose.yml up -d

# 验证连接
redis-cli -h localhost -p 6379 -a redis123456 ping
```

### 缓存未生效

**症状**：修改数据后，查询仍返回旧数据

**原因**：UPDATE/DELETE 操作的 `keyPrefix` 与 SELECT 操作不匹配

**解决**：确保 key 前缀一致
```java
// ✅ 正确
SELECT: keyPrefix = "book:#id"
UPDATE: keyPrefix = "book:"
DELETE: keyPrefix = "book:"

// ❌ 错误
SELECT: keyPrefix = "book:#id"
UPDATE: keyPrefix = "volume:"  // 不匹配！
```

### 缓存过期时间过短或过长

**调整**：根据业务需求修改 `expire` 参数
```java
// 热数据：1小时
@CacheOperation(..., expire = 3600)

// 冷数据：24小时
@CacheOperation(..., expire = 86400)

// 实时数据：5分钟
@CacheOperation(..., expire = 300)
```

## 监控与维护

### Redis 命令行查看缓存

```bash
# 连接 Redis
redis-cli -h localhost -p 6379 -a redis123456

# 查看所有 key
KEYS *

# 查看特定前缀的 key
KEYS book:*

# 查看 key 的值
GET book:1

# 查看 key 的过期时间（秒）
TTL book:1

# 手动删除缓存
DEL book:1
FLUSHDB  # 清空当前数据库的所有缓存
```

### 常用管理命令

```bash
# 查看内存使用情况
INFO memory

# 查看连接数
INFO clients

# 查看数据库信息
INFO keyspace

# 持久化数据
BGSAVE
```

## 最佳实践

1. **合理选择缓存时间**：根据数据变化频率设置合适的过期时间
2. **避免缓存穿透**：对于查询结果为 null 的情况，建议缓存 null 值或使用布隆过滤器
3. **避免缓存雪崩**：使用不同的过期时间，避免大量 key 同时过期
4. **监控缓存命中率**：定期检查缓存效率，及时调整策略
5. **关键数据一致性**：对于高一致性要求的数据，考虑使用发布/订阅机制实时更新缓存

## 后续扩展

- [ ] 缓存预热（项目启动时加载热数据）
- [ ] 缓存统计（记录命中率、访问量等指标）
- [ ] 分布式缓存锁（防止缓存击穿）
- [ ] 缓存版本管理（支持多版本并存）
- [ ] Redis 集群支持（主从复制、哨兵模式）

