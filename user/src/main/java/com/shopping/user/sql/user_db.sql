create database if not exists user_db;
use user_db;
CREATE TABLE `user`
(
    `user_id`     VARCHAR(64) NOT NULL COMMENT '用户id',
    `user_name`   VARCHAR(32) NOT NULL COMMENT '用户名',
    `password`    VARCHAR(32) NOT NULL COMMENT '密码',
    `phone`       VARCHAR(32) NOT NULL COMMENT '电话',
    `role`        VARCHAR(32) NOT NULL DEFAULT 'CONSUMER' COMMENT '用户角色:CONSUMER消费者,ADMIN管理员',
    `create_time` DATETIME    NOT NULL COMMENT '创建时间',
    `update_time` DATETIME    NOT NULL COMMENT '修改时间',
    `valid`       INT(2)      NOT NULL DEFAULT 1 COMMENT '记录是否有效:1有效,0无效',
    PRIMARY KEY (`user_id`)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4 COMMENT ='用户表';

INSERT INTO `user` (`user_id`, `user_name`, `password`, `phone`, `role`, `create_time`, `update_time`, `valid`)
VALUES ('1001', 'admin', 'admin123', '13800138001', 'ADMIN', '2025-01-01 10:00:00', '2025-01-01 10:00:00', 1),
           ('1002', 'zhangsan', 'zhang123', '13800138002', 'CONSUMER', '2025-01-02 09:30:00', '2025-01-02 09:30:00', 1),
       ('1003', 'lisi', 'li123456', '13800138003', 'CONSUMER', '2025-01-03 14:20:00', '2025-01-03 14:20:00', 1),
       ('1004', 'wangwu', 'wang2024', '13800138004', 'CONSUMER', '2025-01-04 16:45:00', '2025-01-04 16:45:00', 1),
       ('1005', 'zhaoliu', 'zhao888', '13800138005', 'CONSUMER', '2025-01-05 11:15:00', '2025-01-05 11:15:00', 1),
       ('1006', 'sunqi', 'sun2024', '13800138006', 'CONSUMER', '2025-01-06 08:30:00', '2025-01-06 08:30:00', 1),
       ('1007', 'manager', 'manager123', '13800138007', 'ADMIN', '2025-01-07 13:00:00', '2025-01-07 13:00:00', 1),
       ('1008', 'xiaoming', 'ming123', '13800138008', 'CONSUMER', '2025-01-08 15:20:00', '2025-01-08 15:20:00', 1),
       ('1009', 'xiaohong', 'hong456', '13800138009', 'CONSUMER', '2025-01-09 10:45:00', '2025-01-09 10:45:00', 1),
       ('1010', 'testuser', 'test123', '13800138010', 'CONSUMER', '2025-01-10 12:30:00', '2025-01-10 12:30:00', 0);