-- Nacos Redis 配置 - 在 bookstore namespace 中添加
-- 配置说明：为所有微服务提供统一的 Redis 配置

-- Product Service Redis 配置
INSERT INTO config_info (
    data_id, group_id, content, md5, gmt_create, gmt_modified, app_name, type, namespace_id
) VALUES (
    'bookstore-product-service',
    'DEFAULT_GROUP',
    'spring:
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
        max-wait: -1ms',
    MD5('...'),
    NOW(),
    NOW(),
    'bookstore-product-service',
    'yaml',
    'bookstore'
) ON DUPLICATE KEY UPDATE gmt_modified = NOW();

-- Order Service Redis 配置
INSERT INTO config_info (
    data_id, group_id, content, md5, gmt_create, gmt_modified, app_name, type, namespace_id
) VALUES (
    'bookstore-order-service',
    'DEFAULT_GROUP',
    'spring:
  redis:
    host: bookstore-redis-local
    port: 6379
    password: redis123456
    database: 1
    timeout: 2000ms
    jedis:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
        max-wait: -1ms',
    MD5('...'),
    NOW(),
    NOW(),
    'bookstore-order-service',
    'yaml',
    'bookstore'
) ON DUPLICATE KEY UPDATE gmt_modified = NOW();

-- User Service Redis 配置
INSERT INTO config_info (
    data_id, group_id, content, md5, gmt_create, gmt_modified, app_name, type, namespace_id
) VALUES (
    'bookstore-user-service',
    'DEFAULT_GROUP',
    'spring:
  redis:
    host: bookstore-redis-local
    port: 6379
    password: redis123456
    database: 2
    timeout: 2000ms
    jedis:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
        max-wait: -1ms',
    MD5('...'),
    NOW(),
    NOW(),
    'bookstore-user-service',
    'yaml',
    'bookstore'
) ON DUPLICATE KEY UPDATE gmt_modified = NOW();
