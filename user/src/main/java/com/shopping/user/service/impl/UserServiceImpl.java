package com.shopping.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shopping.user.dto.*;
import com.shopping.user.entity.User;
import com.shopping.user.mapper.UserMapper;
import com.shopping.user.service.UserService;

import com.shopping.user.util.JwtUtils;
import com.shopping.user.util.UserHolder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 用户服务实现类
 * 实现用户相关的业务逻辑
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserMapper userMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 用户登录
     */
    @Override
    public LoginResponse login(LoginRequest loginRequest) {
        log.info("用户登录请求：{}", loginRequest.getUserName());
        
        LoginResponse response = new LoginResponse();
        
        try {
            // 参数验证
            if (!StringUtils.hasText(loginRequest.getUserName()) || 
                !StringUtils.hasText(loginRequest.getPassword())) {
                response.setMessage("用户名和密码不能为空");
                response.setCode(400);
                return response;
            }

            // 根据用户名查询用户
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_name", loginRequest.getUserName());
            User user = userMapper.selectOne(queryWrapper);

            if (user == null) {
                response.setMessage("用户名或密码错误");
                response.setCode(401);
                return response;
            }

            // 验证密码
            if (!loginRequest.getPassword().equals(user.getPassword())) {
                response.setMessage("用户名或密码错误");
                response.setCode(401);
                return response;
            }

            // 检查用户状态
            if (user.getValid() == 0) {
                response.setMessage("用户已被禁用");
                response.setCode(403);
                return response;
            }

            // 生成JWT token
            String token = JwtUtils.sign(user.getUserName(), user.getUserId(), user.getRole());
            UserDTO userDTO = new UserDTO();
            userDTO.setId(user.getUserId());
            userDTO.setNickName(user.getUserName());
            String key = "login:token" + token;
            stringRedisTemplate.opsForValue().set(key, userDTO.toString());



            // 设置响应数据
            response.setUserId(user.getUserId());
            response.setUserName(user.getUserName());
            response.setRole(user.getRole());
            response.setToken(token);
            response.setMessage("登录成功");
            response.setCode(200);

            log.info("用户 {} 登录成功", user.getUserName());
            
        } catch (Exception e) {
            log.error("用户登录异常：", e);
            response.setMessage("登录失败，系统异常");
            response.setCode(500);
        }

        return response;
    }

    /**
     * 用户注册
     */
    @Override
    public RegisterResponse register(RegisterRequest registerRequest) {
        log.info("用户注册请求：{}", registerRequest.getUserName());
        
        RegisterResponse response = new RegisterResponse();
        
        try {
            // 参数验证
            if (!StringUtils.hasText(registerRequest.getUserName()) ||
                !StringUtils.hasText(registerRequest.getPassword()) ||
                !StringUtils.hasText(registerRequest.getConfirmPassword())) {
                response.setMessage("用户名、密码和确认密码不能为空");
                response.setCode(400);
                return response;
            }

            // 验证两次密码是否一致
            if (!registerRequest.getPassword().equals(registerRequest.getConfirmPassword())) {
                response.setMessage("两次输入的密码不一致");
                response.setCode(400);
                return response;
            }

            // 检查用户名是否已存在
            QueryWrapper<User> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_name", registerRequest.getUserName());
            User existUser = userMapper.selectOne(queryWrapper);
            if (existUser != null) {
                response.setMessage("用户名已存在");
                response.setCode(409);
                return response;
            }

            // 检查手机号是否已存在
            if (StringUtils.hasText(registerRequest.getPhone())) {
                queryWrapper.clear();
                queryWrapper.eq("phone", registerRequest.getPhone());
                existUser = userMapper.selectOne(queryWrapper);
                if (existUser != null) {
                    response.setMessage("手机号已被注册");
                    response.setCode(409);
                    return response;
                }
            }

            // 创建新用户
            User newUser = new User();
            // 生成唯一的用户ID（使用时间戳+随机数）
            String userId = "U" + System.currentTimeMillis() + String.format("%03d", (int)(Math.random() * 1000));
            newUser.setUserId(userId);
            newUser.setUserName(registerRequest.getUserName());
            newUser.setPassword(registerRequest.getPassword());
            newUser.setPhone(registerRequest.getPhone());
            newUser.setRole("CONSUMER");
            newUser.setCreateTime(LocalDateTime.now());
            newUser.setUpdateTime(LocalDateTime.now());
            newUser.setValid(1);

            // 保存用户
            int result = userMapper.insert(newUser);
            if (result > 0) {
                response.setUserId(newUser.getUserId());
                response.setUserName(newUser.getUserName());
                response.setMessage("注册成功");
                response.setCode(200);
                response.setRegisterTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                
                log.info("用户 {} 注册成功，ID：{}", newUser.getUserName(), newUser.getUserId());
            } else {
                response.setMessage("注册失败");
                response.setCode(500);
            }

        } catch (Exception e) {
            log.error("用户注册异常：", e);
            response.setMessage("注册失败，系统异常");
            response.setCode(500);
        }

        return response;
    }

    /**
     * 根据用户名查询用户
     */
    @Override
    public User getUserByUserName(String userName) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", userName);
        return userMapper.selectOne(queryWrapper);
    }

    /**
     * 根据手机号查询用户
     */
    @Override
    public User getUserByPhone(String phone) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("phone", phone);
        return userMapper.selectOne(queryWrapper);
    }

    /**
     * 根据用户ID查询用户
     */
    @Override
    public User getUserById(String userId) {
        // 直接使用BaseMapper提供的selectById方法
        return userMapper.selectById(userId);
    }



    /**
     * 获取当前登录用户的个人信息
     */
    @Override
    public User getCurrentUserInfo(String currentUserId) {
        return userMapper.selectById(currentUserId);
    }

    /**
     * 根据用户ID查询个人信息（带权限控制）
     */
    @Override
    public User getUserInfoById(String targetUserId, String currentUserId, String currentUserRole) {
        // 管理员可以查看所有用户信息
        if ("admin".equals(currentUserRole)) {
            return userMapper.selectById(targetUserId);
        }
        
        // 普通用户只能查看自己的信息
        if (targetUserId.equals(currentUserId)) {
            return userMapper.selectById(targetUserId);
        }
        
        return null;
    }

    /**
     * 根据用户名查询个人信息（带权限控制）
     */
    @Override
    public User getUserInfoByUserName(String targetUserName, String currentUserId, String currentUserRole) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_name", targetUserName);
        User targetUser = userMapper.selectOne(queryWrapper);
        
        if (targetUser == null) {
            return null;
        }
        
        // 管理员可以查看所有用户信息
        if ("admin".equals(currentUserRole)) {
            return targetUser;
        }
        
        // 普通用户只能查看自己的信息
        if (targetUser.getUserId().equals(currentUserId)) {
            return targetUser;
        }
        
        return null;
    }

    /**
     * 权限验证辅助方法
     * @param currentUserRole 当前用户角色
     * @return 是否为管理员
     */
    private boolean isAdmin(String currentUserRole) {
        return "ADMIN".equals(currentUserRole);
    }

    /**
     * 验证用户是否有权限访问目标用户信息
     * @param targetUserId 目标用户ID
     * @param currentUserId 当前用户ID
     * @param currentUserRole 当前用户角色
     * @return 是否有权限
     */
    private boolean hasPermissionToAccess(String targetUserId, String currentUserId, String currentUserRole) {
        // 管理员可以访问所有用户信息
        if (isAdmin(currentUserRole)) {
            return true;
        }
        // 普通用户只能访问自己的信息
        return targetUserId.equals(currentUserId);
    }

    /**
     * 修改用户信息（带权限控制）
     */
    @Override
    public UpdateUserResponse updateUserInfo(UpdateUserRequest updateRequest, String currentUserId, String currentUserRole) {
        log.info("用户信息修改请求，当前用户ID：{}，角色：{}", currentUserId, currentUserRole);
        
        UpdateUserResponse response = new UpdateUserResponse();
        
        try {
            // 确定目标用户ID
            String targetUserId = updateRequest.getTargetUserId();
            if (!StringUtils.hasText(targetUserId)) {
                // 如果没有指定目标用户ID，则修改自己的信息
                targetUserId = currentUserId;
            }
            
            // 权限验证
            if (!hasPermissionToModify(targetUserId, currentUserId, currentUserRole)) {
                response.setCode(403);
                response.setMessage("没有权限修改该用户信息");
                return response;
            }
            
            // 查询目标用户是否存在
            User targetUser = userMapper.selectById(targetUserId);
            if (targetUser == null) {
                response.setCode(404);
                response.setMessage("目标用户不存在");
                return response;
            }
            
            // 验证用户名是否重复（如果要修改用户名）
            if (StringUtils.hasText(updateRequest.getUserName()) && 
                !updateRequest.getUserName().equals(targetUser.getUserName())) {
                QueryWrapper<User> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("user_name", updateRequest.getUserName());
                User existingUser = userMapper.selectOne(queryWrapper);
                if (existingUser != null) {
                    response.setCode(400);
                    response.setMessage("用户名已存在");
                    return response;
                }
            }
            
            // 验证手机号是否重复（如果要修改手机号）
            if (StringUtils.hasText(updateRequest.getPhone()) && 
                !updateRequest.getPhone().equals(targetUser.getPhone())) {
                QueryWrapper<User> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("phone", updateRequest.getPhone());
                User existingUser = userMapper.selectOne(queryWrapper);
                if (existingUser != null) {
                    response.setCode(400);
                    response.setMessage("手机号已存在");
                    return response;
                }
            }
            
            // 验证角色修改权限（只有管理员可以修改角色）
            if (StringUtils.hasText(updateRequest.getRole()) && 
                !updateRequest.getRole().equals(targetUser.getRole())) {
                if (!isAdmin(currentUserRole)) {
                    response.setCode(403);
                    response.setMessage("只有管理员可以修改用户角色");
                    return response;
                }
            }
            
            // 使用UpdateWrapper进行条件更新
            UpdateWrapper<User> updateWrapper = new UpdateWrapper<>();
            updateWrapper.eq("user_id", targetUserId);
            updateWrapper.set("update_time", LocalDateTime.now());
            
            // 只更新非空字段
            if (StringUtils.hasText(updateRequest.getUserName())) {
                updateWrapper.set("user_name", updateRequest.getUserName());
            }
            if (StringUtils.hasText(updateRequest.getPassword())) {
                updateWrapper.set("password", updateRequest.getPassword());
            }
            if (StringUtils.hasText(updateRequest.getPhone())) {
                updateWrapper.set("phone", updateRequest.getPhone());
            }
            if (StringUtils.hasText(updateRequest.getRole())) {
                updateWrapper.set("role", updateRequest.getRole());
            }
            
            // 执行更新
            int updateCount = userMapper.update(null, updateWrapper);
            if (updateCount > 0) {
                // 查询更新后的用户信息
                User updatedUser = userMapper.selectById(targetUserId);
                
                response.setCode(200);
                response.setMessage("用户信息修改成功");
                response.setUserId(updatedUser.getUserId());
                response.setUserName(updatedUser.getUserName());
                response.setPhone(updatedUser.getPhone());
                response.setRole(updatedUser.getRole());
                response.setUpdateTime(updatedUser.getUpdateTime());
                
                log.info("用户信息修改成功，用户ID：{}", targetUserId);
            } else {
                response.setCode(500);
                response.setMessage("用户信息修改失败");
            }
            
        } catch (Exception e) {
            log.error("用户信息修改异常：", e);
            response.setCode(500);
            response.setMessage("系统异常，请稍后重试");
        }
        
        return response;
    }
    
    /**
     * 验证用户是否有权限修改目标用户信息
     * @param targetUserId 目标用户ID
     * @param currentUserId 当前用户ID
     * @param currentUserRole 当前用户角色
     * @return 是否有权限
     */
    private boolean hasPermissionToModify(String targetUserId, String currentUserId, String currentUserRole) {
        // 管理员可以修改所有用户信息
        if (isAdmin(currentUserRole)) {
            return true;
        }
        // 普通用户只能修改自己的信息
        return targetUserId.equals(currentUserId);
    }
}