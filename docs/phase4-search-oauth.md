# 阶段 4 工作清单（搜索 + OAuth2）

## 4.1 Elasticsearch

1. Docker 启动 ES 7.17.x  
2. 新建 `mall-search` 模块  
3. 从 MySQL 导入商品到 ES 索引  
4. 提供关键词搜索 API；Gateway 加路由  

**新概念**：倒排索引 = 词 → 文档列表；适合全文搜索，和 MySQL `LIKE` 不是同一量级。

## 4.2 OAuth2 认证中心

1. 新建 `mall-auth`，集中签发 token  
2. admin/portal 登录改为调 auth（可用 Feign）  
3. Gateway 改为资源服务器验 JWT（对齐成品 `ResourceServerConfig`）  

建议在 portal/search 跑通后再做，避免认证与业务一起炸。

对照：`mall-swarm-finished/mall-auth`、`mall-search`。
