package com.example.di.client;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * 默认支付实现。
 * @Primary 的作用：当有多个 PayClient 实现且注入点未指定 @Qualifier 时，
 * 优先选这一个。它会被 @Qualifier 显式指定覆盖。
 */
@Service
@Primary
public class MockPayClient implements PayClient {

    @Override
    public String pay(long amountCents) {
        return "MOCK-" + amountCents;
    }

    @Override
    public String channel() {
        return "mock";
    }
}
