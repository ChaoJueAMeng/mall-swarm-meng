# mall-swarm-meng

从零手写的微服务商城学习项目。对照仓库：`mall-swarm-finished`（只读参考）。

技术基线：Spring Boot 2.7 + Spring Cloud 2021.0.3 + Spring Cloud Alibaba 2021.0.1.0。

## 当前模块（阶段 0 + 阶段 1 Feign 演示）

| 模块 | 端口 | 说明 |
|------|------|------|
| mall-common | — | 统一返回、JWT、常量 |
| mall-gateway | 8201 | 路由 + JWT 全局过滤器 |
| mall-admin | 8080 | 登录发 JWT + 商品列表演示 |
| mall-demo | 8082 | OpenFeign 调用 admin 演示 |

## 启动前准备

1. 安装 JDK 8+、Maven 3.6+
2. 启动 Nacos（推荐 Docker）：

```bash
docker compose -f docker-compose-env.yml up -d
```

打开 http://localhost:8848/nacos （nacos / nacos）

3. 在 IDE 中按顺序启动：`mall-admin` → `mall-gateway` →（可选）`mall-demo`

或命令行：

```bash
mvn clean install -DskipTests
# 分别在各模块目录：
mvn spring-boot:run
```

## 验收接口

演示账号：`admin` / `123456`

```bash
# 1. 登录（走网关，白名单）
curl -X POST http://localhost:8201/mall-admin/admin/login ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"admin\",\"password\":\"123456\"}"

# 2. 带 token 访问商品列表（把下面 TOKEN 换成上一步返回的 token）
curl http://localhost:8201/mall-admin/product/list ^
  -H "Authorization: Bearer TOKEN"

# 3. Feign 演示（需启动 mall-demo，同样需 token）
curl http://localhost:8201/mall-demo/feign/products ^
  -H "Authorization: Bearer TOKEN"

# 4. demo 白名单 hello
curl http://localhost:8201/mall-demo/hello
```

Nacos 控制台「服务管理 → 服务列表」应能看到 `mall-gateway`、`mall-admin`（及 `mall-demo`）。

## 和苍穹外卖的对比（先建立直觉）

| 苍穹外卖 | 本项目 |
|---------|--------|
| 一个 `sky-server` 进程 | 多个独立进程（gateway / admin / demo） |
| `JwtToken*Interceptor` | Gateway 里的 `AuthGlobalFilter`（WebFlux） |
| 路径 `/admin/**` `/user/**` 同端口 | 网关按服务前缀转发，如 `/mall-admin/**` |
| 模块内直接调 Service | 跨服务用 **OpenFeign** + 服务名 |

## 学习阶段文档

见 [docs/LEARNING.md](docs/LEARNING.md)，按阶段 1～5 推进；业务代码以你手写为主。

## 对照阅读（成品仓库）

- `mall-swarm-finished/mall-gateway` 路由与鉴权
- `mall-swarm-finished/mall-common` 的 `CommonResult`
- `mall-swarm-finished/mall-demo` 的 Feign 示例
