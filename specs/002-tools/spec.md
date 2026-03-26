# 工具系统功能规格

## 文档信息
- **文档编号**: SDD-002-SPEC
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已实现

## 1. 概述

### 1.1 背景
工具系统是ReAct Agent的核心组成部分，使AI Agent能够执行实际操作和获取外部信息。通过工具调用，Agent可以从单纯的对话系统转变为可以执行任务的智能助手。

### 1.2 目标
构建一个统一、灵活、易用的工具系统，包括：
- 简单的工具定义机制（注解驱动）
- 自动工具Schema生成
- 统一的工具执行接口
- 完善的错误处理
- 丰富的内置工具集

### 1.3 范围
本规格说明涵盖：
- 工具定义和注册机制
- 工具Schema生成规范
- 工具执行和结果处理
- 基础工具集（时间、计算器、天气）
- 领域工具集（客服、学习）

## 2. 功能需求

### 2.1 核心功能

#### FR-1: 工具定义机制
**描述**: 提供简单直观的工具定义方式

**需求细节**:
- 使用@AgentTool注解标记工具方法
- 使用@ToolParam注解描述参数
- 支持基本数据类型
- 支持复杂对象类型
- 自动生成工具描述

**验收标准**:
- ✅ 注解定义清晰易用
- ✅ 支持所有Java基本类型
- ✅ 参数描述自动生成
- ✅ 工具命名规范统一

#### FR-2: Schema自动生成
**描述**: 自动从工具方法生成符合规范的Schema

**需求细节**:
- 自动扫描@AgentTool注解
- 推断参数类型
- 生成参数描述
- 转换为AgentScope格式
- 支持工具查找

**验收标准**:
- ✅ Schema生成准确
- ✅ 类型推断正确
- ✅ 格式符合规范
- ✅ 工具查找高效

#### FR-3: 工具执行引擎
**描述**: 提供统一的工具执行接口

**需求细节**:
- 支持单个工具执行
- 支持批量工具执行
- 自动参数类型转换
- 统一结果格式化
- 完善异常处理

**验收标准**:
- ✅ 执行结果正确
- ✅ 类型转换准确
- ✅ 异常不影响Agent
- ✅ 结果格式统一

#### FR-4: 基础工具集
**描述**: 提供常用的基础工具

**需求细节**:
- TimeTool: 时间相关功能
- CalculatorTool: 数学计算功能
- WeatherTool: 天气查询功能

**验收标准**:
- ✅ 所有工具功能完整
- ✅ 参数验证完善
- ✅ 错误处理到位
- ✅ 日志记录适当

#### FR-5: 领域工具集
**描述**: 提供特定领域的专用工具

**需求细节**:
- CustomerServiceTool: 客服领域工具
- StudyTool: 教育学习工具

**验收标准**:
- ✅ 工具功能完整
- ✅ 业务逻辑正确
- ✅ 模拟数据合理

### 2.2 扩展功能

#### EF-1: 工具缓存
**描述**: 缓存工具执行结果

**需求细节**:
- 基于参数的缓存键
- 可配置的缓存时间
- 缓存失效策略

#### EF-2: 工具监控
**描述**: 监控工具调用情况

**需求细节**:
- 记录调用次数
- 记录执行时间
- 记录错误率

### 2.3 约束条件

#### 性能约束
- 工具执行时间 < 500ms
- Schema生成时间 < 100ms
- 工具查找时间 < 10ms

#### 兼容性约束
- 支持Java 17+
- 支持AgentScope 1.0.9+
- 符合OpenAI Function Calling规范

## 3. 非功能需求

### 3.1 易用性要求
- 工具定义简单直观
- 注解使用清晰
- 示例代码完整
- 文档详细准确

### 3.2 可扩展性要求
- 易于添加新工具
- 支持自定义类型转换
- 支持自定义结果格式化

### 3.3 可靠性要求
- 工具执行异常不影响Agent
- 参数验证完善
- 错误信息清晰

## 4. 用户故事

### US-1: 开发者定义新工具
**作为**一名开发者
**我想要**使用注解定义工具
**以便**快速扩展Agent能力

**验收标准**:
- 使用@AgentTool注解
- 参数描述清晰
- Schema自动生成

### US-2: Agent调用工具
**作为**一个Agent
**我想要**调用工具获取信息
**以便**更好地回应用户

**验收标准**:
- 工具调用成功
- 结果返回正确
- 异常得到处理

### US-3: 系统管理工具
**作为**系统
**我想要**管理工具生命周期
**以便**优化资源使用

**验收标准**:
- 工具注册简单
- 工具查找高效
- 工具执行安全

## 5. 工具定义规范

### 5.1 注解规范

#### @AgentTool注解
```java
@AgentTool(
    name = "tool_name",           // 工具名称（snake_case）
    description = "工具描述"       // 工具功能说明
)
public ReturnType toolMethod(
    @ToolParam(description = "参数说明")
    ParamType paramName
) {
    // 工具实现
}
```

#### 命名规范
- **工具名称**: snake_case（如get_current_time）
- **方法名称**: camelCase（如getCurrentTime）
- **参数名称**: camelCase（如timeZone）

### 5.2 参数类型支持

#### 基本类型
| Java类型 | Schema类型 | 说明 |
|---------|-----------|------|
| String | string | 字符串 |
| int/Integer | number | 整数 |
| long/Long | number | 长整数 |
| double/Double | number | 浮点数 |
| float/Float | number | 浮点数 |
| boolean/Boolean | boolean | 布尔值 |

#### 复杂类型
| Java类型 | Schema类型 | 说明 |
|---------|-----------|------|
| 数组 | array | 数组 |
| List | array | 列表 |
| Set | array | 集合 |
| Map | object | 对象 |
| 自定义类 | object | 对象 |

### 5.3 工具特性

#### 无状态性
- 工具应该是无状态的
- 便于并发调用
- 避免副作用

#### 幂等性
- 相同输入产生相同输出
- 可安全重试
- 便于缓存

#### 错误处理
- 验证输入参数
- 捕获所有异常
- 返回友好错误信息

## 6. 工具Schema规范

### 6.1 Schema结构

```json
{
  "type": "function",
  "function": {
    "name": "tool_name",
    "description": "工具描述",
    "parameters": {
      "type": "object",
      "properties": {
        "param1": {
          "type": "string",
          "description": "参数1说明"
        },
        "param2": {
          "type": "number",
          "description": "参数2说明"
        }
      },
      "required": ["param1"]
    }
  }
}
```

### 6.2 字段说明

#### name（必需）
- 工具的唯一标识
- 使用snake_case命名
- 简洁且描述性强

#### description（必需）
- 清晰描述工具功能
- 说明工具用途
- 限制在200字符内

#### parameters（必需）
- JSON Schema格式
- 定义所有参数
- 标注必需参数

## 7. 基础工具规格

### 7.1 TimeTool（时间工具）

#### 功能列表
1. **getCurrentTime**: 获取当前时间
   - 参数: timeZone（时区ID）, format（时间格式）
   - 返回: 格式化的时间字符串

2. **getCurrentDate**: 获取当前日期
   - 参数: 无
   - 返回: 当前日期字符串

3. **getCurrentTimestamp**: 获取时间戳
   - 参数: 无
   - 返回: Unix时间戳（毫秒）

4. **getTimezoneInfo**: 获取时区信息
   - 参数: 无
   - 返回: 系统时区信息

### 7.2 CalculatorTool（计算器工具）

#### 功能列表
1. **add**: 加法运算
   - 参数: a（加数）, b（加数）
   - 返回: a + b

2. **subtract**: 减法运算
   - 参数: a（被减数）, b（减数）
   - 返回: a - b

3. **multiply**: 乘法运算
   - 参数: a（乘数）, b（乘数）
   - 返回: a × b

4. **divide**: 除法运算
   - 参数: a（被除数）, b（除数）
   - 返回: a ÷ b
   - 异常: 除数为0时抛出异常

5. **power**: 幂运算
   - 参数: base（底数）, exponent（指数）
   - 返回: base^exponent

6. **sqrt**: 平方根
   - 参数: a（数值）
   - 返回: √a
   - 异常: 负数时抛出异常

### 7.3 WeatherTool（天气工具）

#### 功能列表
1. **getWeather**: 查询天气
   - 参数: city（城市名）, days（天数1-7）
   - 返回: 天气预报信息

2. **getTemperature**: 获取温度
   - 参数: city（城市名）
   - 返回: 当前温度

3. **getAirQuality**: 获取空气质量
   - 参数: city（城市名）
   - 返回: 空气质量指数

4. **getWeatherAlert**: 获取天气预警
   - 参数: city（城市名）
   - 返回: 天气预警信息

## 8. 领域工具规格

### 8.1 CustomerServiceTool（客服工具）

#### 功能列表
1. **queryOrder**: 订单查询
   - 参数: orderId（订单号）
   - 返回: 订单详细信息

2. **queryProduct**: 产品查询
   - 参数: productId（产品ID）
   - 返回: 产品详细信息

3. **queryLogistics**: 物流查询
   - 参数: orderId（订单号）
   - 返回: 物流跟踪信息

4. **queryReturnPolicy**: 退换货政策
   - 参数: productType（产品类型）
   - 返回: 退换货政策说明

5. **createSupportTicket**: 创建售后工单
   - 参数: orderId（订单号）, issueType（问题类型）, description（问题描述）
   - 返回: 工单信息

### 8.2 StudyTool（学习工具）

#### 功能列表
1. **queryKnowledge**: 知识点查询
   - 参数: topic（知识主题）
   - 返回: 知识点讲解

2. **getStudySuggestion**: 学习建议
   - 参数: subject（学科）, level（难度级别）
   - 返回: 学习建议

3. **generateExercise**: 生成练习题
   - 参数: subject（学科）, topic（主题）, count（题目数量）
   - 返回: 练习题列表

4. **checkAnswer**: 检查答案
   - 参数: question（问题）, answer（答案）
   - 返回: 答案检查结果

5. **recordProgress**: 记录学习进度
   - 参数: sessionId（会话ID）, subject（学科）, topic（主题）, mastery（掌握程度）
   - 返回: 进度记录信息

6. **getLearningResources**: 获取学习资源
   - 参数: subject（学科）
   - 返回: 学习资源列表

## 9. 验收标准

### 9.1 功能验收
- [x] 所有工具可正常调用
- [x] Schema生成准确
- [x] 参数验证完善
- [x] 错误处理到位

### 9.2 性能验收
- [x] 工具执行时间符合要求
- [x] Schema生成时间符合要求
- [x] 无内存泄漏

### 9.3 文档验收
- [x] 工具开发指南完整
- [x] API文档准确
- [x] 示例代码可运行

## 10. 参考资料

- [README.md](./README.md) - 工具系统总体设计
- [Tool-Development-Guide.md](./Tool-Development-Guide.md) - 工具开发指南
- [spec.md](../001-react-framework/spec.md) - ReAct框架功能规格

---

**本规格说明是工具系统开发的源头文档，所有工具的设计和实现都应基于此文档展开。**
