package com.example.di.client;

/**
 * 支付客户端接口。
 * 这里刻意准备了两个实现，用于演示「同接口多实现」时 Spring 如何选 Bean。
 */
public interface PayClient {

    /** 发起支付，返回交易号 */
    String pay(long amountCents);

    /** 渠道标识，便于在返回体中观察实际注入的是哪个实现 */
    String channel();
}
