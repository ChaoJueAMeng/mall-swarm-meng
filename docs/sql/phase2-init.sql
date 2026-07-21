-- 阶段 2 使用：创建库并导入后，再在 mall-admin 接入 MyBatis-Plus
CREATE DATABASE IF NOT EXISTS mall_meng DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mall_meng;

CREATE TABLE IF NOT EXISTS ums_admin (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  username    VARCHAR(64)  NOT NULL UNIQUE,
  password    VARCHAR(128) NOT NULL COMMENT 'BCrypt 密文',
  nick_name   VARCHAR(64)  DEFAULT NULL,
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) COMMENT '后台用户表（精简）';

CREATE TABLE IF NOT EXISTS pms_product (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  name        VARCHAR(128) NOT NULL,
  price       INT          NOT NULL COMMENT '价格，单位：分',
  description VARCHAR(512) DEFAULT NULL,
  publish_status TINYINT   DEFAULT 1 COMMENT '0下架 1上架',
  create_time DATETIME     DEFAULT CURRENT_TIMESTAMP
) COMMENT '商品表（精简）';

-- 密码明文 123456 的 BCrypt 示例（阶段 2 用 Spring Security Crypto 生成后替换）
-- INSERT INTO ums_admin(username, password, nick_name) VALUES ('admin', '{bcrypt}', '管理员');
