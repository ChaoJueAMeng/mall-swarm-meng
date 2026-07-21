# 阶段 2 工作清单（mall-admin 业务）

完成阶段 1 后再做。目标：把内存商品换成 MySQL + MyBatis-Plus。

## 步骤

1. 执行 [sql/phase2-init.sql](sql/phase2-init.sql) 建库建表  
2. `mall-admin/pom.xml` 增加 `mybatis-plus-boot-starter`、`mysql-connector-java`  
3. `application.yml` 配置 datasource  
4. 写 `UmsAdmin` / `PmsProduct` 实体与 Mapper  
5. 登录改为查库；使用 `BCryptPasswordEncoder`  
6. `ProductController` 改为 CRUD  
7. （可选）Redis 缓存商品列表  

## 验收

- 重启 admin 后，登录与商品接口读写数据库成功  
- 经网关带 JWT 仍可访问  

对照：`mall-swarm-finished/mall-admin`（鉴权仍用本仓库 JWT，勿抄 OAuth2）。
