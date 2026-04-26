-- Nacos Seata Server Configuration Initialization
-- This script initializes Seata configuration in Nacos

USE nacos_db;

-- ============================================================
-- 1. 创建 Seata 专用的命名空间（旧版，保留兼容）
-- ============================================================
INSERT IGNORE INTO `tenant_info` (
  `kp`, `tenant_id`, `tenant_name`, `tenant_desc`, `create_source`, `gmt_create`, `gmt_modified`
) VALUES (
  '', 'seata-server', 'Seata Server',
  'Configuration namespace for Seata distributed transaction coordinator',
  'nacos', NOW(), NOW()
);

-- ============================================================
-- 2. 创建 bookstore 微服务命名空间（实际使用的命名空间）
-- ============================================================
INSERT IGNORE INTO `tenant_info` (
  `kp`, `tenant_id`, `tenant_name`, `tenant_desc`, `create_source`, `gmt_create`, `gmt_modified`
) VALUES (
  '', 'bookstore', 'bookstore',
  'Bookstore microservice namespace',
  'nacos', NOW(), NOW()
);

-- ============================================================
-- 3. Seata Server 配置（旧版 seata-server 命名空间，保留兼容）
-- dataId: seataServer.properties, group: SEATA_GROUP, tenant: seata-server
-- ============================================================
INSERT IGNORE INTO `config_info` (
  `data_id`, `group_id`, `tenant_id`,
  `content`, `md5`,
  `gmt_create`, `gmt_modified`, `src_user`, `src_ip`, `app_name`, `type`, `encrypted_data_key`
) VALUES (
  'seataServer.properties', 'SEATA_GROUP', 'seata-server',
  'store.mode=db
#-----db-----
store.db.datasource=druid
store.db.dbType=mysql
store.db.driverClassName=com.mysql.cj.jdbc.Driver
store.db.url=jdbc:mysql://seata-mysql:3306/seata?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
store.db.user=seata_user
store.db.password=seata_pass
# Database connection pool
store.db.minConn=1
store.db.maxConn=20
store.db.maxWait=5000
store.db.validationQuery=SELECT 1 FROM dual
store.db.testOnBorrow=false
store.db.testWhileIdle=true
store.db.timeBetweenEvictionRunsMillis=10000
store.db.numTestsPerEvictionRun=5
# Table names
store.db.globalTable=global_table
store.db.branchTable=branch_table
store.db.lockTable=lock_table
store.db.queryLimit=100
server.undo.logSaveDays=7
server.undo.logDeletePeriod=86400000
server.maxCommitRetryTimeout=-1
server.maxRollbackRetryTimeout=-1
server.recovery.committingRetryPeriod=1000
server.recovery.asynCommittingRetryPeriod=1000
server.recovery.rollbackingRetryPeriod=1000
server.recovery.timeoutRetryPeriod=1000',
  MD5('store.mode=db'),
  NOW(), NOW(), 'nacos', '127.0.0.1', 'seata-server', 'properties', ''
);

-- ============================================================
-- 4. 【核心】Seata 完整配置（bookstore 命名空间，Seata 实际读取的配置）
-- dataId: seataServer.properties, group: SEATA_GROUP, tenant: bookstore
-- 包含：服务端存储配置 + 客户端直连配置（registry.type=file 时使用）
-- ============================================================
INSERT IGNORE INTO `config_info` (
  `data_id`, `group_id`, `tenant_id`,
  `content`, `md5`,
  `gmt_create`, `gmt_modified`, `src_user`, `src_ip`, `app_name`, `type`, `encrypted_data_key`
) VALUES (
  'seataServer.properties', 'SEATA_GROUP', 'bookstore',
  '# 存储模式: DB
store.mode=db
#-----db-----
store.db.datasource=druid
store.db.dbType=mysql
store.db.driverClassName=com.mysql.cj.jdbc.Driver
store.db.url=jdbc:mysql://seata-mysql:3306/seata?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
store.db.user=seata_user
store.db.password=seata_pass
# 数据库连接池
store.db.minConn=1
store.db.maxConn=20
store.db.maxWait=5000
store.db.validationQuery=SELECT 1 FROM dual
store.db.testOnBorrow=false
store.db.testWhileIdle=true
store.db.timeBetweenEvictionRunsMillis=10000
store.db.numTestsPerEvictionRun=5
# 表名
store.db.globalTable=global_table
store.db.branchTable=branch_table
store.db.lockTable=lock_table
store.db.distributedLockTable=distributed_lock
store.db.queryLimit=100
# Undo log
server.undo.logSaveDays=7
server.undo.logDeletePeriod=86400000
server.maxCommitRetryTimeout=-1
server.maxRollbackRetryTimeout=-1
server.recovery.committingRetryPeriod=1000
server.recovery.asynCommittingRetryPeriod=1000
server.recovery.rollbackingRetryPeriod=1000
server.recovery.timeoutRetryPeriod=1000

# ===== 客户端直连配置（registry.type=file 时使用）=====
# 客户端绕过 Nacos 服务发现，通过端口映射直连本地 8091
service.default.grouplist=127.0.0.1:8091
service.vgroupMapping.bookstore_tx_group=default',
  MD5('store.mode=db'),
  NOW(), NOW(), 'nacos', '127.0.0.1', 'seata-server', 'properties', ''
);

-- ============================================================
-- 5. 【客户端专用】Seata 客户端配置（seata.properties）
-- dataId: seata.properties, group: SEATA_GROUP, tenant: bookstore
-- Seata 1.7.0 客户端通过 config.nacos.data-id=seata.properties 读取
-- ============================================================
INSERT IGNORE INTO `config_info` (
  `data_id`, `group_id`, `tenant_id`,
  `content`, `md5`,
  `gmt_create`, `gmt_modified`, `src_user`, `src_ip`, `app_name`, `type`, `encrypted_data_key`
) VALUES (
  'seata.properties', 'SEATA_GROUP', 'bookstore',
  '# Seata 1.7.0 客户端配置
# 通过 registry.type=file 使用这里的 service 配置

# ===== 服务发现配置 =====
# 使用本地文件模式（避免获取 Nacos 上的 Docker 内部 IP）
registry {
  type = "file"
}

# ===== 配置中心 =====
# 虽然 registry.type=file，但配置仍从 Nacos 读取
config {
  type = "nacos"
}

# ===== 服务配置 =====
# 关键：直连本地 127.0.0.1:8091（通过端口映射到 Seata 容器）
service.default.grouplist=127.0.0.1:8091
service.vgroupMapping.bookstore_tx_group=default',
  MD5('registry'),
  NOW(), NOW(), 'nacos', '127.0.0.1', 'seata-client', 'properties', ''
