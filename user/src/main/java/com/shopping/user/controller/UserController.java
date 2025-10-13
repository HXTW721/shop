package com.shopping.user.controller;

import com.shopping.user.dto.LoginRequest;
import com.shopping.user.dto.LoginResponse;
import com.shopping.user.dto.RegisterRequest;
import com.shopping.user.dto.RegisterResponse;
import com.shopping.user.dto.UpdateUserRequest;
import com.shopping.user.dto.UpdateUserResponse;
import com.shopping.user.entity.User;
import com.shopping.user.service.UserService;
import com.shopping.common.result.Result;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;



/**
 * 用户控制器
 * 处理用户相关的HTTP请求
 * 
 * @author mazewei
 * @date 2025/9/15
 */
@RestController
@RequestMapping("/user")
//@Slf4j
@Tag(name = "用户管理", description = "用户注册、登录、信息查询等相关接口")
public class UserController {
    
    @Autowired
    private UserService userService;

    /**
     * 用户登录接口
     * @param loginRequest 登录请求
     * @return 登录响应
     */
    @Operation(summary = "用户登录", description = "用户通过用户名和密码进行登录认证")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "登录成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "401", description = "用户名或密码错误")
    })
    @PostMapping("/login")
    public LoginResponse login(@Parameter(description = "登录请求信息，包含用户名和密码") @RequestBody LoginRequest loginRequest) {
        //log.info("用户登录请求: {}", loginRequest.getUserName());


        return userService.login(loginRequest);
    }
    
    /**
     * 用户注册接口
     * @param registerRequest 注册请求
     * @return 注册响应
     */
    @Operation(summary = "用户注册", description = "新用户注册账号")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "注册成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "409", description = "用户名已存在")
    })
    @PostMapping("/register")
    public RegisterResponse register(@Parameter(description = "注册请求信息，包含用户名、密码等") @RequestBody RegisterRequest registerRequest) {
        //log.info("用户注册请求: {}", registerRequest.getUserName());

        return userService.register(registerRequest);
    }

    /**
     * 获取当前登录用户的个人信息
     * @param currentUserId 当前用户ID
     * @return 用户信息
     */
    @Operation(summary = "获取当前用户信息", description = "获取当前登录用户的详细信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "获取成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    @GetMapping("/current")
    public Result<User> getCurrentUserInfo(@Parameter(description = "当前用户ID") @RequestHeader(value = "X-User-Id", required = false) String currentUserId) {
        //log.info("获取当前登录用户信息，用户ID：{}", currentUserId);
        
        try {
            User user = userService.getCurrentUserInfo(currentUserId);
            if (user != null) {
                //log.info("获取当前用户信息成功，用户名：{}", user.getUserName());
                return Result.success(user);
            } else {
                //log.warn("当前用户不存在，用户ID：{}", currentUserId);
                return Result.error("当前用户不存在");
            }
        } catch (Exception e) {
            //log.error("获取当前用户信息异常，用户ID：{}", currentUserId, e);
            return Result.error("获取当前用户信息失败");
        }
    }

    /**
     * 根据用户ID查询个人信息（带权限控制）
     * @param userId 目标用户ID
     * @param currentUserId 当前用户ID
     * @param currentUserRole 当前用户角色
     * @return 用户信息
     */
    @Operation(summary = "根据用户ID查询信息", description = "根据用户ID查询用户详细信息，需要权限验证")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "403", description = "无权限查看该用户信息"),
        @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    @GetMapping("/info/{userId}")
    public Result<User> getUserInfoById(
            @Parameter(description = "目标用户的ID") @PathVariable("userId") String userId,
            @Parameter(description = "当前用户ID") @RequestHeader(value = "X-User-Id", required = false) String currentUserId,
            @Parameter(description = "当前用户角色") @RequestHeader(value = "X-User-Role", required = false) String currentUserRole) {
        
        //log.info("根据用户ID查询个人信息，目标用户ID：{}，当前用户ID：{}，当前用户角色：{}",userId, currentUserId, currentUserRole);
        
        try {
            User user = userService.getUserInfoById(userId, currentUserId, currentUserRole);
            if (user != null) {
                //log.info("查询用户信息成功，用户名：{}", user.getUserName());
                return Result.success(user);
            } else {
                //log.warn("用户不存在或权限不足，用户ID：{}", userId);
                return Result.error("用户不存在或权限不足");
            }
        } catch (Exception e) {
            //log.error("查询用户信息异常，用户ID：{}", userId, e);
            return Result.error("查询用户信息失败");
        }
    }

    /**
     * 根据用户名查询个人信息（带权限控制）
     * @param userName 目标用户名
     * @param currentUserId 当前用户ID
     * @param currentUserRole 当前用户角色
     * @return 用户信息
     */
    @Operation(summary = "根据用户名查询信息", description = "根据用户名查询用户详细信息，需要权限验证")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "403", description = "无权限查看该用户信息"),
        @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    @GetMapping("/info/username/{userName}")
    public Result<User> getUserInfoByUserName(
            @Parameter(description = "目标用户的用户名") @PathVariable("userName") String userName,
            @Parameter(description = "当前用户ID") @RequestHeader(value = "X-User-Id", required = false) String currentUserId,
            @Parameter(description = "当前用户角色") @RequestHeader(value = "X-User-Role", required = false) String currentUserRole) {
        
        //log.info("根据用户名查询个人信息，目标用户名：{}，当前用户ID：{}，当前用户角色：{}",userName, currentUserId, currentUserRole);
        
        try {
            User user = userService.getUserInfoByUserName(userName, currentUserId, currentUserRole);
            if (user != null) {
                //log.info("查询用户信息成功，用户名：{}", user.getUserName());
                return Result.success(user);
            } else {
                //log.warn("用户不存在或权限不足，用户名：{}", userName);
                return Result.error("用户不存在或权限不足");
            }
        } catch (Exception e) {
            //log.error("查询用户信息异常，用户名：{}", userName, e);
            return Result.error("查询用户信息失败");
        }
    }

    /**
     * 修改用户信息接口
     * @param updateRequest 修改请求
     * @param currentUserId 当前用户ID
     * @param currentUserRole 当前用户角色
     * @return 修改响应
     */
    @Operation(summary = "修改用户信息", description = "修改用户信息，普通用户只能修改自己的信息，管理员可以修改所有用户信息")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "修改成功"),
        @ApiResponse(responseCode = "400", description = "参数错误"),
        @ApiResponse(responseCode = "403", description = "无权限修改该用户信息"),
        @ApiResponse(responseCode = "404", description = "用户不存在")
    })
    @PutMapping("/update")
    public UpdateUserResponse updateUserInfo(
            @Parameter(description = "用户信息修改请求") @RequestBody UpdateUserRequest updateRequest,
            @Parameter(description = "当前用户ID") @RequestHeader(value = "X-User-Id", required = false) String currentUserId,
            @Parameter(description = "当前用户角色") @RequestHeader(value = "X-User-Role", required = false) String currentUserRole) {
        
        //log.info("用户信息修改请求，当前用户ID：{}，当前用户角色：{}", currentUserId, currentUserRole);
        
        // 参数验证
//        if (!StringUtils.hasText(currentUserId)) {
//            UpdateUserResponse response = new UpdateUserResponse();
//            response.setCode(400);
//            response.setMessage("用户未登录");
//            return response;
//        }
        
        return userService.updateUserInfo(updateRequest, currentUserId, currentUserRole);
    }
}
