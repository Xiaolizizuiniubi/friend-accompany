package com.companion.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * API网关启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.companion"})
public class CompanionGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanionGatewayApplication.class, args);
    }

    /**
     * 自定义路由定位器（可选，配置文件已配置路由）
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("user-service", r -> r
                        .path("/api/v1/users/**")
                        .uri("http://localhost:8081"))
                .route("order-service", r -> r
                        .path("/api/v1/orders/**")
                        .uri("http://localhost:8082"))
                .route("payment-service", r -> r
                        .path("/api/v1/payments/**")
                        .uri("http://localhost:8083"))
                .build();
    }
}
