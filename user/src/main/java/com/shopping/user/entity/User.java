package com.shopping.user.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：user
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class User {

    /**
     * 用户ID - 主键
     */
    private String userId;

    /**
     * 用户名 - 唯一
     */
    private String userName;

    /**
     * 密码
     */
    private String password;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 用户角色
     */
    private String role;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 记录是否有效：1有效，0无效
     */
    private Integer valid;
}