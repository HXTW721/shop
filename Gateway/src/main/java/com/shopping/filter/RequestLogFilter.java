package com.shopping.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 请求日志过滤器
 * 记录所有经过网关的请求信息
 */
@Component
public class RequestLogFilter implements GlobalFilter, Ordered {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        // 获取请求信息
        ServerHttpRequest request = exchange.getRequest();
        URI uri = request.getURI();
        String method = request.getMethod() != null ? request.getMethod().name() : "UNKNOWN";
        String path = request.getPath().value();
        String clientIp = getClientIp(request);
        
        // 记录请求开始时间
        long startTime = System.currentTimeMillis();
        String requestTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        
        // 记录请求信息
        System.out.println("[Gateway] Request received: " + requestTime + ", Method: " + method + ", Path: " + path + ", Client IP: " + clientIp + ", URI: " + uri);
        
        // 记录请求头信息
        System.out.println("[Gateway] Request Headers: " + request.getHeaders());
        
        // 调用链中的下一个过滤器
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            // 记录响应信息
            long endTime = System.currentTimeMillis();
            int statusCode = exchange.getResponse().getStatusCode().value();
            String responseTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
            
            System.out.println("[Gateway] Response completed: " + responseTime + ", Status Code: " + statusCode + ", Path: " + path + ", Time taken: " + (endTime - startTime) + "ms");
        }));
    }

    /**
     * 获取客户端真实IP地址
     */
    private String getClientIp(ServerHttpRequest request) {
        String clientIp = request.getHeaders().getFirst("X-Forwarded-For");
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getHeaders().getFirst("Proxy-Client-IP");
        }
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getHeaders().getFirst("WL-Proxy-Client-IP");
        }
        if (clientIp == null || clientIp.isEmpty() || "unknown".equalsIgnoreCase(clientIp)) {
            clientIp = request.getRemoteAddress() != null ? request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
        }
        
        // 多级代理的情况，取第一个IP
        if (clientIp != null && clientIp.contains(",")) {
            clientIp = clientIp.split(",")[0].trim();
        }
        
        return clientIp;
    }

    @Override
    public int getOrder() {
        // 设置过滤器顺序，数值越小，优先级越高
        return -100;
    }
}