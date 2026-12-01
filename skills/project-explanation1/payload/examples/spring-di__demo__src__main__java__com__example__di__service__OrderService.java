package com.example.di.service;

import com.example.di.client.PayClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 订单服务 —— 字段注入（不推荐的写法，此处作为反例保留）。
 *
 * 字段注入的问题：
 * 1. 依赖无法声明为 final，对象状态可变；
 * 2. 单元测试必须启动 Spring 容器，或靠反射塞值；
 * 3. 循环依赖会被三级缓存悄悄掩盖，直到运行时才暴露。
 */
@Service
public class OrderService {

    @Autowired
    private PayClient payClient;

    public String createOrder(long amountCents) {
        return payClient.pay(amountCents);
    }

    public String currentChannel() {
        return payClient.channel();
    }
}
