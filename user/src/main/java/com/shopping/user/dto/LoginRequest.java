package com.shopping.user.dto;

import lombok.Data;

/**
 * 登录请求DTO
 * @author mazewei
 */
@Data
public class LoginRequest {
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 密码
     */
    private String password;
}