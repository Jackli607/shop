package com.nancy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * Spring Boot 主启动类
 * 确保扫描所有必要的包
 */
@SpringBootApplication
@ComponentScan(basePackages = {"com.nancy"})
public class ShiroAuthorizationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShiroAuthorizationApplication.class, args);
    }
}
