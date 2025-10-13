package com.shopping.user.dto;

import lombok.Data;

/**
 * 用户注册请求DTO
 * @author mazewei
 * @date 2025/9/16
 */
@Data
public class RegisterRequest {
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 确认密码
     */
    private String confirmPassword;
    
    /**
     * 手机号
     */
    private String phone;
}