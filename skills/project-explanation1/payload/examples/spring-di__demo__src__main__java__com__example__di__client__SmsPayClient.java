package com.example.di.client;

import org.springframework.stereotype.Service;

/**
 * 备用支付实现。
 * 未标注 @Primary，因此只有在注入点用 @Qualifier("smsPayClient")
 * 指定 Bean 名时才会被选中。
 * 注意 Bean 名默认是「类名首字母小写」：smsPayClient。
 */
@Service
public class SmsPayClient implements PayClient {

    @Override
    public String pay(long amountCents) {
        return "SMS-" + amountCents;
    }

    @Override
    public String channel() {
        return "sms";
    }
}
