# 工具系统数据模型

## 文档信息
- **文档编号**: SDD-002-DATA
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

本文档详细描述工具系统中使用的所有数据模型，包括Schema模型、执行模型和各种工具的数据结构。

## 2. 核心数据模型

### 2.1 ToolSchema（工具Schema）

#### 描述
表示工具的完整Schema定义，包含工具的所有元数据。

#### 数据结构
```java
public static class ToolSchema {
    private final String name;                             // 工具名称
    private final String description;                      // 工具描述
    private final Map<String, ToolParameter> parameters;   // 参数列表
    private final Object toolInstance;                     // 工具实例
    private final Method method;                           // 工具方法

    public ToolSchema(
        String name,
        String description,
        Map<String, ToolParameter> parameters,
        Object toolInstance,
        Method method
    ) {
        this.name = name;
        this.description = description;
        this.parameters = parameters;
        this.toolInstance = toolInstance;
        this.method = method;
    }

    // Getter方法
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Map<String, ToolParameter> getParameters() { return parameters; }
    public Object getToolInstance() { return toolInstance; }
    public Method getMethod() { return method; }
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| name | String | 工具名称，使用snake_case | "get_current_time" |
| description | String | 工具功能描述 | "获取当前时间" |
| parameters | Map<String, ToolParameter> | 参数列表，key为参数名 | {"timeZone": ToolParameter} |
| toolInstance | Object | 工具类的实例 | TimeTool实例 |
| method | Method | 工具方法的反射对象 | getCurrentTime方法 |

#### 命名规范
- **工具名称**: snake_case（如get_current_time）
- **描述**: 简洁明了，说明工具用途
- **长度**: 名称< 50字符，描述< 200字符

### 2.2 ToolParameter（工具参数）

#### 描述
表示工具的单个参数定义。

#### 数据结构
```java
public static class ToolParameter {
    private final String type;         // 参数类型
    private final String description;  // 参数描述
    private final boolean required;    // 是否必需

    public ToolParameter(
        String type,
        String description
    ) {
        this.type = type;
        this.description = description;
        this.required = true;  // 默认必需
    }

    // Getter方法
    public String getType() { return type; }
    public String getDescription() { return description; }
    public boolean isRequired() { return required; }
}
```

#### 类型映射

| Java类型 | Schema类型 | 示例值 |
|---------|-----------|--------|
| String | string | "Hello" |
| int/Integer | number | 42 |
| long/Long | number | 1234567890 |
| double/Double | number | 3.14 |
| float/Float | number | 2.5 |
| boolean/Boolean | boolean | true |
| 数组 | array | [1, 2, 3] |
| List | array | ["a", "b"] |
| Set | array | ["x", "y"] |
| Map | object | {"key": "value"} |
| 自定义类 | object | {"field": "value"} |

### 2.3 ToolExecutionResult（工具执行结果）

#### 描述
表示工具执行的返回结果。

#### 数据结构
```java
public static class ToolExecutionResult {
    private final boolean success;    // 执行是否成功
    private final String result;      // 执行结果
    private final String error;       // 错误信息
    private final String toolName;    // 工具名称

    private ToolExecutionResult(
        boolean success,
        String result,
        String error,
        String toolName
    ) {
        this.success = success;
        this.result = result;
        this.error = error;
        this.toolName = toolName;
    }

    // 工厂方法
    public static ToolExecutionResult success(String result, String toolName) {
        return new ToolExecutionResult(true, result, null, toolName);
    }

    public static ToolExecutionResult error(String error, String toolName) {
        return new ToolExecutionResult(false, null, error, toolName);
    }

    // Getter方法
    public boolean isSuccess() { return success; }
    public String getResult() { return result; }
    public String getError() { return error; }
    public String getToolName() { return toolName; }
}
```

#### 结果格式

**成功结果**:
```json
{
  "success": true,
  "result": "当前时间: 2026-03-19 10:30:00",
  "toolName": "get_current_time"
}
```

**失败结果**:
```json
{
  "success": false,
  "error": "时区ID不正确",
  "toolName": "get_current_time"
}
```

## 3. 基础工具数据模型

### 3.1 TimeTool数据模型

#### 输入参数

**getCurrentTime**:
```java
{
  "timeZone": "Asia/Shanghai",  // 可选，默认系统时区
  "format": "yyyy-MM-dd HH:mm:ss"  // 可选，默认格式
}
```

**getCurrentDate**:
```java
{
  // 无参数
}
```

**getCurrentTimestamp**:
```java
{
  // 无参数
}
```

**getTimezoneInfo**:
```java
{
  // 无参数
}
```

#### 输出格式

**getCurrentTime输出**:
```json
{
  "result": "当前时间: 2026-03-19 10:30:00 (时区: Asia/Shanghai)"
}
```

**getCurrentDate输出**:
```json
{
  "result": "当前日期: 2026-03-19"
}
```

**getCurrentTimestamp输出**:
```json
{
  "result": "当前时间戳: 1710820200000"
}
```

**getTimezoneInfo输出**:
```json
{
  "result": "系统时区: Asia/Shanghai (UTC+8)"
}
```

### 3.2 CalculatorTool数据模型

#### 输入参数

**add**:
```java
{
  "a": 2.0,  // 第一个加数
  "b": 3.0   // 第二个加数
}
```

**subtract**:
```java
{
  "a": 5.0,  // 被减数
  "b": 2.0   // 减数
}
```

**multiply**:
```java
{
  "a": 3.0,  // 乘数
  "b": 4.0   // 乘数
}
```

**divide**:
```java
{
  "a": 10.0,  // 被除数
  "b": 2.0    // 除数
}
```

**power**:
```java
{
  "base": 2.0,      // 底数
  "exponent": 3.0   // 指数
}
```

**sqrt**:
```java
{
  "a": 16.0  // 数值
}
```

#### 输出格式

**所有运算输出**:
```json
{
  "result": 8.0
}
```

**异常输出**:
```json
{
  "error": "除数不能为零"
}
```

### 3.3 WeatherTool数据模型

#### 输入参数

**getWeather**:
```java
{
  "city": "北京",     // 城市名称
  "days": 3          // 查询天数，1-7
}
```

**getTemperature**:
```java
{
  "city": "上海"     // 城市名称
}
```

**getAirQuality**:
```java
{
  "city": "广州"     // 城市名称
}
```

**getWeatherAlert**:
```java
{
  "city": "深圳"     // 城市名称
}
```

#### 输出格式

**getWeather输出**:
```json
{
  "result": "北京未来3天天气：今天晴，5-15度；明天多云，6-16度；后天阴，7-17度"
}
```

**getTemperature输出**:
```json
{
  "result": "上海当前温度：12度"
}
```

**getAirQuality输出**:
```json
{
  "result": "广州空气质量指数：75（良）"
}
```

**getWeatherAlert输出**:
```json
{
  "result": "深圳当前无天气预警"
}
```

## 4. 领域工具数据模型

### 4.1 CustomerServiceTool数据模型

#### 数据实体

**Order（订单）**:
```java
public class Order {
    private String id;               // 订单号
    private String productName;      // 产品名称
    private double amount;           // 订单金额
    private String status;           // 订单状态
    private Date createTime;         // 创建时间

    // Getter和Setter
}
```

**Product（产品）**:
```java
public class Product {
    private String id;               // 产品ID
    private String name;             // 产品名称
    private String category;         // 产品类别
    private double price;            // 产品价格
    private String description;      // 产品描述

    // Getter和Setter
}
```

**Logistics（物流）**:
```java
public class Logistics {
    private String orderId;          // 订单号
    private String carrier;          // 承运商
    private String trackingNumber;   // 运单号
    private List<String> history;    // 物流历史

    // Getter和Setter
}
```

#### 工具输入输出

**queryOrder**:
```java
// 输入
{
  "orderId": "ORD-2024-001"
}

// 输出
{
  "result": "订单号: ORD-2024-001, 产品: 无线耳机, 金额: 299.00, 状态: 已发货"
}
```

**queryProduct**:
```java
// 输入
{
  "productId": "PROD-001"
}

// 输出
{
  "result": "产品ID: PROD-001, 名称: 无线耳机, 类别: 电子产品, 价格: 299.00元"
}
```

**queryLogistics**:
```java
// 输入
{
  "orderId": "ORD-2024-001"
}

// 输出
{
  "result": "订单ORD-2024-001物流信息：承运商：顺丰速运，运单号：SF1234567890，当前状态：运输中"
}
```

**queryReturnPolicy**:
```java
// 输入
{
  "productType": "电子产品"
}

// 输出
{
  "result": "电子产品退换货政策：7天无理由退货，15天质量问题换货"
}
```

**createSupportTicket**:
```java
// 输入
{
  "orderId": "ORD-2024-001",
  "issueType": "质量问题",
  "description": "产品无法正常充电"
}

// 输出
{
  "result": "售后工单已创建：工单号TKT-2024-001，我们会尽快处理您的问题"
}
```

### 4.2 StudyTool数据模型

#### 数据实体

**Knowledge（知识点）**:
```java
public class Knowledge {
    private String topic;            // 知识主题
    private String content;          // 知识内容
    private String difficulty;       // 难度级别
    private List<String> examples;   // 示例

    // Getter和Setter
}
```

**Exercise（练习题）**:
```java
public class Exercise {
    private String id;               // 题目ID
    private String question;         // 题目内容
    private String type;             // 题目类型
    private String answer;           // 参考答案

    // Getter和Setter
}
```

**Progress（学习进度）**:
```java
public class Progress {
    private String sessionId;        // 会话ID
    private String subject;          // 学科
    private String topic;            // 主题
    private int mastery;             // 掌握程度（0-100）
    private Date updateTime;         // 更新时间

    // Getter和Setter
}
```

#### 工具输入输出

**queryKnowledge**:
```java
// 输入
{
  "topic": "二次函数"
}

// 输出
{
  "result": "二次函数是形如y=ax²+bx+c的函数，其中a≠0。图像是抛物线..."
}
```

**getStudySuggestion**:
```java
// 输入
{
  "subject": "数学",
  "level": "初级"
}

// 输出
{
  "result": "数学初级学习建议：1. 掌握基本概念；2. 多做练习题；3. 及时复习"
}
```

**generateExercise**:
```java
// 输入
{
  "subject": "数学",
  "topic": "二次函数",
  "count": 3
}

// 输出
{
  "result": "为您生成3道二次函数练习题：\n1. ...\n2. ...\n3. ..."
}
```

**checkAnswer**:
```java
// 输入
{
  "question": "2+2等于几？",
  "answer": "4"
}

// 输出
{
  "result": "答案正确！2+2=4"
}
```

**recordProgress**:
```java
// 输入
{
  "sessionId": "session-123",
  "subject": "数学",
  "topic": "二次函数",
  "mastery": 80
}

// 输出
{
  "result": "学习进度已记录：数学-二次函数，掌握程度：80%"
}
```

**getLearningResources**:
```java
// 输入
{
  "subject": "数学"
}

// 输出
{
  "result": "数学学习资源：\n1. 教材：《高中数学》\n2. 视频：XXX网课\n3. 练习：XXX题库"
}
```

## 5. JSON Schema格式

### 5.1 完整Schema示例

**get_current_time工具Schema**:
```json
{
  "type": "function",
  "function": {
    "name": "get_current_time",
    "description": "获取当前时间",
    "parameters": {
      "type": "object",
      "properties": {
        "timeZone": {
          "type": "string",
          "description": "时区ID，如Asia/Shanghai"
        },
        "format": {
          "type": "string",
          "description": "时间格式，如yyyy-MM-dd HH:mm:ss"
        }
      },
      "required": []
    }
  }
}
```

**add工具Schema**:
```json
{
  "type": "function",
  "function": {
    "name": "add",
    "description": "加法运算",
    "parameters": {
      "type": "object",
      "properties": {
        "a": {
          "type": "number",
          "description": "第一个加数"
        },
        "b": {
          "type": "number",
          "description": "第二个加数"
        }
      },
      "required": ["a", "b"]
    }
  }
}
```

### 5.2 Schema验证规则

#### 必需字段
- **type**: 必须是"function"
- **function.name**: 工具名称（snake_case）
- **function.description**: 工具描述
- **function.parameters**: 参数定义（JSON Schema）

#### 参数规则
- **properties**: 所有参数的定义
- **required**: 必需参数列表
- **type**: 参数类型（string/number/boolean/array/object）

## 6. 数据流图

### 6.1 工具调用流程

```
用户请求
  ↓
LLM决策（需要调用工具）
  ↓
提取工具调用信息
  ├─ 工具名称
  └─ 参数列表
  ↓
查找工具Schema
  ↓
准备参数（类型转换）
  ↓
反射调用工具方法
  ↓
获取执行结果
  ↓
格式化返回
  ↓
添加到对话历史
```

### 6.2 Schema生成流程

```
工具对象
  ↓
扫描@AgentTool注解
  ↓
提取方法信息
  ├─ 方法名 → 工具名称
  ├─ 注解描述 → 工具描述
  └─ 参数信息 → 参数列表
  ↓
推断参数类型
  ├─ String → "string"
  ├─ Number → "number"
  ├─ Boolean → "boolean"
  └─ 其他 → "object"
  ↓
构建ToolSchema对象
  ↓
转换为AgentScope格式
  ↓
JSON序列化
```

## 7. 数据验证

### 7.1 参数验证

#### 类型验证
```java
public static void validateParameter(
    String paramName,
    Object value,
    Class<?> expectedType
) {
    if (value == null) {
        throw new IllegalArgumentException(paramName + "不能为空");
    }

    if (!expectedType.isInstance(value)) {
        throw new IllegalArgumentException(
            paramName + "类型错误，期望: " + expectedType.getSimpleName()
        );
    }
}
```

#### 范围验证
```java
public static void validateRange(
    String paramName,
    Number value,
    Number min,
    Number max
) {
    if (value.doubleValue() < min.doubleValue() ||
        value.doubleValue() > max.doubleValue()) {
        throw new IllegalArgumentException(
            paramName + "超出范围，必须在" + min + "到" + max + "之间"
        );
    }
}
```

### 7.2 Schema验证

#### 必需字段检查
```java
public static void validateSchema(ToolSchema schema) {
    if (schema.getName() == null || schema.getName().trim().isEmpty()) {
        throw new IllegalStateException("工具名称不能为空");
    }

    if (schema.getDescription() == null ||
        schema.getDescription().trim().isEmpty()) {
        throw new IllegalStateException("工具描述不能为空");
    }

    if (schema.getMethod() == null) {
        throw new IllegalStateException("工具方法不能为空");
    }
}
```

## 8. 参考资料

- [spec.md](./spec.md) - 功能规格
- [plan.md](./plan.md) - 实施计划
- [README.md](./README.md) - 总体设计

---

**本文档详细描述了工具系统的所有数据模型，是开发和维护的重要参考资料。**
