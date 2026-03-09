package com.companion.user;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * 用户服务启动类
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.companion"})
public class CompanionUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(CompanionUserApplication.class, args);
    }
}
