package com.shopping.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger配置类
 * 用于配置API文档的基本信息
 * 通用配置，可被各个微服务继承使用
 * 
 * @author mazewei
 */
@Configuration
public class SwaggerConfig {

    @Value("${spring.application.name:微服务}")
    private String applicationName;

    /**
     * 配置OpenAPI文档信息
     * @return OpenAPI配置对象
     */
    @Bean("commonOpenAPI")
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("电商应用服务平台API文档")
                        .description("基于Spring Boot的微服务系统，提供完整的业务功能接口")
                        .version("1.0.0"));
    }
}