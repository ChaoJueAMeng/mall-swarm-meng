# 学习路线（阶段 1～5）

阶段 0 骨架已就绪。后续以**你动手写业务**为主；每个阶段先读本文件对应小节，再对照 `mall-swarm-finished`。

---

## 阶段 1：吃透微服务骨架

### 新概念速览

**Nacos（注册中心 + 配置中心）**  
苍穹是单体，服务地址写死在配置里。微服务里实例 IP/端口会变，启动时向 Nacos「报到」（服务发现）。Gateway 的 `lb://mall-admin` 表示：去 Nacos 找名为 `mall-admin` 的实例，再负载均衡选一个。

**Spring Cloud Gateway**  
统一入口。与 Nginx 有点像，但跑在 JVM 里，能方便地做鉴权、改请求头。它是 **WebFlux（响应式）**，不能用苍穹那种 Servlet `HandlerInterceptor`，所以用 `GlobalFilter`。

**JWT 放在网关验**  
苍穹在每个请求进 Controller 前拦截。微服务常见做法：网关验一次，把 `X-User-Name` / `X-User-Id` 传给下游。下游若再验一遍也可以（防御网关被绕过）。

**OpenFeign**  
用接口 + 注解声明「要调哪个服务的哪个 HTTP 接口」，运行时发 HTTP。看本仓库 `mall-demo` 的 `AdminProductFeignClient`。

### 建议你自己做的小练习

1. 改 Gateway 白名单，观察未登录访问 `/product/list` 的行为  
2. 给下游加一个简单拦截器，从 `X-User-Id` 写入 ThreadLocal（对齐苍穹 `BaseContext`）  
3. 读懂 `StripPrefix=1`：请求 `/mall-admin/product/list` → 转发到 admin 时变成 `/product/list`

### 验收

- 能口述：客户端 → Gateway → Nacos 找实例 → 业务服务  
- Feign 与「经网关调用」的区别说得清（Feign 默认直连服务，不经 Gateway）

---

## 阶段 2：mall-admin 后台核心

### 目标清单

1. 建库 `mall_meng`，最小表：`ums_admin`、`pms_product`（可从成品 `document/sql/mall.sql` 裁剪）  
2. 引入 MyBatis-Plus + MySQL，去掉内存商品  
3. 登录改查库；密码 BCrypt  
4. 商品 CRUD  
5. Redis：登录验证码或 token 黑名单、商品缓存  

### 依赖提示（加到 mall-admin）

```xml
<dependency>
  <groupId>com.baomidou</groupId>
  <artifactId>mybatis-plus-boot-starter</artifactId>
</dependency>
<dependency>
  <groupId>mysql</groupId>
  <artifactId>mysql-connector-java</artifactId>
</dependency>
```

SQL 草稿见 [sql/phase2-init.sql](sql/phase2-init.sql)。

### 对照

成品 `mall-admin` 的商品/用户 Controller；鉴权仍用我们的 JWT，先不要抄 OAuth2。

---

## 阶段 3：mall-portal 前台

### 目标清单

1. 新建模块 `mall-portal`，注册 Nacos，网关加路由 `/mall-portal/**`  
2. 会员登录（JWT，claim 里区分 client：ADMIN / PORTAL）  
3. 购物车、下单  
4. RabbitMQ 延时关单（你在苍穹已做过；注意队列名、vhost，以及「发送方/消费方都在 portal 进程」）  

### 新概念（如用到）

**MongoDB**：适合半结构化、常追加的浏览历史/收藏；不必强行进 MySQL。到用时再引入。

---

## 阶段 4：搜索 + OAuth2 升级

### Elasticsearch

倒排索引：用关键词快速找到商品文档。模块 `mall-search`：从 MySQL 导入 → 搜索 API。对照成品 `EsProductController`。

### OAuth2 认证中心

把「admin 里发 JWT」收拢到 `mall-auth`；Gateway 改为资源服务器验签。这是原 mall-swarm 的成熟形态，放在你会微服务之后再上，避免一上来概念过载。

---

## 阶段 5：监控与部署

1. `mall-monitor`（Spring Boot Admin）看实例上下线  
2. Nginx 反代前端 + 网关  
3. `docker-compose-app.yml` 编排业务容器  
4. 可选：K8s / ELK  

对照成品 `document/docker/`。

---

## 协作约定

- 每阶段开始可让助手讲解「为什么」和关键文件路径  
- 业务实现你主导；需要时再要「接口清单 / 表结构 / 小段配置」  
- 阶段结束本地能演示，并按需 `git commit`
