package com.shopping.user.dto;

import lombok.Data;

/**
 * 用户注册响应DTO
 * @author mazewei
 * @date 2025/9/16
 */
@Data
public class RegisterResponse {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应状态码
     */
    private Integer code;
    
    /**
     * 注册时间
     */
    private String registerTime;
}