# 案例：Spring 依赖注入

本目录是一次完整跑通的产物，用来说明这个技能**实际会交付什么**。

## 目录内容

```
spring-di/
├── README.md          本文件（案例说明）
├── 上手报告.md         技能的主要产出：架构 + 能力清单 + Demo + 踩坑 + 指南
├── scan_report.json   scan_project.py 的原始输出（所有结论的数据来源）
└── demo/              完整可运行工程（被分析的项目，同时作为 Demo）
```

## 链路是怎么走的

```bash
# 1. 扫描（阶段1）
python scripts/scan_project.py examples/spring-di/demo -o scan_report.json
# → 输出：maven / spring-boot / 9 个 java 文件 / 7 个 Bean
#        注入方式 字段1 构造器2 setter1

# 2. 按假设确认表执行（阶段0-3）
# → 目标=集成开发、深度=标准、Demo 形态=完整工程、重点关注=依赖注入

# 3. 产出报告（阶段4-6）→ 上手报告.md

# 4. Demo 自检（阶段4）
python scripts/check_demo.py examples/spring-di/demo
# → 无 ERROR
```

## 这个案例证明了什么

| 验收标准 | 本案例的体现 |
|----------|-------------|
| 核心能力展示清晰 | 能力分三级（核心 4 条 / 进阶 2 条），每条五字段齐全，高频度有依据 |
| Demo 符合实际需求 | 完整 Maven 工程，跑起来能验证 `@Primary` 与 `@Qualifier` 的实际效果 |
| 踩坑点有意义 | 5 条四段式，每条都有"如何避免"；全部是可预防的 |
| 上手指南正确易懂 | 六段齐全，每个命令有预期输出，含失败处理 |

## 特别值得看的：注入方式统计

扫描器能区分**隐式构造器注入**（没有 `@Autowired` 的单构造器，Spring 4.3+ 的写法）。
这个很重要——只按注解扫描会把现代 Spring 代码误判成"全是字段注入"，
进而给出错误的风险提示。

本案例的实际统计：

```
字段 1（OrderService，刻意保留的反例）
构造器 2（ReportService、OrderController，隐式单构造器）
setter 1（NotifyService，required=false 的可选依赖）
```

## 已知限制

Demo 代码与报告中的异常文本**未经实际编译/运行验证**（生成环境无 JDK 17）。
报告第 7 节「未验证项」已如实标注——这也是技能硬规则的要求：不臆测、诚实标注。
