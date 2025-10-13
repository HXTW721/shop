package com.shopping.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息修改响应DTO
 * @author mazewei
 * @date 2025/9/16
 */
@Data
public class UpdateUserResponse {
    
    /**
     * 响应码
     */
    private Integer code;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 用户角色
     */
    private String role;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}