# 阶段 3 工作清单（mall-portal）

## 步骤

1. 新建 Maven 模块 `mall-portal`（port 8085），注册 Nacos  
2. 父 POM `modules` 增加该模块；Gateway 增加路由 `/mall-portal/**` → `lb://mall-portal`  
3. 会员注册/登录，JWT claim 增加 `clientType=PORTAL`（与 ADMIN 区分）  
4. 购物车、下单（表结构可从成品 SQL 裁剪 `oms_*`）  
5. RabbitMQ：TTL + 死信（或延迟插件）实现未支付关单——对齐苍穹经验，注意独立进程与队列命名  

## 验收

- 会员登录拿 token，经网关访问 portal 接口  
- 下单后超时未支付，订单自动关闭  

对照：`mall-swarm-finished/mall-portal` 的 `RabbitMqConfig`、`CancelOrderSender/Receiver`。
