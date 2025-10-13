package com.shopping.common.vo;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 用户信息值对象
 * @author mazewei
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoVo {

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
}