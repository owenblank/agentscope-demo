# 工具系统快速开始

## 文档信息
- **文档编号**: SDD-002-QUICKSTART
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

本指南将帮助您在15分钟内掌握AgentScope工具系统的使用，包括创建第一个工具、测试工具以及在Agent中使用工具。

## 2. 前置条件

### 2.1 环境要求
- Java 17+
- Maven 3.8+
- IDE（IntelliJ IDEA推荐）

### 2.2 项目依赖
确保项目中包含AgentScope依赖：
```xml
<dependency>
    <groupId>io.agentscope</groupId>
    <artifactId>agentscope-core</artifactId>
    <version>1.0.9</version>
</dependency>
```

## 3. 创建第一个工具

### 3.1 简单示例

让我们创建一个问候工具：

```java
package com.paic.pafa.agentscope.tool;

import io.agentscope.core.annotation.AgentTool;
import io.agentscope.core.annotation.ToolParam;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class GreetingTool {

    @AgentTool(
        name = "say_hello",
        description = "向指定的人问好"
    )
    public String sayHello(
        @ToolParam(description = "要问候的人名")
        String name
    ) {
        log.info("向{}问好", name);
        return "你好，" + name + "！很高兴见到你。";
    }
}
```

### 3.2 带参数的工具

创建一个计算器工具：

```java
@Slf4j
public class CalculatorTool {

    @AgentTool(name = "add")
    public double add(
        @ToolParam(description = "第一个加数")
        double a,

        @ToolParam(description = "第二个加数")
        double b
    ) {
        log.debug("执行加法: {} + {}", a, b);
        return a + b;
    }

    @AgentTool(name = "multiply")
    public double multiply(
        @ToolParam(description = "被乘数")
        double a,

        @ToolParam(description = "乘数")
        double b
    ) {
        log.debug("执行乘法: {} × {}", a, b);
        return a * b;
    }
}
```

### 3.3 带可选参数的工具

```java
@Slf4j
public class DateTimeTool {

    @AgentTool(
        name = "get_current_time",
        description = "获取当前时间"
    )
    public String getCurrentTime(
        @ToolParam(description = "时区ID，如Asia/Shanghai，不填则使用系统时区")
        String timeZone,

        @ToolParam(description = "时间格式，如yyyy-MM-dd HH:mm:ss，不填使用默认格式")
        String format
    ) {
        try {
            // 使用默认值
            ZoneId zone = StringUtils.isNotBlank(timeZone)
                ? ZoneId.of(timeZone)
                : ZoneId.systemDefault();

            DateTimeFormatter formatter = StringUtils.isNotBlank(format)
                ? DateTimeFormatter.ofPattern(format)
                : DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            ZonedDateTime now = ZonedDateTime.now(zone);
            return "当前时间: " + now.format(formatter);

        } catch (Exception e) {
            log.error("获取时间失败", e);
            return "获取时间失败: " + e.getMessage();
        }
    }
}
```

## 4. 工具命名规范

### 4.1 工具名称

**规则**:
- 使用snake_case命名
- 以动词开头
- 简洁且描述性强

**示例**:
```
✅ get_current_time
✅ calculate_distance
✅ search_products
✅ send_email

❌ currentTime
❌ calc
❌ product_search
❌ email
```

### 4.2 参数名称

**规则**:
- 使用camelCase命名
- 清晰表达参数含义
- 避免缩写

**示例**:
```
✅ userName
✅ maxPrice
✅ searchQuery

❌ n
❌ p
❌ q
```

## 5. 参数类型支持

### 5.1 基本类型

```java
@AgentTool(name = "example")
public String example(
    @ToolParam(description = "字符串参数")
    String text,

    @ToolParam(description = "整数参数")
    int count,

    @ToolParam(description = "浮点数参数")
    double price,

    @ToolParam(description = "布尔参数")
    boolean enabled
) {
    return "收到参数";
}
```

### 5.2 数组和列表

```java
@AgentTool(name = "process_items")
public String processItems(
    @ToolParam(description = "要处理的项目列表")
    List<String> items
) {
    return "处理了" + items.size() + "个项目";
}
```

### 5.3 对象参数

```java
@AgentTool(name = "create_user")
public String createUser(
    @ToolParam(description = "用户信息")
    User user
) {
    return "创建用户: " + user.getName();
}

// User类
public class User {
    private String name;
    private int age;
    // getter和setter
}
```

## 6. 错误处理

### 6.1 参数验证

```java
@AgentTool(name = "divide")
public double divide(
    @ToolParam(description = "被除数")
    double a,

    @ToolParam(description = "除数")
    double b
) {
    // 参数验证
    if (b == 0) {
        log.warn("除数为零");
        return Double.NaN;
    }

    return a / b;
}
```

### 6.2 异常捕获

```java
@AgentTool(name = "parse_number")
public String parseNumber(
    @ToolParam(description = "数字字符串")
    String numberStr
) {
    try {
        double number = Double.parseDouble(numberStr);
        return "解析成功: " + number;
    } catch (NumberFormatException e) {
        log.error("数字解析失败: {}", numberStr, e);
        return "解析失败: 不是一个有效的数字";
    }
}
```

## 7. 在Agent中使用工具

### 7.1 注册工具

```java
@Component
public class MyAgent extends BaseAgent {

    public MyAgent(LLMModel llmModel, Memory memory) {
        super(
            "MyAgent",
            "你是一个有用的助手，可以使用各种工具帮助用户。",
            llmModel,
            memory
        );

        // 注册工具
        registerTool(new GreetingTool());
        registerTool(new CalculatorTool());
        registerTool(new DateTimeTool());
    }
}
```

### 7.2 工具调用流程

```
用户输入 → Agent分析 → 决策调用工具 → 执行工具 → 获取结果 → 生成回复
```

**示例对话**:
```
用户: 帮我计算25乘以6

Agent: 我需要调用计算器工具
[调用 multiply(a=25, b=6)]
[工具返回: 150.0]
Agent: 25乘以6等于150
```

## 8. 测试工具

### 8.1 单元测试

```java
class CalculatorToolTest {

    @Test
    void testAdd() {
        CalculatorTool calculator = new CalculatorTool();
        double result = calculator.add(2, 3);
        assertEquals(5.0, result);
    }

    @Test
    void testDivideByZero() {
        CalculatorTool calculator = new CalculatorTool();
        double result = calculator.divide(10, 0);
        assertTrue(Double.isNaN(result));
    }
}
```

### 8.2 集成测试

```java
@SpringBootTest
class ToolIntegrationTest {

    @Autowired
    private BaseAgent agent;

    @Test
    void testToolCall() {
        String response = agent.chat("帮我计算3加5");
        assertNotNull(response);
        assertTrue(response.contains("8"));
    }
}
```

## 9. 高级用法

### 9.1 工具组合

```java
@Slf4j
public class DataAnalysisTool {

    @AgentTool(name = "calculate_average")
    public double calculateAverage(
        @ToolParam(description = "数据列表")
        List<Double> data
    ) {
        if (data == null || data.isEmpty()) {
            return 0.0;
        }

        double sum = data.stream()
            .mapToDouble(Double::doubleValue)
            .sum();

        return sum / data.size();
    }

    @AgentTool(name = "find_max")
    public double findMax(
        @ToolParam(description = "数据列表")
        List<Double> data
    ) {
        return data.stream()
            .mapToDouble(Double::doubleValue)
            .max()
            .orElse(0.0);
    }
}
```

### 9.2 复杂参数

```java
@Slf4j
public class EmailTool {

    @AgentTool(name = "send_email")
    public String sendEmail(
        @ToolParam(description = "收件人邮箱")
        String to,

        @ToolParam(description = "邮件主题")
        String subject,

        @ToolParam(description = "邮件正文")
        String body,

        @ToolParam(description = "抄送列表（可选）")
        List<String> cc,

        @ToolParam(description = "是否加急（可选）")
        boolean urgent
    ) {
        log.info("发送邮件: to={}, subject={}, urgent={}", to, subject, urgent);

        // 发送邮件逻辑
        return "邮件已发送给" + to;
    }
}
```

### 9.3 工具链

```java
@Slf4j
public class WebSearchTool {

    @AgentTool(name = "search_web")
    public String searchWeb(
        @ToolParam(description = "搜索关键词")
        String keyword,

        @ToolParam(description = "结果数量，默认10")
        Integer count
    ) {
        if (count == null || count <= 0) {
            count = 10;
        }

        log.info("搜索网页: keyword={}, count={}", keyword, count);

        // 模拟搜索结果
        return "找到" + count + "条关于\"" + keyword + "\"的搜索结果";
    }

    @AgentTool(name = "fetch_page")
    public String fetchPage(
        @ToolParam(description = "页面URL")
        String url
    ) {
        log.info("获取页面: {}", url);

        // 模拟获取页面内容
        return "页面内容: ..." + url;
    }
}
```

## 10. 最佳实践

### 10.1 工具设计原则

#### 单一职责
每个工具只做一件事：
```java
// ✅ 好的设计
@AgentTool(name = "get_temperature")
public double getTemperature(String city);

@AgentTool(name = "get_humidity")
public double getHumidity(String city);

// ❌ 不好的设计
@AgentTool(name = "get_weather_data")
public WeatherData getWeatherData(String city);
```

#### 无状态
工具应该是无状态的：
```java
// ✅ 好的设计：无状态
@AgentTool(name = "add")
public double add(double a, double b) {
    return a + b;
}

// ❌ 不好的设计：有状态
public class Calculator {
    private double result;

    @AgentTool(name = "add")
    public double add(double a, double b) {
        this.result = a + b;
        return result;
    }
}
```

#### 幂等性
相同输入产生相同输出：
```java
// ✅ 幂等设计
@AgentTool(name = "sqrt")
public double sqrt(double a) {
    return Math.sqrt(a);
}

// ❌ 非幂等设计
private int counter = 0;

@AgentTool(name = "get_next_id")
public int getNextId() {
    return counter++;
}
```

### 10.2 参数设计

#### 提供默认值
```java
@AgentTool(name = "get_items")
public String getItems(
    @ToolParam(description = "类别")
    String category,

    @ToolParam(description = "数量，默认10")
    Integer count
) {
    if (count == null || count <= 0) {
        count = 10;
    }
    // ...
}
```

#### 清晰的参数描述
```java
@AgentTool(name = "calculate_tax")
public double calculateTax(
    @ToolParam(description = "税前收入（元）")
    double income,

    @ToolParam(description = "税率（0-1之间的小数，如0.2表示20%）")
    double taxRate
) {
    // ...
}
```

### 10.3 错误处理

#### 友好的错误消息
```java
@AgentTool(name = "parse_date")
public String parseDate(
    @ToolParam(description = "日期字符串")
    String dateStr,

    @ToolParam(description = "日期格式，如yyyy-MM-dd")
    String format
) {
    try {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        LocalDate date = LocalDate.parse(dateStr, formatter);
        return "解析成功: " + date;
    } catch (DateTimeParseException e) {
        log.error("日期解析失败: {}", dateStr, e);
        return "日期格式不正确，请检查格式字符串";
    }
}
```

#### 适当的日志记录
```java
@AgentTool(name = "transfer_money")
public String transferMoney(
    @ToolParam(description = "转出账户")
    String fromAccount,

    @ToolParam(description = "转入账户")
    String toAccount,

    @ToolParam(description = "转账金额")
    double amount
) {
    log.info("转账请求: from={}, to={}, amount={}", fromAccount, toAccount, amount);

    try {
        // 转账逻辑
        boolean success = doTransfer(fromAccount, toAccount, amount);

        if (success) {
            log.info("转账成功: from={}, to={}, amount={}", fromAccount, toAccount, amount);
            return "转账成功";
        } else {
            log.warn("转账失败: from={}, to={}, amount={}", fromAccount, toAccount, amount);
            return "转账失败，请检查账户余额";
        }
    } catch (Exception e) {
        log.error("转账异常: from={}, to={}, amount={}", fromAccount, toAccount, amount, e);
        return "转账失败: " + e.getMessage();
    }
}
```

## 11. 调试技巧

### 11.1 查看生成的Schema

```java
@Component
public class SchemaDebug {

    @Autowired
    private ToolSchemaGenerator generator;

    @PostConstruct
    public void printSchemas() {
        List<Object> tools = List.of(new CalculatorTool());
        List<ToolSchema> schemas = ToolSchemaGenerator.generateSchemas(tools);

        for (ToolSchema schema : schemas) {
            System.out.println("工具名称: " + schema.getName());
            System.out.println("工具描述: " + schema.getDescription());
            System.out.println("工具参数: " + schema.getParameters());
        }
    }
}
```

### 11.2 测试工具调用

```java
@Test
void testToolExecution() {
    // 创建工具
    CalculatorTool tool = new CalculatorTool();

    // 生成Schema
    List<ToolSchema> schemas = ToolSchemaGenerator.generateSchemasFromTool(tool);

    // 准备参数
    Map<String, Object> arguments = new HashMap<>();
    arguments.put("a", 10.0);
    arguments.put("b", 5.0);

    // 执行工具
    ToolExecutionResult result = ToolExecutor.execute(
        schemas.get(0),
        arguments
    );

    // 验证结果
    assertTrue(result.isSuccess());
    assertEquals(15.0, Double.parseDouble(result.getResult()));
}
```

## 12. 常见问题

### Q1: 工具没有被调用
**可能原因**:
- 工具没有注册到Agent
- 工具名称拼写错误
- LLM没有理解工具用途

**解决方案**:
- 确认工具已注册
- 检查工具名称
- 优化工具描述

### Q2: 参数类型转换错误
**可能原因**:
- 参数类型不匹配
- JSON格式错误

**解决方案**:
- 检查参数类型
- 验证JSON格式
- 添加类型转换日志

### Q3: 工具执行异常
**可能原因**:
- 工具内部错误
- 参数验证失败

**解决方案**:
- 查看详细日志
- 添加异常处理
- 返回友好错误信息

## 13. 下一步

### 13.1 深入学习
- 阅读[Tool-Development-Guide.md](./Tool-Development-Guide.md)
- 查看[README.md](./README.md)了解总体设计
- 研究现有工具实现

### 13.2 实践项目
1. 创建一个天气查询工具
2. 创建一个邮件发送工具
3. 创建一个数据查询工具

### 13.3 贡献工具
- 为项目贡献新工具
- 分享使用经验
- 改进工具设计

## 14. 参考资料

- [spec.md](./spec.md) - 功能规格
- [plan.md](./plan.md) - 实施计划
- [README.md](./README.md) - 总体设计
- [Tool-Development-Guide.md](./Tool-Development-Guide.md) - 开发指南

---

**恭喜！您已经掌握了工具系统的基础知识，现在可以开始创建自己的工具了！**
