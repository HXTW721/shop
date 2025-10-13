package com.shopping.common.auth.util;

import com.shopping.common.vo.UserInfoVo;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * 本地用户工具类
 * 使用ThreadLocal管理当前线程的用户信息和令牌
 */
public class LocalUser {

    private static final ThreadLocal<Map<String, Object>> threadLocal = new ThreadLocal<>();

    private LocalUser() {
    }

    /**
     * 当前用户加入本地缓存
     * @param userInfoVo 用户信息
     * @param token JWT令牌
     */
    public static void set(UserInfoVo userInfoVo, String token) {
        Map<String, Object> map = new HashMap<>();
        map.put("user", userInfoVo);
        map.put("Authorization", token);
        LocalUser.threadLocal.set(map);
    }

    /**a
     * 清除本地缓存中的用户信息
     */
    public static void clear() {
        LocalUser.threadLocal.remove();
    }

    /**
     * 从本地缓存中获取当前用户
     *
     * @return 当前用户，如果不存在则返回null
     */
    public static UserInfoVo getUser() {
        Map<String, Object> map = LocalUser.threadLocal.get();
        if (map == null) {
            return null;
        } else {
            return (UserInfoVo) map.get("user");
        }
    }

    /**
     * 从本地缓存中获取当前用户的JWT令牌
     *
     * @return JWT令牌，如果不存在则返回null
     */
    public static String getToken() {
        Map<String, Object> map = LocalUser.threadLocal.get();
        if (map == null) {
            return null;
        } else {
            return (String) map.get("Authorization");
        }
    }

    /**
     * 从本地缓存中获取当前用户（非空）
     *
     * @return 当前用户
     * @throws Exception 如果用户不存在则抛出异常
     */
    public static UserInfoVo getUserNotNull() throws Exception {
        return Optional.ofNullable(getUser()).orElseThrow(() -> new Exception("用户不存在"));
    }
}