# Docker 部署说明

## 启动服务

```bash
# 进入 database 目录
cd database

# 启动 MySQL 和 PhpMyAdmin
docker-compose up -d

# 查看容器状态
docker-compose ps

# 查看服务日志
docker-compose logs -f mysql
```

## 访问地址

- **PhpMyAdmin**：http://localhost:8080
  - 用户名：root
  - 密码：root123456

- **MySQL连接信息**
  - Host：localhost 或 docker 所在主机IP
  - Port：3306
  - User：root 或 bookstore_user
  - Password：root123456 或 bookstore_pass
  - Database：bookstore_db

## 配置说明

| 参数 | 值 | 说明 |
|------|-----|------|
| MYSQL_ROOT_PASSWORD | root123456 | Root 用户密码 |
| MYSQL_DATABASE | bookstore_db | 初始数据库名 |
| MYSQL_USER | bookstore_user | 普通用户 |
| MYSQL_PASSWORD | bookstore_pass | 普通用户密码 |
| TZ | Asia/Shanghai | 时区设置 |
| MySQL Port | 3306 | 容器内端口 |
| PhpMyAdmin Port | 8080 | 本地访问端口 |

## 常用命令

```bash
# 停止服务
docker-compose down

# 停止并删除数据卷
docker-compose down -v

# 重启服务
docker-compose restart

# 进入 MySQL 容器
docker-compose exec mysql bash

# MySQL 命令行
docker-compose exec mysql mysql -uroot -proot123456
```

## Spring Boot 连接配置

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://mysql:3306/bookstore_db
    username: bookstore_user
    password: bookstore_pass
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
```

## 初始化 SQL

在 `database/init-db.sql` 文件中写入建表语句，启动时会自动执行。
