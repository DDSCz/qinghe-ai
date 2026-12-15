-- 创建数据库
CREATE DATABASE IF NOT EXISTS qinghe_ai
       DEFAULT CHARACTER SET utf8mb4;
-- 使用数据库
USE qinghe_ai;
-- 创建订单表
CREATE TABLE IF NOT EXISTS orders(
    order_id VARCHAR(32) PRIMARY KEY NOT NULL,
    user_id VARCHAR(32) NOT NULL,
    sport_project VARCHAR(50) NOT NULL,
    order_time DATETIME NOT NULL,
    order_status VARCHAR(20) NOT NULL
);