package com.shopping.common.auth.interceptor;

import ch.qos.logback.core.util.StringUtil;
import com.shopping.common.auth.util.JwtUtils;
import com.shopping.common.auth.util.LocalUser;
import com.shopping.common.vo.UserInfoVo;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Enumeration;

/**
 * Token拦截器
 * 用于验证JWT令牌并设置当前用户信息到本地缓存
 * @author mazewei
 */
@Slf4j
public class TokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
        throws Exception {
        log.info("==========>" + request.getMethod() + request.getRequestURI());
        log.info("=========>请求headers:");

        // 获取请求头信息
        Enumeration<String> headerNames = request.getHeaderNames();
        // 使用循环遍历请求头，并通过.getHeader()方法获取一个指定名称的头字段
        while (headerNames.hasMoreElements()) {
            String headerName = headerNames.nextElement();
            log.info(headerName + ":" + request.getHeader(headerName));
        }

        Enumeration<String> paramNames = request.getParameterNames();
        log.info("=========>请求params:");
        while (paramNames.hasMoreElements()) {
            String name = paramNames.nextElement();
            String value = request.getParameter(name);
            log.info(name + ":" + value);
        }

        String token = request.getHeader("Authorization");
        log.info("token in header is: {}", token);
        if (StringUtil.isNullOrEmpty(token)) {
            throw new Exception("token is null");
        }
        UserInfoVo userInfoVo = new UserInfoVo();
        String userId = JwtUtils.getUserId(token);
        String userName = JwtUtils.getUserName(token);
        String userRole = JwtUtils.getUserRole(token);

        userInfoVo.setUserName(userName);
        userInfoVo.setUserId(userId);
        userInfoVo.setRole(userRole);

        // 将用户信息设置到本地缓存中
        LocalUser.set(userInfoVo, token);
        log.info("=========>当前用户："+ LocalUser.getUser());
        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
        ModelAndView modelAndView) throws Exception {
        // 设置字符编码
        response.setCharacterEncoding("UTF-8");
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
        Exception ex) {
        LocalUser.clear();
    }
}