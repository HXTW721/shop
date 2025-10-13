package com.shopping.user.service;

import com.shopping.user.dto.LoginRequest;
import com.shopping.user.dto.LoginResponse;
import com.shopping.user.dto.RegisterRequest;
import com.shopping.user.dto.RegisterResponse;
import com.shopping.user.dto.UpdateUserRequest;
import com.shopping.user.dto.UpdateUserResponse;
import com.shopping.user.entity.User;

/**
 * 用户服务接口
 * 定义用户相关的业务操作
 */
public interface UserService {

    /**
     * 用户登录
     * @param loginRequest 登录请求参数
     * @return 登录响应结果
     */
    LoginResponse login(LoginRequest loginRequest);

    /**
     * 用户注册
     * @param registerRequest 注册请求参数
     * @return 注册响应结果
     */
    RegisterResponse register(RegisterRequest registerRequest);

    /**
     * 根据用户名查询用户
     * @param userName 用户名
     * @return 用户信息
     */
    User getUserByUserName(String userName);



    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户信息
     */
    User getUserByPhone(String phone);

    /**
     * 根据用户ID查询用户
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserById(String userId);

    /**
     * 更新用户最后登录时间
     * @param userId 用户ID
     * @return 是否更新成功
     */
    boolean updateLastLoginTime(String userId);

    /**
     * 获取当前登录用户的个人信息
     * @param currentUserId 当前登录用户ID
     * @return 用户信息
     */
    User getCurrentUserInfo(String currentUserId);

    /**
     * 根据用户ID查询个人信息（带权限控制）
     * @param targetUserId 目标用户ID
     * @param currentUserId 当前登录用户ID
     * @param currentUserRole 当前登录用户角色
     * @return 用户信息
     */
    User getUserInfoById(String targetUserId, String currentUserId, String currentUserRole);

    /**
     * 根据用户名查询个人信息（带权限控制）
     * @param targetUserName 目标用户名
     * @param currentUserId 当前登录用户ID
     * @param currentUserRole 当前登录用户角色
     * @return 用户信息
     */
    User getUserInfoByUserName(String targetUserName, String currentUserId, String currentUserRole);

    /**
     * 修改用户信息（带权限控制）
     * @param updateRequest 修改请求参数
     * @param currentUserId 当前登录用户ID
     * @param currentUserRole 当前登录用户角色
     * @return 修改响应结果
     */
    UpdateUserResponse updateUserInfo(UpdateUserRequest updateRequest, String currentUserId, String currentUserRole);
}