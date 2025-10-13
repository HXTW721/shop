package com.shopping.common.config;

import com.shopping.common.auth.interceptor.TokenInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 基础Web配置类
 * 提供通用的拦截器、资源处理器和视图控制器配置
 * 各个微服务可以继承此类来获得统一的配置
 * 
 * @author mazewei
 */
public abstract class BaseWebConfig implements WebMvcConfigurer {

    /**
     * 创建Token拦截器Bean
     * @return TokenInterceptor实例
     */
    @Bean
    public HandlerInterceptor getAuthenticationInterceptor() {
        return new TokenInterceptor();
    }

    /**
     * 添加拦截器配置
     * 子类可以重写此方法来添加额外的拦截器配置
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this.getAuthenticationInterceptor()).addPathPatterns("/**")
            // 登陆注册接口
            .excludePathPatterns("/user/register").excludePathPatterns("/user/login/**")
            // 首页和根路径
            .excludePathPatterns("/", "/index/**")
            // 封面
            .excludePathPatterns("/file/load/**")
            // swagger 页面资源
            .excludePathPatterns("/swagger-resources/**", "/webjars/**", "/v2/**", "/v3/**", "/swagger-ui.html/**",
                "/swagger-ui/**");
        
        // 调用子类的额外拦截器配置
        addCustomInterceptors(registry);
    }

    /**
     * 添加资源处理器配置
     * @param registry 资源处理器注册器
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**").addResourceLocations("classpath:/META-INF/resources/").setCachePeriod(0);
        registry.addResourceHandler("/swagger-ui/**")
            .addResourceLocations("classpath:/META-INF/resources/webjars/springfox-swagger-ui/").setCachePeriod(0);
        
        // 调用子类的额外资源处理器配置
        addCustomResourceHandlers(registry);
    }

    /**
     * 添加视图控制器配置
     * @param registry 视图控制器注册器
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/swagger-ui/").setViewName("forward:/swagger-ui/index.html");
        
        // 调用子类的额外视图控制器配置
        addCustomViewControllers(registry);
    }

    /**
     * 子类可以重写此方法来添加自定义拦截器
     * @param registry 拦截器注册器
     */
    protected void addCustomInterceptors(InterceptorRegistry registry) {
        // 默认空实现，子类可以重写
    }

    /**
     * 子类可以重写此方法来添加自定义资源处理器
     * @param registry 资源处理器注册器
     */
    protected void addCustomResourceHandlers(ResourceHandlerRegistry registry) {
        // 默认空实现，子类可以重写
    }

    /**
     * 子类可以重写此方法来添加自定义视图控制器
     * @param registry 视图控制器注册器
     */
    protected void addCustomViewControllers(ViewControllerRegistry registry) {
        // 默认空实现，子类可以重写
    }
}