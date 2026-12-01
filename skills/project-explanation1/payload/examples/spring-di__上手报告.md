# spring-di-demo 快速上手报告

> 本产出基于以下假设生成（你可直接说"改成 XX"，我会针对性调整）：
> 目标=集成开发 | 深度=标准 | Demo 形态=完整工程 | 重点关注=依赖注入与容器机制

## 0. 一句话结论

一个用于演示 Spring 依赖注入的最小可运行工程：9 个 Java 文件、254 行、7 个 Bean，
把「三种注入方式」和「同接口多实现怎么选」这两件事讲清楚了。

**适合**：想搞清楚 Spring DI 到底怎么选 Bean、构造器注入为什么被推荐的人。
**不适合**：想学 Spring MVC 路由或数据访问——这个工程没有持久层。

---

## 1. 项目速览

| 项 | 内容 | 依据 |
|----|------|------|
| 项目 | spring-di-demo 1.0.0 | pom.xml:12-14 |
| 主语言 / 构建 | Java 17 / Maven | pom.xml:22、pom.xml 存在 |
| 核心框架 | Spring Boot 3.2.5 | pom.xml:8-11（parent） |
| 代码规模 | 11 文件，Java 9 文件 / 254 行 | scan_report.json |
| 入口 | `DemoApplication.main` | DemoApplication.java:14 |
| 依赖 | spring-boot-starter-web / validation / lombok / test | pom.xml:25-45 |

---

## 2. 代码架构

### 2.1 分层结构

| 层 | 职责 | 代表类 | 路径 |
|----|------|--------|------|
| 启动层 | 容器启动与组件扫描 | DemoApplication | `com/example/di/DemoApplication.java:14` |
| 接口层 | 暴露 HTTP 端点 | OrderController | `controller/OrderController.java:18` |
| 业务层 | 订单/报表/通知逻辑 | OrderService、ReportService、NotifyService | `service/` |
| 客户端层 | 外部渠道抽象与实现 | PayClient + 2 实现 | `client/` |
| 配置层 | 显式装配 Bean | AppConfig | `config/AppConfig.java:14` |

### 2.2 模块依赖

```
controller → service → client
                    ↘ config
```

无循环依赖。client 层不依赖 service，方向干净。

### 2.3 主调用链

**链路 1：HTTP 请求 → 观察注入结果**

```
GET /di/summary
  → OrderController.summary()          controller/OrderController.java:44
  → OrderService.currentChannel()      service/OrderService.java:26
  → MockPayClient.channel()            client/MockPayClient.java:25
```

**链路 2：容器启动 → Bean 装配**

```
SpringApplication.run()                DemoApplication.java:14
  → 组件扫描 com.example.di 及子包
  → 实例化 @Service/@RestController/@Configuration
  → 按类型+限定符注入依赖
  → AppConfig.clock() 注册为 Bean     config/AppConfig.java:23
```

### 2.4 扩展机制

| 机制 | 位置 | 怎么用 |
|------|------|--------|
| `@Primary` | `client/MockPayClient.java:14` | 设默认实现，可被 `@Qualifier` 覆盖 |
| `@Qualifier` | `service/ReportService.java:23` | 注入点按 Bean 名精确指定 |
| `@Bean` 显式装配 | `config/AppConfig.java:23` | 第三方类（如 `Clock`）交给容器管理 |
| `@Value` 配置注入 | `service/NotifyService.java:32` | 从 application.yml 取值，支持默认值 |

### 2.5 依赖注入专项

| 注入方式 | 数量 | 位置 | 评价 |
|----------|------|------|------|
| 构造器（隐式） | 2 | `ReportService.java:12`、`OrderController.java:21` | ✅ 推荐，依赖 final 不可变 |
| 字段 | 1 | `OrderService.java:18` | ⚠️ 反例，不可测、易掩盖循环依赖 |
| setter | 1 | `NotifyService.java:27`（`required=false`） | ✅ 可选依赖的正确用法 |

- **Bean 总数 7**：`@Service`×5、`@RestController`×1、`@Bean`×1
- **用户可覆盖点**：`MockPayClient` 的 `@Primary`——换掉它即可全局切换默认支付渠道
- **循环依赖风险**：当前无。但 `OrderService` 是字段注入，一旦未来与 `ReportService`
  互相依赖，会被三级缓存静默兜住，直到运行时才炸（见坑 2）

> 数据来自 `scan_project.py`：`annotation_counts` 与 `injection` 字段。

---

## 3. 核心能力清单

### 核心能力

| 编号 | 能力 | 一句话 | 高频度 | 位置 |
|------|------|--------|--------|------|
| C-01 | 依赖注入 | 容器负责创建对象并把依赖送进来，业务代码不 new | ★★★ | `service/`、`controller/` |
| C-02 | 多实现选择 | 一个接口多个实现时，用 `@Primary`/`@Qualifier`/`List` 决定注入谁 | ★★★ | `client/MockPayClient.java:14` |
| C-03 | 显式装配 `@Bean` | 把非自己写的类（第三方/工具类）交给容器 | ★★ | `config/AppConfig.java:23` |
| C-04 | 配置注入 `@Value` | 从配置文件取值，支持默认值与校验 | ★★ | `service/NotifyService.java:32` |

#### C-01 依赖注入 ★★★

- **一句话**：容器负责创建对象并把它需要的东西送进来，业务代码不 new 依赖
- **适用场景**：需要解耦、需要单测、需要按环境切换实现的任何场合
- **最小用法**：
  ```java
  @Service
  public class ReportService {
      private final PayClient payClient;
      // 构造器注入：依赖 final、可单测、循环依赖启动即暴露
      public ReportService(@Qualifier("smsPayClient") PayClient payClient) {
          this.payClient = payClient;
      }
  }
  ```
- **代码位置**：`service/ReportService.java:12`、`service/OrderService.java:18`、`service/NotifyService.java:27`
- **高频度依据**：工程内 3 个业务类全部使用注入，无任何 `new` 依赖；三种注入方式
  各有实例（扫描统计 field=1 / constructor=2 / setter=1）

#### C-02 多实现选择 ★★★

- **一句话**：`@Primary` 定默认，`@Qualifier` 精确覆盖，`List<T>` 拿全部
- **适用场景**：策略模式、多渠道适配、环境切换
- **最小用法**：
  ```java
  @Service @Primary            // 兜底默认
  class MockPayClient implements PayClient { ... }

  // 注入点显式指定，优先级高于 @Primary
  public ReportService(@Qualifier("smsPayClient") PayClient payClient) { ... }
  ```
- **代码位置**：`client/MockPayClient.java:14`、`client/SmsPayClient.java:14`、`service/ReportService.java:23`
- **高频度依据**：两个实现类 + 两处选择注解，是本工程最核心的演示点（README 首屏即讲这个）

### 进阶能力（含风险）

| 编号 | 能力 | 风险 |
|------|------|------|
| A-01 | `required=false` 可选依赖 | 运行时可能拿到 null，需判空 |
| A-02 | 字段注入 | 掩盖循环依赖、不可测、无法 final |

---

## 4. Demo

### Demo 1：观察三种注入方式最终拿到哪个 Bean

- **演示什么**：C-01 + C-02
- **结构**：见 `demo/` 目录（完整 Maven 工程，含 pom.xml 与 application.yml）
- **关键代码**（`service/OrderService.java:18`）：
  ```java
  @Autowired
  private PayClient payClient;   // 字段注入：未指定 @Qualifier，
                                 // 因此拿到 @Primary 的 MockPayClient
  ```
- **运行**：`cd demo && mvn spring-boot:run`
- **验证**：`curl http://localhost:8080/di/summary`
  预期返回 `{"orderChannel":"mock","reportChannel":"sms","notifyEndpoint":"http://localhost:9000/hook"}`
- **想改哪里**：删掉 `MockPayClient` 的 `@Primary` → 重启报 `NoUniqueBeanDefinitionException`

更多可改项见 `demo/README.md` 的「想改哪里」表。

---

## 5. 踩坑点与注意事项

### P0 · 版本

#### 坑 1：Java 版本低于 17 导致启动失败

- **现象**：`java.lang.UnsupportedClassVersionError: ... compiled by a more recent
  version of the Java Runtime (class file version 61.0)`；或 Maven 报
  `Fatal error compiling: 无效的目标发行版: 17`
- **原因**：Spring Boot 3.x 的基线是 Java 17（class 文件版本 61 = Java 17），
  2.x 才是 Java 8。用 JDK 8 跑 3.x 必然失败。
- **解决**：
  1. 装 JDK 17 并设 `JAVA_HOME`
  2. 或降级 Spring Boot 到 2.7.x（但 2.7 的自动配置走 `spring.factories`，写法不同）
- **如何避免**：新项目直接定 JDK 17；在 pom.xml 显式声明
  `<java.version>17</java.version>`（本工程已做，pom.xml:23），让构建期就报错而不是运行时

### P1 · API 误用

#### 坑 2：字段注入掩盖循环依赖

- **现象**：两个 Service 互相依赖时，用字段注入**启动不报错**，但业务运行时出现
  NPE 或状态不一致；改成构造器注入后，启动直接报
  `BeanCurrentlyInCreationException: Error creating bean with name 'x':
  Requested bean is currently in creation`
- **原因**：字段/setter 注入允许容器先 new 出对象、再填属性（三级缓存提前暴露引用），
  所以循环依赖被兜住了。构造器注入要求先完成构造，双方都构造不完，无法兜住。
- **解决**：
  1. 推荐：重构——把双方共同依赖抽成第三个类
  2. 应急：`@Lazy` 延迟其中一方初始化
  3. 不推荐：改回字段注入（只是掩盖）
- **如何避免**：**团队统一只用构造器注入**，让循环依赖在启动期就暴露。
  本工程 `OrderService` 是字段注入，属于刻意保留的反例。

#### 坑 3：同接口多实现未指定导致启动失败

- **现象**：`NoUniqueBeanDefinitionException: No qualifying bean of type
  'PayClient' available: expected single matching bean but found 2: mockPayClient,smsPayClient`
- **原因**：按类型注入时容器找到多个候选，且没有 `@Primary`、注入点也没有 `@Qualifier`
- **解决**：
  1. 在某个实现上加 `@Primary` 作为默认值
  2. 或在注入点加 `@Qualifier("beanName")`（Bean 名默认是类名首字母小写）
  3. 或注入 `List<PayClient>` 拿到全部实现，自己按条件选
- **如何避免**：新增第二个实现类时，**同步检查所有注入点**是否已有选择策略；
  可以把"新增实现必须同时声明 `@Primary` 或提供 `@Qualifier` 用法"写进 Code Review 清单

#### 坑 4：组件扫描不到

- **现象**：`NoSuchBeanDefinitionException`，但类上明明有 `@Service`
- **原因**：`@SpringBootApplication` 只扫描**启动类所在包及其子包**。
  类放在启动类的上级包或平级其他包，扫不到
- **解决**：把启动类移到最外层包（本工程 `com.example.di`），或显式
  `@ComponentScan(basePackages = "...")`
- **如何避免**：约定启动类必须放在根包下；新增模块时确认包名在根包之下

### P2 · 配置

#### 坑 5：`@Value` 取不到值

- **现象**：字段为 null，或原样输出 `${notify.endpoint}` 字符串
- **原因**：配置源未加载、key 拼写不一致，或 `@Value` 用在 `static` 字段上（不支持）
- **解决**：本工程在 `application.yml` 定义 `notify.endpoint` 并给了默认值
  `@Value("${notify.endpoint:http://localhost:9000/hook}")`
- **如何避免**：`@Value` 一律给默认值；关键配置用
  `@ConfigurationProperties` 替代，支持校验与 IDE 提示

---

## 6. 全流程快速上手指南

### 1. 环境准备

```bash
java -version   # 需要 17+。理由：Spring Boot 3.2.5 基线是 Java 17
mvn -version    # 需要 3.6+
```

JDK 未装：装 JDK 17 并设 `JAVA_HOME`，重开终端再验证。

### 2. 获取代码

```bash
# 本案例已在 examples/spring-di/demo 下，无需 clone
cd examples/spring-di/demo
```

### 3. 构建

```bash
mvn clean install -DskipTests
```

- 若报依赖下载失败：`mvn -U clean install` 强制刷新
- 若报 `无效的目标发行版: 17`：JDK 版本不对，回到第 1 步

### 4. 跑起来

```bash
mvn spring-boot:run
```

### 5. 验证

```bash
curl http://localhost:8080/di/summary
```

**预期输出**：

```json
{"orderChannel":"mock","reportChannel":"sms","notifyEndpoint":"http://localhost:9000/hook"}
```

三个值分别验证：`@Primary` 生效、`@Qualifier` 覆盖生效、`@Value` 读取生效。
返回 500 → 看日志异常类名，对照第 5 节踩坑点。

### 6. 下一步

| 你的目标 | 建议路径 |
|----------|----------|
| 想理解 DI 选型 | 改 `OrderService` 为构造器注入，对比单测写法差异 |
| 想看多实现选择 | 删 `@Primary` 看报错，再加 `@Qualifier` 看恢复 |
| 想看循环依赖 | 让 OrderService 与 ReportService 构造器互依赖，观察启动报错 |
| 想接持久层 | 加 `spring-boot-starter-data-jpa`，注意事务要放在 Service 层 |

---

## 7. 附录

### 出处清单

| 结论 | 出处 |
|------|------|
| 项目/版本/依赖 | pom.xml:8-45 |
| 入口 | DemoApplication.java:14 |
| Bean 数量与分布 | scan_report.json → `spring.beans` |
| 注入方式统计 | scan_report.json → `spring.injection`（field=1/constructor=2/setter=1） |
| 各注入点行号 | OrderService.java:18、ReportService.java:12、NotifyService.java:27、OrderController.java:21 |
| 报错文本（坑 1/2/3/4） | Spring Framework 常见异常，属框架公开行为；未在本工程逐一触发验证 |

### 未验证项

- 本报告中的异常文本为 Spring 框架的标准报错，**未在本机逐一触发验证**
  （本机无 JDK，未能实际运行）。若实践中文本有出入，以实际日志为准。
- Demo 代码未经编译验证（本机无 JDK 17），语法按 Spring Boot 3.2 规范编写。
