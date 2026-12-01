# Spring 依赖注入 Demo

演示 Spring 依赖注入的三种写法与「同接口多实现」的选择机制。

## 演示什么

| 能力编号 | 演示点 | 看哪个文件 |
|----------|--------|-----------|
| C-01 | 构造器注入（推荐） | `service/ReportService.java` |
| C-01 | 字段注入（反例） | `service/OrderService.java` |
| C-01 | setter 注入（可选依赖） | `service/NotifyService.java` |
| C-02 | `@Primary` 指定默认实现 | `client/MockPayClient.java` |
| C-02 | `@Qualifier` 精确指定实现 | `service/ReportService.java:23` |
| C-03 | `@Bean` 显式装配 | `config/AppConfig.java` |

## 环境要求

```bash
java -version   # 需要 17+：Spring Boot 3.2.5 的基线版本是 Java 17
mvn -version    # 需要 3.6+
```

## 怎么跑

```bash
cd demo
mvn spring-boot:run
```

启动成功的标志：控制台出现 `Started DemoApplication in X seconds`。

若报 `maven-compiler-plugin` 相关错误，先执行 `mvn -U clean` 强制刷新依赖再重试。

## 验证

```bash
curl http://localhost:8080/di/summary
```

**预期输出**：

```json
{"orderChannel":"mock","reportChannel":"sms","notifyEndpoint":"http://localhost:9000/hook"}
```

三个字段分别说明了什么：

- `orderChannel=mock` —— OrderService 是字段注入且未指定 `@Qualifier`，
  因此拿到标注了 `@Primary` 的 MockPayClient
- `reportChannel=sms` —— ReportService 用 `@Qualifier("smsPayClient")`
  显式指定，优先级高于 `@Primary`，拿到 SmsPayClient
- `notifyEndpoint=...` —— `@Value` 从 application.yml 读取成功

**若返回 500** 且日志含 `NoUniqueBeanDefinitionException`：说明有两个 PayClient 实现
且注入点未指定，检查 `@Primary` 或 `@Qualifier` 是否遗漏。

## 想改哪里

| 想试什么 | 改哪里 |
|----------|--------|
| 去掉 `@Primary` 看报错 | 删掉 `MockPayClient` 的 `@Primary`，重启会报 `NoUniqueBeanDefinitionException` |
| 让 OrderService 走 sms | 在 `OrderService` 的字段上加 `@Qualifier("smsPayClient")` |
| 体验构造器循环依赖 | 给 `OrderService` 和 `ReportService` 互相加构造器依赖，重启会报 `BeanCurrentlyInCreationException` |
| 改默认端口 | `application.yml` 的 `server.port` |

## 依赖版本

Spring Boot `3.2.5`（写死，不用 latest）。
降级到 2.7 需注意：`spring.factories` 的自动配置写法不同，本 Demo 的目录结构不受影响。
