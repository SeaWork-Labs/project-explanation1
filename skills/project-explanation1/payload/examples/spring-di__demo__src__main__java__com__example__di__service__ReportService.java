package com.example.di.service;

import com.example.di.client.PayClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * 报表服务 —— 构造器注入（推荐写法）。
 *
 * 选择构造器注入的三个理由：
 * 1. 依赖可以是 final，对象一旦构造完成状态即不可变；
 * 2. 单测可直接 new ReportService(mock)，不需要 Spring 容器；
 * 3. 若存在循环依赖，启动阶段就抛 BeanCurrentlyInCreationException，
 *    而不是被容器悄悄兜住、留到运行时炸。
 *
 * @Qualifier("smsPayClient") 显式指定实现，优先级高于 @Primary。
 */
@Service
public class ReportService {

    private final PayClient payClient;

    public ReportService(@Qualifier("smsPayClient") PayClient payClient) {
        this.payClient = payClient;
    }

    public String channel() {
        return payClient.channel();
    }
}
