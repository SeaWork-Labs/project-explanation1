package com.example.di.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * 显式配置类。
 *
 * @Configuration 的类本身也是 Bean（会被 CGLIB 增强），
 * 因此在其中调用 orderIdGenerator() 不会真的 new 两次，
 * 而是走容器拿到同一个 singleton —— 这是 @Configuration 与 @Component 的关键差异。
 */
@Configuration
public class AppConfig {

    /**
     * 方法名即 Bean 名：orderIdGenerator。
     * 若其他 Bean 需要区分，可用 @Bean("customName") 显式命名。
     */
    @Bean
    public Clock clock() {
        // 注入 Clock 而非直接调用 System.currentTimeMillis()，
        // 便于测试中固定时间。
        return Clock.systemUTC();
    }
}
