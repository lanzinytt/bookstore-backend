# 2026 课设 书店管理系统demo

>施工中

## 设计说明

总体架构为使用docker包装jar包，配合配置k8s实现java微服务

使用 mysql数据库和 redis做缓存，nacos用于动态配置application.yml与服务发现（在k8s部署下不作服务发现）

使用 seata实现简单的AT分布式事务，使用 rabbitmq仅用做秒杀接口（没必要使用其做事务）

使用 Prometheus zipkin grafana 进行全链路的监控，使用 jmeter进行压测关键接口（订单提交和秒杀业务）


## 使用说明

配置好.setting文件夹内的私有配置，在WORKFLOW中使用对应ps1构建docker容器并部署即可