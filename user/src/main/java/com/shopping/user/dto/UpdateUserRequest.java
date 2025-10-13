package com.shopping.user.dto;

import lombok.Data;

/**
 * 用户信息修改请求DTO
 * @author mazewei
 * @date 2025/9/16
 */
@Data
public class UpdateUserRequest {
    
    /**
     * 目标用户ID（管理员修改其他用户时使用）
     */
    private String targetUserId;
    
    /**
     * 用户名
     */
    private String userName;
    
    /**
     * 密码（可选，如果不修改则不传）
     */
    private String password;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 用户角色（只有管理员可以修改）
     */
    private String role;
}