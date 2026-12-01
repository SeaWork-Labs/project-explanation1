package com.example.di.controller;

import com.example.di.service.NotifyService;
import com.example.di.service.OrderService;
import com.example.di.service.ReportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 对外接口层。
 * 依赖全部由构造器注入，Controller 本身无状态。
 */
@RestController
@RequestMapping("/di")
public class OrderController {

    private final OrderService orderService;
    private final ReportService reportService;
    private final NotifyService notifyService;

    public OrderController(OrderService orderService,
                           ReportService reportService,
                           NotifyService notifyService) {
        this.orderService = orderService;
        this.reportService = reportService;
        this.notifyService = notifyService;
    }

    /**
     * 观察各注入方式最终拿到的是哪个实现：
     * 期望返回 orderChannel=mock（@Primary 生效）、reportChannel=sms（@Qualifier 生效）。
     */
    @GetMapping("/summary")
    public Map<String, Object> summary() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("orderChannel", orderService.currentChannel());
        m.put("reportChannel", reportService.channel());
        m.put("notifyEndpoint", notifyService.endpoint());
        return m;
    }
}
