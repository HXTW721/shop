package com.shopping.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 网关配置类
 * 包含请求限流、过滤器等配置
 */
@Configuration
public class GatewayConfig {

    /**
     * 用户限流的Key解析器
     * 根据用户请求路径生成限流key
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // 可以根据请求路径、用户信息等生成限流key
            String path = exchange.getRequest().getPath().value();
            // 如果需要根据用户token或session进行限流，可以从请求头或cookie中获取
            String token = exchange.getRequest().getHeaders().getFirst("Authorization");
            
            if (token != null && !token.isEmpty()) {
                return Mono.just(token);
            }
            
            // 默认使用路径作为key
            return Mono.just(path);
        };
    }

    /**
     * 全局异常处理器
     * 处理网关转发过程中的异常
     */
    @Bean
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }

    /**
     * 全局异常处理类
     */
    public static class GlobalExceptionHandler implements org.springframework.web.server.WebExceptionHandler {
        
        @Override
        public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
            // 记录异常信息
            System.err.println("网关转发异常: " + ex.getMessage());
            
            // 设置响应状态码
            exchange.getResponse().setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
            
            // 构建错误响应信息
            String errorMessage = "{\"code\": 500, \"message\": \"网关转发异常，请稍后重试\"}";
            DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(errorMessage.getBytes(StandardCharsets.UTF_8));
            
            return exchange.getResponse().writeWith(Mono.just(buffer));
        }
    }

    /**
     * 简单的路径缓存，用于优化频繁请求的路由查找
     */
    @Bean
    public PathCache pathCache() {
        return new PathCache();
    }

    /**
     * 路径缓存类
     */
    public static class PathCache {
        private final Map<String, String> pathCache = new ConcurrentHashMap<>();
        
        public void put(String key, String value) {
            pathCache.put(key, value);
        }
        
        public String get(String key) {
            return pathCache.get(key);
        }
        
        public void remove(String key) {
            pathCache.remove(key);
        }
    }
}