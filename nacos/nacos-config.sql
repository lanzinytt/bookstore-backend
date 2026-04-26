
USE nacos_db;

INSERT IGNORE INTO `tenant_info` (
  `kp`, `tenant_id`, `tenant_name`, `tenant_desc`, `create_source`, `gmt_create`, `gmt_modified`
) VALUES (
  '1', 'bookstore', 'bookstore',
  'Bookstore microservice namespace',
  'nacos', NOW(), NOW()
);

INSERT IGNORE INTO `config_info` (
  `data_id`, `group_id`, `tenant_id`,
  `content`, `md5`,
  `gmt_create`, `gmt_modified`, `src_user`, `src_ip`, `app_name`, `type`, `encrypted_data_key`
) VALUES (
  'seataServer.properties', 'SEATA_GROUP', 'bookstore',
  'store.mode=db
store.db.datasource=druid
store.db.dbType=mysql
store.db.driverClassName=com.mysql.cj.jdbc.Driver
store.db.url=jdbc:mysql://seata-mysql:3306/seata?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
store.db.user=seata_user
store.db.password=seata_pass
store.db.minConn=1
store.db.maxConn=20
store.db.maxWait=5000
store.db.validationQuery=SELECT 1 FROM dual
store.db.testOnBorrow=false
store.db.testWhileIdle=true
store.db.timeBetweenEvictionRunsMillis=10000
store.db.numTestsPerEvictionRun=5
store.db.globalTable=global_table
store.db.branchTable=branch_table
store.db.lockTable=lock_table
store.db.distributedLockTable=distributed_lock
store.db.queryLimit=100
server.undo.logSaveDays=7
server.undo.logDeletePeriod=86400000
server.maxCommitRetryTimeout=-1
server.maxRollbackRetryTimeout=-1
server.recovery.committingRetryPeriod=1000
server.recovery.asynCommittingRetryPeriod=1000
server.recovery.rollbackingRetryPeriod=1000
server.recovery.timeoutRetryPeriod=1000
service.default.grouplist=127.0.0.1:8091
service.vgroupMapping.bookstore_tx_group=default',
  MD5('store.mode=db'),
  NOW(), NOW(), 'nacos', '127.0.0.1', 'seata-server', 'properties', ''
);

INSERT IGNORE INTO `config_info` (
  `data_id`, `group_id`, `tenant_id`,
  `content`, `md5`,
  `gmt_create`, `gmt_modified`, `src_user`, `src_ip`, `app_name`, `type`, `encrypted_data_key`
) VALUES (
  'bookstore-product-service',
  'DEFAULT_GROUP',
  'bookstore',
  'spring:
  data:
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
  MD5('spring:'),
  NOW(), NOW(), 'nacos', '127.0.0.1', 'bookstore-product-service', 'yaml', ''
);
INSERT IGNORE INTO `config_info` (
  `data_id`, `group_id`, `tenant_id`,
  `content`, `md5`,
  `gmt_create`, `gmt_modified`, `src_user`, `src_ip`, `app_name`, `type`, `encrypted_data_key`
) VALUES (
  'bookstore-order-service',
  'DEFAULT_GROUP',
  'bookstore',
  'spring:
  data:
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
  MD5('spring:'),
  NOW(), NOW(), 'nacos', '127.0.0.1', 'bookstore-order-service', 'yaml', ''
);
INSERT IGNORE INTO `config_info` (
  `data_id`, `group_id`, `tenant_id`,
  `content`, `md5`,
  `gmt_create`, `gmt_modified`, `src_user`, `src_ip`, `app_name`, `type`, `encrypted_data_key`
) VALUES (
  'bookstore-user-service',
  'DEFAULT_GROUP',
  'bookstore',
  'spring:
  data:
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
  MD5('spring:'),
  NOW(), NOW(), 'nacos', '127.0.0.1', 'bookstore-user-service', 'yaml', ''
);INSERT IGNORE INTO `config_info` (
  `data_id`, `group_id`, `tenant_id`,
  `content`, `md5`,
  `gmt_create`, `gmt_modified`, `src_user`, `src_ip`, `app_name`, `type`, `encrypted_data_key`
) VALUES (
  'seata.properties', 'SEATA_GROUP', 'bookstore',
  '
registry {
  type = "file"
}
config {
  type = "nacos"
}
service.default.grouplist=127.0.0.1:8091
service.vgroupMapping.bookstore_tx_group=default',
  MD5('registry'),
  NOW(), NOW(), 'nacos', '127.0.0.1', 'seata-client', 'properties', ''
