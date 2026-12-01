package com.example.di;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动类。
 * @SpringBootApplication 是三个注解的复合：
 *   @SpringBootConfiguration（本身是 @Configuration）
 *   @EnableAutoConfiguration（开启自动配置）
 *   @ComponentScan（扫描本类所在包及其子包）
 * 因此它必须放在最外层包下，否则子包的 @Service/@Controller 扫描不到。
 */
@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}
