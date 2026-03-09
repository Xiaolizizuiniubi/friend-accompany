package com.companion.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 支付服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.companion"})
public class CompanionPaymentApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanionPaymentApplication.class, args);
    }
}
