# Nacos Docker 部署说明

## 启动服务

```bash
# 进入 nacos 目录
cd nacos

# 启动 Nacos（使用内嵌 H2 数据库）
docker-compose up -d

# 查看容器状态
docker-compose ps

# 查看服务日志
docker-compose logs -f nacos
```

## 访问地址

- **Nacos 控制台**：http://localhost:8848/nacos
  - 用户名：nacos
  - 密码：nacos

- **Nacos gRPC 端口**：localhost:9848（微服务通信）

## 配置说明

| 参数 | 值 | 说明 |
|------|-----|------|
| MODE | standalone | 单机模式，使用内嵌 H2 数据库 |
| NACOS_AUTH_ENABLE | false | 关闭身份验证（开发环境） |
| Nacos HTTP Port | 8848 | Nacos 服务端口 |
| Nacos gRPC Port | 9848 | Nacos gRPC 通信端口 |
| TZ | Asia/Shanghai | 时区设置 |

## 常用命令

```bash
# 停止服务
docker-compose down

# 停止并删除数据卷（清空所有配置）
docker-compose down -v

# 查看容器日志
docker-compose logs -f nacos

# 重启服务
docker-compose restart
```

## 微服务连接配置

在微服务的 `application-local.yml` 中配置：

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: localhost:8848
        namespace: bookstore
        group: DEFAULT_GROUP
      config:
        server-addr: localhost:8848
        namespace: bookstore
        file-extension: yml
```

或使用 Docker 网络中：

```yaml
spring:
  cloud:
    nacos:
      discovery:
        server-addr: nacos:8848  # 容器内通信
```

## 注意事项

- ✅ 开箱即用，无需外部数据库
- ✅ 数据持久化到 `nacos_data` 卷
- ✅ 内嵌 H2 数据库，适合开发环境
- ⚠️ 生产环境建议使用外部 MySQL，改用 `SPRING_DATASOURCE_PLATFORM: mysql` 配置
- ✅ 轻量级，快速启动

## 性能优化建议

生产环境建议配置（使用外部 MySQL）：

```yaml
environment:
  MODE: standalone
  SPRING_DATASOURCE_PLATFORM: mysql
  MYSQL_SERVICE_HOST: mysql-host
  MYSQL_SERVICE_PORT: 3306
  MYSQL_SERVICE_DB_NAME: nacos_db
  MYSQL_SERVICE_USER: nacos
  MYSQL_SERVICE_PASSWORD: nacos_password
  JVM_XMS: 512m
  JVM_XMX: 512m
```

## 故障排查

### 启动失败

```bash
# 查看详细日志
docker-compose logs nacos

# 检查端口是否被占用
netstat -an | findstr :8848  # Windows
lsof -i :8848  # Mac/Linux
```

### Nacos 无法连接

```bash
# 测试 Nacos 连接
curl http://localhost:8848/nacos/v1/console/health/readiness

# 查看 Nacos 版本
curl http://localhost:8848/nacos/v1/console/server/info
```

### 清理重新启动

```bash
docker-compose down -v
docker-compose up -d
```
