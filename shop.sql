-- 1. 创建数据库（如果没有）
CREATE DATABASE IF NOT EXISTS order_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

-- 2. 切换到数据库
USE order_db;

CREATE TABLE `order` (
    `order_id` VARCHAR(64) NOT NULL,
    `user_id` VARCHAR(64) NOT NULL,
    `create_time` DATETIME NOT NULL,
    `update_time` DATETIME NOT NULL,
    `valid` INT(2) NOT NULL DEFAULT 1,
    PRIMARY KEY (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE `order_detail` (
    `id` BIGINT(20) NOT NULL AUTO_INCREMENT,
    `order_id` VARCHAR(64) NOT NULL,
    `product_id` VARCHAR(64),
    `amount` INT,
    `create_time` DATETIME NOT NULL,
    `update_time` DATETIME NOT NULL,
    `valid` INT(2) NOT NULL DEFAULT 1,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 1. 创建数据库（如果没有）
CREATE DATABASE IF NOT EXISTS product_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_general_ci;

-- 2. 切换到数据库
USE product_db;

CREATE TABLE `product` (
    `product_id` VARCHAR(64) NOT NULL  AUTO_INCREMENT,
    `product_name` VARCHAR(32) NOT NULL,
    `inventory` INT NOT NULL,
    `price` FLOAT NOT NULL,
    `image` VARCHAR(32) DEFAULT NULL,
    `create_time` DATETIME NOT NULL,
    `update_time` DATETIME NOT NULL,
    `valid` INT(2) NOT NULL DEFAULT 1,
    PRIMARY KEY (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;