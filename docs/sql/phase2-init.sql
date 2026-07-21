-- mall-swarm-meng 精简库表（阶段 2+）
CREATE DATABASE IF NOT EXISTS mall_meng DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mall_meng;

CREATE TABLE IF NOT EXISTS ums_admin (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(64)  NOT NULL UNIQUE,
  password    VARCHAR(128) NOT NULL COMMENT 'BCrypt 密文',
  nick_name   VARCHAR(64)  DEFAULT NULL,
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) COMMENT '后台用户表';

CREATE TABLE IF NOT EXISTS ums_member (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(64)  NOT NULL UNIQUE,
  password    VARCHAR(128) NOT NULL,
  nickname    VARCHAR(64)  DEFAULT NULL,
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) COMMENT '前台会员表';

CREATE TABLE IF NOT EXISTS pms_product (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  name        VARCHAR(128) NOT NULL,
  price       INT          NOT NULL COMMENT '价格，单位：分',
  description VARCHAR(512) DEFAULT NULL,
  publish_status TINYINT   DEFAULT 1 COMMENT '0下架 1上架',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) COMMENT '商品表';

CREATE TABLE IF NOT EXISTS oms_order (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  member_id    BIGINT       NOT NULL,
  order_sn     VARCHAR(64)  NOT NULL UNIQUE,
  total_amount INT          NOT NULL COMMENT '单位：分',
  status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0待付款 1已付款 2已取消',
  create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP
) COMMENT '订单表（精简）';

CREATE TABLE IF NOT EXISTS oms_order_item (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id    BIGINT       NOT NULL,
  product_id  BIGINT       NOT NULL,
  product_name VARCHAR(128) NOT NULL,
  product_price INT        NOT NULL,
  quantity    INT          NOT NULL DEFAULT 1
) COMMENT '订单项';

-- 初始数据由应用启动时 DataInitializer 写入（密码 BCrypt(123456)）
