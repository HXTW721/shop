package com.shopping.user.dto;

import lombok.Data;

/**
 * 登录响应DTO
 * @author mazewei
 */
@Data
public class LoginResponse {
    
    /**
     * 用户ID
     */
    private String userId;
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 用户角色
     */
    private String role;
    
    /**
     * JWT token
     */
    private String token;
    
    /**
     * 响应消息
     */
    private String message;
    
    /**
     * 响应状态码
     */
    private Integer code;
}