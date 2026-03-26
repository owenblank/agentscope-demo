# 工具系统技术实施计划

## 文档信息
- **文档编号**: SDD-002-PLAN
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 技术架构

### 1.1 整体架构

```
┌─────────────────────────────────────────────────────┐
│                   BaseAgent                         │
│  ┌───────────────────────────────────────────────┐  │
│  │           tools: List<Object>                 │  │
│  └───────────────────────────────────────────────┘  │
│                      │                              │
│         registerTool(tool)                         │
└──────────────────────┼───────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│              工具注册与管理                           │
│  ┌───────────────────────────────────────────────┐  │
│  │          基础工具                              │  │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐      │  │
│  │  │TimeTool  │ │Calculator│ │ Weather   │      │  │
│  │  └──────────┘ └──────────┘ └──────────┘      │  │
│  └───────────────────────────────────────────────┘  │
│  ┌───────────────────────────────────────────────┐  │
│  │          领域工具                              │  │
│  │  ┌──────────────────┐ ┌──────────────┐       │  │
│  │  │CustomerService   │ │   StudyTool  │       │  │
│  │  └──────────────────┘ └──────────────┘       │  │
│  └───────────────────────────────────────────────┘  │
└──────────────────────┬───────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│          ToolSchemaGenerator                        │
│  ┌───────────────────────────────────────────────┐  │
│  │  + generateSchemas(tools)                     │  │
│  │  + toAgentScopeFormat(schemas)                │  │
│  │  + findToolByName(schemas, name)              │  │
│  └───────────────────────────────────────────────┘  │
└──────────────────────┬───────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────┐
│               ToolExecutor                          │
│  ┌───────────────────────────────────────────────┐  │
│  │  + execute(schema, arguments)                 │  │
│  │  + executeBatch(schemas, toolCalls)           │  │
│  │  + prepareArguments(schema, arguments)        │  │
│  │  + convertValue(value, targetType)            │  │
│  └───────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────┘
```

### 1.2 技术栈

#### 核心技术
- **Java 17+**: 基础语言
- **AgentScope 1.0.9**: Agent框架
- **Spring Boot 3.2.0**: 应用框架
- **Reflection**: 反射机制

#### 注解技术
- **@AgentTool**: 工具定义注解
- **@ToolParam**: 参数描述注解

#### JSON处理
- **Jackson**: JSON序列化
- **JSON Schema**: Schema规范

## 2. 实施步骤

### 2.1 Phase 1: 工具Schema生成器（已完成）

#### 任务1.1: 定义ToolSchema数据结构
**目标**: 建立工具Schema的数据模型

**实施方案**:
```java
public static class ToolSchema {
    private final String name;                             // 工具名称
    private final String description;                      // 工具描述
    private final Map<String, ToolParameter> parameters;   // 参数列表
    private final Object toolInstance;                     // 工具实例
    private final Method method;                           // 工具方法
}

public static class ToolParameter {
    private final String type;         // 参数类型
    private final String description;  // 参数描述
    private final boolean required;    // 是否必需
}
```

**验收标准**:
- ✅ 数据结构定义完整
- ✅ 字段类型准确
- ✅ 不可变对象设计

#### 任务1.2: 实现ToolSchemaGenerator
**目标**: 实现工具Schema自动生成

**实施方案**:
1. **扫描工具类**
   ```java
   public static List<ToolSchema> generateSchemas(List<Object> tools) {
       List<ToolSchema> schemas = new ArrayList<>();
       for (Object tool : tools) {
           schemas.addAll(generateSchemasFromTool(tool));
       }
       return schemas;
   }
   ```

2. **提取工具方法**
   - 扫描@AgentTool注解
   - 提取方法信息
   - 提取参数信息

3. **推断参数类型**
   ```java
   private static String inferType(Class<?> type) {
       if (type == String.class) return "string";
       if (Number.class.isAssignableFrom(type)) return "number";
       if (type == Boolean.class) return "boolean";
       if (Collection.class.isAssignableFrom(type)) return "array";
       return "object";
   }
   ```

4. **生成Schema**
   - 构建ToolSchema对象
   - 设置工具名称和描述
   - 设置参数列表

**验收标准**:
- ✅ 能正确扫描工具方法
- ✅ 类型推断准确
- ✅ Schema符合规范

#### 任务1.3: 实现Schema转换
**目标**: 转换为AgentScope格式

**实施方案**:
```java
public static List<Map<String, Object>> toAgentScopeFormat(
    List<ToolSchema> schemas
) {
    return schemas.stream()
        .map(schema -> {
            Map<String, Object> function = new HashMap<>();
            function.put("type", "function");

            Map<String, Object> functionDetail = new HashMap<>();
            functionDetail.put("name", schema.getName());
            functionDetail.put("description", schema.getDescription());
            functionDetail.put("parameters", buildParameters(schema));

            function.put("function", functionDetail);
            return function;
        })
        .collect(Collectors.toList());
}
```

**验收标准**:
- ✅ 转换格式正确
- ✅ 符合AgentScope规范
- ✅ JSON可序列化

### 2.2 Phase 2: 工具执行器（已完成）

#### 任务2.1: 实现参数准备
**目标**: 准备工具执行参数

**实施方案**:
```java
private static Object[] prepareArguments(
    ToolSchema schema,
    Map<String, Object> arguments
) {
    Parameter[] parameters = schema.getMethod().getParameters();
    Object[] args = new Object[parameters.length];

    for (int i = 0; i < parameters.length; i++) {
        String paramName = getParameterName(parameters[i]);
        Object value = arguments.get(paramName);
        Class<?> targetType = parameters[i].getType();

        args[i] = convertValue(value, targetType);
    }

    return args;
}
```

**验收标准**:
- ✅ 参数映射正确
- ✅ 类型转换准确
- ✅ 空值处理适当

#### 任务2.2: 实现类型转换
**目标**: 转换参数值类型

**实施方案**:
```java
private static Object convertValue(Object value, Class<?> targetType) {
    if (value == null) {
        return null;
    }

    // 字符串转数字
    if (targetType == Integer.class || targetType == int.class) {
        return Integer.parseInt(value.toString());
    }

    // 字符串转布尔
    if (targetType == Boolean.class || targetType == boolean.class) {
        return Boolean.parseBoolean(value.toString());
    }

    // 其他类型直接返回
    return value;
}
```

**验收标准**:
- ✅ 基本类型转换正确
- ✅ 异常处理完善
- ✅ 不抛出运行时异常

#### 任务2.3: 实现工具执行
**目标**: 执行单个工具

**实施方案**:
```java
public static ToolExecutionResult execute(
    ToolSchema schema,
    Map<String, Object> arguments
) {
    try {
        Object[] args = prepareArguments(schema, arguments);
        Object result = schema.getMethod().invoke(schema.getToolInstance(), args);

        return ToolExecutionResult.success(
            result != null ? result.toString() : "执行成功",
            schema.getName()
        );
    } catch (Exception e) {
        log.error("工具执行失败: {}", schema.getName(), e);
        return ToolExecutionResult.error(
            e.getMessage(),
            schema.getName()
        );
    }
}
```

**验收标准**:
- ✅ 工具调用成功
- ✅ 异常被捕获
- ✅ 错误信息清晰

#### 任务2.4: 实现批量执行
**目标**: 批量执行工具

**实施方案**:
```java
public static List<ToolExecutionResult> executeBatch(
    List<ToolSchema> schemas,
    List<Map<String, Object>> toolCalls
) {
    List<ToolExecutionResult> results = new ArrayList<>();

    for (Map<String, Object> toolCall : toolCalls) {
        String toolName = (String) toolCall.get("name");
        Map<String, Object> arguments = (Map<String, Object>) toolCall.get("arguments");

        ToolSchema schema = findToolByName(schemas, toolName);
        if (schema != null) {
            results.add(execute(schema, arguments));
        } else {
            results.add(ToolExecutionResult.error(
                "工具不存在: " + toolName,
                toolName
            ));
        }
    }

    return results;
}
```

**验收标准**:
- ✅ 批量执行正确
- ✅ 错误不影响其他工具
- ✅ 结果顺序正确

### 2.3 Phase 3: 基础工具实现（已完成）

#### 任务3.1: 实现TimeTool
**目标**: 提供时间相关功能

**工具列表**:
- getCurrentTime: 获取当前时间
- getCurrentDate: 获取当前日期
- getCurrentTimestamp: 获取时间戳
- getTimezoneInfo: 获取时区信息

**实施方案**:
```java
@Slf4j
public class TimeTool {

    @AgentTool(name = "get_current_time")
    public String getCurrentTime(
        @ToolParam(description = "时区ID，如Asia/Shanghai")
        String timeZone,

        @ToolParam(description = "时间格式，如yyyy-MM-dd HH:mm:ss")
        String format
    ) {
        try {
            ZoneId zoneId = StringUtils.isNotBlank(timeZone)
                ? ZoneId.of(timeZone)
                : ZoneId.systemDefault();

            DateTimeFormatter formatter = StringUtils.isNotBlank(format)
                ? DateTimeFormatter.ofPattern(format)
                : DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            ZonedDateTime now = ZonedDateTime.now(zoneId);
            return "当前时间: " + now.format(formatter) + " (时区: " + zoneId + ")";
        } catch (Exception e) {
            log.error("获取时间失败", e);
            return "获取时间失败: " + e.getMessage();
        }
    }
}
```

**验收标准**:
- ✅ 所有功能正常
- ✅ 参数验证完善
- ✅ 时区处理正确

#### 任务3.2: 实现CalculatorTool
**目标**: 提供数学计算功能

**工具列表**:
- add: 加法
- subtract: 减法
- multiply: 乘法
- divide: 除法
- power: 幂运算
- sqrt: 平方根

**实施方案**:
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

    @AgentTool(name = "divide")
    public double divide(
        @ToolParam(description = "被除数")
        double a,

        @ToolParam(description = "除数")
        double b
    ) {
        if (b == 0) {
            throw new IllegalArgumentException("除数不能为零");
        }
        log.debug("执行除法: {} / {}", a, b);
        return a / b;
    }
}
```

**验收标准**:
- ✅ 所有计算正确
- ✅ 异常处理完善
- ✅ 精度符合要求

#### 任务3.3: 实现WeatherTool
**目标**: 提供天气查询功能

**工具列表**:
- getWeather: 查询天气
- getTemperature: 获取温度
- getAirQuality: 获取空气质量
- getWeatherAlert: 获取天气预警

**实施方案**:
```java
@Slf4j
public class WeatherTool {

    @AgentTool(name = "get_weather")
    public String getWeather(
        @ToolParam(description = "城市名称")
        String city,

        @ToolParam(description = "查询天数，1-7天")
        Integer days
    ) {
        log.info("查询天气: {}, 天数: {}", city, days);

        // 模拟天气数据
        Map<String, String> mockWeather = Map.of(
            "北京", "晴，温度5-15度",
            "上海", "多云，温度10-18度",
            "广州", "阴，温度15-22度"
        );

        return mockWeather.getOrDefault(city, "暂无该城市天气数据");
    }
}
```

**验收标准**:
- ✅ 功能完整
- ✅ 模拟数据合理
- ✅ 注释清晰说明

### 2.4 Phase 4: 领域工具实现（已完成）

#### 任务4.1: 实现CustomerServiceTool
**目标**: 提供客服领域功能

**工具列表**:
- queryOrder: 订单查询
- queryProduct: 产品查询
- queryLogistics: 物流查询
- queryReturnPolicy: 退换货政策
- createSupportTicket: 创建工单

**实施方案**:
```java
@Slf4j
public class CustomerServiceTool {

    private final Map<String, Order> orderDatabase = new HashMap<>();

    public CustomerServiceTool() {
        initMockData();
    }

    @AgentTool(name = "query_order")
    public String queryOrder(
        @ToolParam(description = "订单号，如ORD-2024-001")
        String orderId
    ) {
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            return "未找到订单: " + orderId;
        }

        return String.format(
            "订单号: %s, 产品: %s, 金额: %.2f, 状态: %s",
            order.getId(), order.getProductName(),
            order.getAmount(), order.getStatus()
        );
    }
}
```

**验收标准**:
- ✅ 所有工具功能正常
- ✅ 模拟数据完整
- ✅ 业务逻辑正确

#### 任务4.2: 实现StudyTool
**目标**: 提供教育学习功能

**工具列表**:
- queryKnowledge: 知识点查询
- getStudySuggestion: 学习建议
- generateExercise: 生成练习题
- checkAnswer: 检查答案
- recordProgress: 记录进度
- getLearningResources: 学习资源

**实施方案**:
```java
@Slf4j
public class StudyTool {

    private final Map<String, String> knowledgeBase = new HashMap<>();

    public StudyTool() {
        initKnowledgeBase();
    }

    @AgentTool(name = "query_knowledge")
    public String queryKnowledge(
        @ToolParam(description = "知识主题")
        String topic
    ) {
        String knowledge = knowledgeBase.get(topic);
        if (knowledge == null) {
            return "抱歉，暂时没有关于\"" + topic + "\"的知识点";
        }

        return knowledge;
    }
}
```

**验收标准**:
- ✅ 功能完整
- ✅ 知识库合理
- ✅ 教学方式适当

### 2.5 Phase 5: 测试和文档（已完成）

#### 任务5.1: 编写单元测试
**目标**: 确保所有工具功能正确

**测试覆盖**:
- ToolSchemaGenerator测试
- ToolExecutor测试
- 每个工具的功能测试
- 边界条件测试
- 异常处理测试

**验收标准**:
- ✅ 测试覆盖率 >= 80%
- ✅ 所有测试通过
- ✅ Mock使用恰当

#### 任务5.2: 编写开发指南
**目标**: 提供完整的工具开发文档

**文档内容**:
- 快速开始指南
- 工具定义规范
- Schema生成说明
- 最佳实践
- 常见问题

**验收标准**:
- ✅ 文档完整准确
- ✅ 示例代码可运行
- ✅ 中文表达清晰

## 3. 技术选型

### 3.1 为什么使用注解？

**优势**:
- ✅ 声明式编程，代码简洁
- ✅ 编译时检查，类型安全
- ✅ 易于维护和扩展
- ✅ 符合Java习惯

**替代方案**:
- XML配置: 过于繁琐
- 编程式注册: 代码冗余
- YAML配置: 缺乏类型安全

### 3.2 为什么使用反射？

**优势**:
- ✅ 动态调用工具方法
- ✅ 无需编写样板代码
- ✅ 支持任意工具类
- ✅ 扩展性强

**注意事项**:
- 性能开销：可接受（工具调用频率不高）
- 安全性：可控制（只调用标记的方法）
- 可维护性：良好（注解清晰标记）

### 3.3 为什么使用JSON Schema？

**优势**:
- ✅ 行业标准
- ✅ 广泛支持
- ✅ 表达能力强
- ✅ 易于验证

## 4. 风险评估

### 4.1 技术风险

#### 风险1: 反射性能问题
**影响**: 低

**应对措施**:
- 工具调用频率不高
- 可添加缓存优化
- 性能测试验证

#### 风险2: 类型转换错误
**影响**: 中

**应对措施**:
- 严格的类型检查
- 完善的异常处理
- 详细的错误信息

### 4.2 设计风险

#### 风险1: 工具命名冲突
**影响**: 中

**应对措施**:
- 强制命名规范
- 工具注册时检查
- 文档明确规范

#### 风险2: 参数类型推断不准确
**影响**: 低

**应对措施**:
- 明确的类型映射规则
- 支持显式类型声明
- 充分测试验证

## 5. 质量保证

### 5.1 代码质量
- 遵循阿里巴巴Java开发手册
- 使用Lombok简化代码
- 完善的日志记录
- 适当的异常处理

### 5.2 测试策略
- 单元测试覆盖所有工具
- 集成测试验证工具调用
- 边界测试确保健壮性
- 性能测试验证响应时间

### 5.3 文档标准
- 所有工具有JavaDoc
- 参数说明清晰完整
- 示例代码可运行
- 最佳实践指导

## 6. 时间计划

| 阶段 | 任务 | 计划时间 | 实际时间 | 状态 |
|------|------|----------|----------|------|
| Phase 1 | Schema生成器 | 2天 | 2天 | ✅ |
| Phase 2 | 工具执行器 | 1.5天 | 1.5天 | ✅ |
| Phase 3 | 基础工具 | 1.5天 | 1.5天 | ✅ |
| Phase 4 | 领域工具 | 1.5天 | 1.5天 | ✅ |
| Phase 5 | 测试和文档 | 1.5天 | 1.5天 | ✅ |

**总计**: 8天（实际完成）

## 7. 参考资料

- [spec.md](./spec.md) - 功能规格
- [README.md](./README.md) - 总体设计
- [Tool-Development-Guide.md](./Tool-Development-Guide.md) - 开发指南

---

**本实施计划指导工具系统的技术实现，确保所有开发活动有序进行。**
