CREATE DATABASE IF NOT EXISTS ai_db;
USE ai_db;
CREATE TABLE `history` (
    `id` int NOT NULL AUTO_INCREMENT,
    `uid` varchar(100) NOT NULL,
    `name` varchar(100) NOT NULL,
    `type` varchar(100) NOT NULL,
    `video` varchar(100) DEFAULT NULL,
    `count` varchar(100) DEFAULT NULL,
    `score` varchar(100) DEFAULT NULL,
    `createTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
CREATE TABLE `students` (
    `id` int NOT NULL AUTO_INCREMENT,
    `uid` varchar(100) NOT NULL,
    `password` varchar(100) NOT NULL,
    `name` varchar(100) NOT NULL,
    `gender` varchar(100) NOT NULL,
    `age` varchar(100) NOT NULL,
    `height` varchar(100) NOT NULL,
    `weight` varchar(100) NOT NULL,
    `createTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
CREATE TABLE `teacher` (
    `id` int NOT NULL AUTO_INCREMENT,
    `uid` varchar(100) NOT NULL,
    `password` varchar(100) NOT NULL,
    `name` varchar(100) NOT NULL,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
INSERT INTO `teacher`
VALUES ('1', '2001', '123456', 'admin');
CREATE TABLE `current` (
    `id` int NOT NULL AUTO_INCREMENT,
    `uid` varchar(100) NOT NULL,
    `name` varchar(100) NOT NULL,
    `type` varchar(100) NOT NULL,
    `video` varchar(100) DEFAULT NULL,
    `count` varchar(100) DEFAULT NULL,
    `score` varchar(100) DEFAULT NULL,
    `createTime` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;