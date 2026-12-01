package com.example.di.service;

import com.example.di.client.PayClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * 通知服务 —— setter 注入 + 配置注入。
 *
 * setter 注入适用于「可选依赖」：容器启动时可以先不注入，
 * 后续允许被替换（例如测试环境换成内存实现）。
 * 必填依赖不建议用这种方式，因为对象可能处于不完整状态。
 */
@Service
public class NotifyService {

    private String endpoint;

    private PayClient fallbackClient;

    /**
     * setter 注入的可选依赖。
     * 与字段注入的区别：这里是方法，可在赋值前后加逻辑（校验、日志、默认值），
     * 且允许运行期被替换。必填依赖仍应走构造器。
     */
    @Autowired(required = false)
    public void setFallbackClient(PayClient fallbackClient) {
        this.fallbackClient = fallbackClient;
    }

    @Value("${notify.endpoint:http://localhost:9000/hook}")
    public void setEndpoint(String endpoint) {
        // 注意：@Value 写在 setter 上会在属性填充阶段执行，
        // 此时可以加校验逻辑，字段注入则做不到。
        this.endpoint = endpoint;
    }

    public String endpoint() {
        return endpoint;
    }
}
