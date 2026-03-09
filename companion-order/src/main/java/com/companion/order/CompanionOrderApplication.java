package com.companion.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

/**
 * 订单服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.companion"})
@EnableFeignClients(basePackages = {"com.companion.order.feign"})
public class CompanionOrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanionOrderApplication.class, args);
    }
}
