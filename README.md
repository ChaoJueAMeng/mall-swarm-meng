# mall-swarm-meng

从零手写的微服务商城学习项目。GitHub：https://github.com/ChaoJueAMeng/mall-swarm-meng  
对照仓库：`mall-swarm-finished`（只读）。

技术基线：Spring Boot 2.7 + Spring Cloud 2021.0.3 + Spring Cloud Alibaba 2021.0.1.0 + MyBatis-Plus + JWT。

## 模块

| 模块 | 端口 | 说明 |
|------|------|------|
| mall-common | — | 统一返回、JWT、UserContext |
| mall-gateway | 8201 | 路由 + JWT 全局过滤器 |
| mall-admin | 8080 | 后台登录 / 商品 CRUD / Redis 缓存 |
| mall-portal | 8085 | 会员、下单、RabbitMQ 延时关单 |
| mall-auth | 8401 | 简化 OAuth2 password 发 token |
| mall-search | 8081 | MySQL → ES 导入与搜索 |
| mall-monitor | 8101 | Spring Boot Admin（meng/123456） |
| mall-demo | 8082 | OpenFeign 演示 |

## 一键中间件

```bash
docker compose -f docker-compose-env.yml up -d
```

包含：Nacos、MySQL（自动执行 `docs/sql/phase2-init.sql`）、Redis、RabbitMQ、Elasticsearch。

- Nacos：http://localhost:8848/nacos （nacos/nacos）
- RabbitMQ：http://localhost:15672 （guest/guest）
- MySQL：root/root，库 `mall_meng`

## 本地启动顺序（IDE）

1. `mall-monitor`（可选）
2. `mall-admin` / `mall-portal` / `mall-auth` / `mall-search` / `mall-demo`
3. `mall-gateway`

```bash
# 需 JDK（推荐 11）编译
set JAVA_HOME=C:\Users\caiji\.jdks\ms-11.0.31
.\mvnw.cmd clean install -DskipTests
```

首次启动 admin 会自动写入 `admin/123456` 与演示商品。

## 验收示例

```bash
# 后台登录
curl -X POST http://localhost:8201/mall-admin/admin/login -H "Content-Type: application/json" -d "{\"username\":\"admin\",\"password\":\"123456\"}"

# 商品列表（替换 TOKEN）
curl http://localhost:8201/mall-admin/product/list -H "Authorization: Bearer TOKEN"

# 统一认证中心
curl -X POST http://localhost:8201/mall-auth/oauth/token -H "Content-Type: application/json" -d "{\"grant_type\":\"password\",\"username\":\"admin\",\"password\":\"123456\",\"client_id\":\"admin\"}"

# 会员注册 + 下单（30 秒未支付自动关单）
curl -X POST http://localhost:8201/mall-portal/sso/register -H "Content-Type: application/json" -d "{\"username\":\"u1\",\"password\":\"123456\"}"
curl -X POST http://localhost:8201/mall-portal/order/create -H "Authorization: Bearer TOKEN" -H "Content-Type: application/json" -d "{\"productId\":1,\"productName\":\"小米手环\",\"productPrice\":19900,\"quantity\":1}"

# ES：先导入再搜索
curl -X POST http://localhost:8201/mall-search/esProduct/importAll
curl "http://localhost:8201/mall-search/esProduct/search?keyword=小米"
```

## 阶段文档

- [docs/LEARNING.md](docs/LEARNING.md)
- [docs/phase2-admin.md](docs/phase2-admin.md) ~ [docs/phase5-deploy.md](docs/phase5-deploy.md)
- Nginx 示例：[document/nginx/nginx.conf](document/nginx/nginx.conf)
- 业务镜像编排模板：[docker-compose-app.yml](docker-compose-app.yml)（先 `mvn package` 再 build）

## 和苍穹外卖的对比

| 苍穹外卖 | 本项目 |
|---------|--------|
| 单进程 sky-server | 多服务 + Nacos + Gateway |
| JwtInterceptor | Gateway `AuthGlobalFilter` |
| BaseContext | `UserContext` + 网关透传请求头 |
| RabbitMQ 关单 | portal 内 TTL+死信（独立进程） |
