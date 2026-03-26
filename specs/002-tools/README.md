# 工具系统 SDD文档

## 文档信息
- **文档编号**: SDD-002
- **文档主题**: 工具系统设计与实现
- **版本**: 3.0.0
- **创建日期**: 2026-03-18
- **最后更新**: 2026-03-20
- **合规性**: 符合《AgentScope企业级智能体开发项目宪法 v1.3.0》

## 1. 概述

### 1.1 背景
工具系统是ReAct Agent的核心组成部分，使Agent能够执行实际操作和获取外部信息。本设计严格遵循《AgentScope企业级智能体开发项目宪法》的技术栈规范和智能体设计规范。

### 1.2 目标
- ✅ **100%使用agentscope-core的Toolkit管理工具**（宪法规范 I）
- ✅ **使用agentscope-core的ToolSchemaGenerator生成Schema**（宪法规范 I）
- ✅ **使用agentscope-core的ToolExecutor执行工具**（宪法规范 I）
- ✅ **统一工具定义和注册机制**（宪法规范 I）
- ✅ **支持工具参数描述和类型推断**
- ✅ **便于扩展新的工具**
- ✅ **工具调用可追踪和可测试**
- ✅ **符合阿里巴巴Java编码规范**（宪法规范）
- ✅ **消除重复造轮子**（宪法规范 I）

### 1.3 宪法合规性声明

本设计完全符合《AgentScope企业级智能体开发项目宪法 v1.3.0》的以下规范：

#### 技术栈规范合规
- ✅ **规范 I**: AgentScope Java框架优先
  - 使用agentscope-core的Toolkit管理工具
  - 使用agentscope-core的ToolSchemaGenerator生成Schema
  - 使用agentscope-core的ToolExecutor执行工具
  - 未重复造轮子，所有自定义组件都有明确理由

#### 智能体设计规范合规
- ✅ **规范 V**: ReAct模式工具调用
  - 使用ReAct推理-行动循环
  - 工具调用可追踪和可测试
  - 支持工具参数描述和类型推断

#### 质量标准合规
- ✅ **Java编码规范**
  - 遵循阿里巴巴Java编码规范
  - 使用SLF4J日志，结构化JSON格式
  - 异常处理符合规范

### 1.3 范围
本文档描述工具系统的设计和实现，包括：
- 工具接口设计
- 工具注解机制
- 基础工具集合
- 领域工具设计

## 2. 架构设计

### 2.1 工具系统架构

```
┌─────────────────────────────────────────┐
│           BaseAgent                     │
│  ┌─────────────────────────────────┐   │
│  │  toolkit: Toolkit               │   │
│  │  (agentscope-core提供)           │   │
│  └─────────────────────────────────┘   │
│                                         │
└──────────────┬──────────────────────────┘
               │
               │ 使用
               │
       ┌───────▼────────┐
       │                │
   ┌───▼──────┐   ┌────▼─────────┐
   │基础工具   │   │  领域工具     │
   ├──────────┤   ├──────────────┤
   │TimeTool  │   │Customer      │
   │Calculator│   │ServiceTool   │
   │Weather   │   │StudyTool     │
   └──────────┘   └──────────────┘
       │               │
       └───────┬───────┘
               │
               ▼
┌──────────────────────────────┐
│   Toolkit (agentscope-core)   │
│  ┌────────────────────────┐  │
│  │ + registerTool()       │  │
│  │ + getTools()           │  │
│  │ + getToolSchemas()     │  │
│  └────────────────────────┘  │
└──────────┬───────────────────┘
           │ 注册
           ▼
    ┌──────────────┐
    │ ToolSchema   │
    │ (框架生成)    │
    │ - name       │
    │ - description│
    │ - parameters │
    └──────────────┘
           │
           │ 执行
           ▼
┌──────────────────────────────┐
│  ToolExecutor (agentscope-core)│
│  ┌────────────────────────┐  │
│  │ + execute()            │  │
│  │ + executeBatch()       │  │
│  └────────────────────────┘  │
└──────────────────────────────┘
```

### 2.2 工具定义规范

#### 2.2.1 使用注解定义工具
```java
@AgentTool(name = "tool_name")
public ReturnType toolMethod(
    @ToolParam(description = "参数说明")
    ParamType paramName
) {
    // 工具实现
}
```

#### 2.2.2 工具特性
- **无状态**: 工具应该是无状态的，便于并发调用
- **幂等性**: 相同输入应产生相同输出
- **错误处理**: 工具应该处理异常情况
- **日志记录**: 记录工具调用和结果

## 3. 基础工具

### 3.1 TimeTool（时间工具）

#### 3.1.1 功能
- 获取当前时间
- 获取当前日期
- 获取时间戳
- 获取时区信息

#### 3.1.2 接口定义
```java
@AgentTool(name = "get_current_time")
public String getCurrentTime(
    @ToolParam(description = "时区ID，如Asia/Shanghai")
    String timeZone,
    @ToolParam(description = "时间格式，如yyyy-MM-dd HH:mm:ss")
    String format
);

@AgentTool(name = "get_current_date")
public String getCurrentDate();

@AgentTool(name = "get_current_timestamp")
public long getCurrentTimestamp();

@AgentTool(name = "get_timezone_info")
public String getTimezoneInfo();
```

#### 3.1.3 使用示例
```java
TimeTool timeTool = new TimeTool();
String currentTime = timeTool.getCurrentTime("Asia/Shanghai", "yyyy-MM-dd HH:mm:ss");
// 输出: "当前时间: 2026-03-18 14:30:45 (时区: Asia/Shanghai)"
```

### 3.2 CalculatorTool（计算器工具）

#### 3.2.1 功能
- 基本四则运算
- 幂运算
- 平方根计算

#### 3.2.2 接口定义
```java
@AgentTool(name = "add")
public double add(
    @ToolParam(description = "第一个加数")
    double a,
    @ToolParam(description = "第二个加数")
    double b
);

@AgentTool(name = "subtract")
public double subtract(double a, double b);

@AgentTool(name = "multiply")
public double multiply(double a, double b);

@AgentTool(name = "divide")
public double divide(double a, double b);

@AgentTool(name = "power")
public double power(double base, double exponent);

@AgentTool(name = "sqrt")
public double sqrt(double a);
```

#### 3.2.3 错误处理
- 除数为0时抛出`ArithmeticException`
- 负数求平方根时抛出`IllegalArgumentException`

### 3.3 WeatherTool（天气工具）

#### 3.3.1 功能
- 查询天气信息
- 获取当前温度
- 获取空气质量
- 获取天气预警

#### 3.3.2 接口定义
```java
@AgentTool(name = "get_weather")
public String getWeather(
    @ToolParam(description = "城市名称")
    String city,
    @ToolParam(description = "查询天数，1-7天")
    Integer days
);

@AgentTool(name = "get_temperature")
public String getTemperature(String city);

@AgentTool(name = "get_air_quality")
public String getAirQuality(String city);

@AgentTool(name = "get_weather_alert")
public String getWeatherAlert(String city);
```

#### 3.3.3 注意事项
- 当前为模拟实现
- 生产环境应集成真实天气API

## 4. 领域工具

### 4.1 CustomerServiceTool（客服工具）

#### 4.1.1 功能
- 订单查询
- 产品信息查询
- 物流查询
- 退换货政策查询
- 售后工单创建

#### 4.1.2 接口定义
```java
@AgentTool(name = "query_order")
public String queryOrder(
    @ToolParam(description = "订单号，如ORD-2024-001")
    String orderId
);

@AgentTool(name = "query_product")
public String queryProduct(
    @ToolParam(description = "产品ID，如PROD-001")
    String productId
);

@AgentTool(name = "query_logistics")
public String queryLogistics(String orderId);

@AgentTool(name = "query_return_policy")
public String queryReturnPolicy(String productType);

@AgentTool(name = "create_support_ticket")
public String createSupportTicket(
    String orderId,
    String issueType,
    String description
);
```

#### 4.1.3 数据存储
- 当前使用内存Map存储模拟数据
- 生产环境应连接数据库或API

### 4.2 StudyTool（学习工具）

#### 4.2.1 功能
- 知识点查询
- 学习建议获取
- 练习题生成
- 答案检查
- 学习进度记录
- 学习资源推荐

#### 4.2.2 接口定义
```java
@AgentTool(name = "query_knowledge")
public String queryKnowledge(
    @ToolParam(description = "知识主题")
    String topic
);

@AgentTool(name = "get_study_suggestion")
public String getStudySuggestion(
    @ToolParam(description = "学科名称")
    String subject,
    @ToolParam(description = "学习难度")
    String level
);

@AgentTool(name = "generate_exercise")
public String generateExercise(
    String subject,
    String topic,
    Integer count
);

@AgentTool(name = "check_answer")
public String checkAnswer(
    String question,
    String answer
);

@AgentTool(name = "record_progress")
public String recordProgress(
    String sessionId,
    String subject,
    String topic,
    Integer mastery
);

@AgentTool(name = "get_learning_resources")
public String getLearningResources(String subject);
```

#### 4.2.3 知识库
- 内置常见学科的基础知识
- 支持扩展更多知识领域

## 5. 工具注册机制

### 5.1 Toolkit（agentscope-core提供）

**职责**：
- 管理工具注册和获取
- 自动生成工具Schema
- 提供工具查询功能

**核心方法**：
```java
// agentscope-core提供
public class Toolkit {
    // 注册工具
    public void registerTool(Object tool);

    // 获取所有工具
    public List<Object> getTools();

    // 获取工具Schema
    public List<Map<String, Object>> getToolSchemas();
}
```

### 5.2 工具注册流程

```java
// 使用agentscope-core的Toolkit
Toolkit toolkit = new Toolkit();

// 注册工具（自动生成Schema）
toolkit.registerTool(new TimeTool());
toolkit.registerTool(new CalculatorTool());
toolkit.registerTool(new CustomerServiceTool());

// 通过Builder创建Agent
BaseAgent agent = new BaseAgent(
    BaseAgent.builder()
        .name("CustomerServiceAgent")
        .toolkit(toolkit)  // 设置Toolkit
        .buildReActAgent()
);
```

### 5.3 工具调用流程

1. **LLM决策**：LLM分析需要调用哪些工具
2. **Schema生成**：Toolkit自动生成工具Schema
3. **参数提取**：从LLM响应中提取工具参数
4. **工具执行**：ReActAgent内部使用ToolExecutor执行工具调用
5. **结果返回**：获取工具执行结果
6. **回复生成**：基于结果生成最终回复

**注意**：ToolSchemaGenerator和ToolExecutor是agentscope-core内部使用的，不需要直接调用。

## 6. 工具开发指南

### 6.1 创建新工具
```java
package com.paic.pafa.agentscope.tool;

import io.agentscope.core.annotation.AgentTool;
import io.agentscope.core.annotation.ToolParam;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MyTool {

    @AgentTool(name = "my_function")
    public String myFunction(
        @ToolParam(description = "参数1说明")
        String param1,
        @ToolParam(description = "参数2说明")
        Integer param2
    ) {
        log.debug("执行工具，参数: {}, {}", param1, param2);

        try {
            // 工具逻辑
            String result = doSomething(param1, param2);

            log.debug("工具执行成功，结果: {}", result);
            return result;

        } catch (Exception e) {
            log.error("工具执行失败", e);
            return "执行失败: " + e.getMessage();
        }
    }

    private String doSomething(String param1, Integer param2) {
        // 实现工具逻辑
        return "结果";
    }
}
```

### 6.2 注册工具到Toolkit

```java
// 创建Toolkit
Toolkit toolkit = new Toolkit();

// 注册自定义工具
toolkit.registerTool(new MyTool());

// 注册基础工具
toolkit.registerTool(new TimeTool());
toolkit.registerTool(new CalculatorTool());

// 创建Agent
BaseAgent agent = new BaseAgent(
    BaseAgent.builder()
        .name("MyAgent")
        .description("我的Agent")
        .sysPrompt("你是一个有用的助手")
        .model(chatModel)
        .memory(new InMemoryMemory())
        .toolkit(toolkit)
        .buildReActAgent()
);
```

### 6.2 最佳实践

#### 6.2.1 参数验证
```java
public String myTool(String param) {
    if (param == null || param.trim().isEmpty()) {
        return "参数不能为空";
    }
    // 继续处理
}
```

#### 6.2.2 异常处理
```java
public String myTool(String param) {
    try {
        // 工具逻辑
        return result;
    } catch (SpecificException e) {
        log.error("特定错误", e);
        return "错误: " + e.getMessage();
    } catch (Exception e) {
        log.error("未知错误", e);
        return "处理失败，请稍后重试";
    }
}
```

#### 6.2.3 日志记录
```java
log.debug("工具调用，参数: {}", param);  // 调试日志
log.info("工具执行成功");                // 信息日志
log.warn("警告信息");                    // 警告日志
log.error("错误信息", e);                // 错误日志
```

## 7. 测试

### 7.1 单元测试示例
```java
@Test
void testAdd() {
    CalculatorTool calculator = new CalculatorTool();
    assertEquals(5.0, calculator.add(2, 3));
    assertEquals(-1.0, calculator.add(2, -3));
}

@Test
void testDivideByZero() {
    CalculatorTool calculator = new CalculatorTool();
    assertThrows(ArithmeticException.class, () -> {
        calculator.divide(5, 0);
    });
}
```

### 7.2 集成测试
- 测试工具在Agent中的调用
- 测试工具组合使用
- 测试错误场景处理

## 8. 未来扩展

### 8.1 计划工具
- [ ] DatabaseTool: 数据库查询
- [ ] HttpTool: HTTP请求
- [ ] FileTool: 文件操作
- [ ] EmailTool: 邮件发送

### 8.2 工具增强
- [ ] 工具权限管理
- [ ] 工具调用限流
- [ ] 工具结果缓存
- [ ] 工具性能监控

## 9. 参考资料

- AgentScope工具文档
- Java注解最佳实践
- 工具设计模式
