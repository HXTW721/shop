package com.shopping.user.mapper;

import com.shopping.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;


@Mapper
public interface UserMapper {

    /**
     * 插入用户信息
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(User user);

    /**
     * 根据ID查询用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User selectById(@Param("userId") String userId);

    /**
     * 根据用户名查询用户信息
     * @param userName 用户名
     * @return 用户信息
     */
    User selectByUserName(@Param("userName") String userName);

    /**
     * 根据手机号查询用户信息
     * @param phone 手机号
     * @return 用户信息
     */
    User selectByPhone(@Param("phone") String phone);

    /**
     * 更新用户最后登录时间
     * @param userId 用户ID
     * @return 影响行数
     */
    int updateLastLoginTime(@Param("userId") String userId);

    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 影响行数
     */
    int updateUserInfo(User user);
}