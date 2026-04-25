-- Nacos Seata Server Configuration Initialization
-- This script initializes Seata configuration in Nacos

USE nacos_db;

-- Insert Seata namespace
INSERT IGNORE INTO `tenant_info` (
  `kp`,
  `tenant_id`,
  `tenant_name`,
  `tenant_desc`,
  `create_source`,
  `gmt_create`,
  `gmt_modified`
) VALUES (
  '',
  'seata-server',
  'Seata Server',
  'Configuration namespace for Seata distributed transaction coordinator',
  'nacos',
  NOW(),
  NOW()
);

-- Insert Seata Server Configuration
-- dataId: seataServer.properties
-- This configuration contains all Seata server storage and runtime settings
INSERT IGNORE INTO `config_info` (
  `data_id`,
  `group_id`,
  `tenant_id`,
  `content`,
  `md5`,
  `gmt_create`,
  `gmt_modified`,
  `src_user`,
  `src_ip`,
  `app_name`,
  `type`,
  `encrypted_data_key`
) VALUES (
  'seataServer.properties',
  'SEATA_GROUP',
  'seata-server',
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

# Undo log retention
server.undo.logSaveDays=7
server.undo.logDeletePeriod=86400000

# Transaction retry timeout (ms)
# -1 means infinite retry
server.maxCommitRetryTimeout=-1
server.maxRollbackRetryTimeout=-1

# Recovery settings
server.recovery.committingRetryPeriod=1000
server.recovery.asynCommittingRetryPeriod=1000
server.recovery.rollbackingRetryPeriod=1000
server.recovery.timeoutRetryPeriod=1000',
  MD5('store.mode=db'),
  NOW(),
  NOW(),
  'nacos',
  '127.0.0.1',
  'seata-server',
  'properties',
  ''
);
