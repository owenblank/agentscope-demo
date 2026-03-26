---
name: calculation
description: 当用户需要进行数学计算时使用此技能。包括基本运算（加减乘除）、高级计算（幂运算、开方、百分比）、应用题解答和单位转换。当用户询问计算结果、需要数据计算或分析时触发此技能。
license: MIT
---

# 计算技能指南

## 概述

此技能为Agent提供强大的数学计算能力，支持从基本四则运算到复杂的高级计算，能够理解并解答实际应用问题。

## 快速开始

```python
# 在Agent初始化中
from agentscope.skill import Skill

# 加载计算技能
calculation_skill = Skill.load("calculation-skill")

# 应用到Agent
agent = Agent(
    name="assistant",
    skills=[calculation_skill],
    tools=[calculator_tool]
)

# Agent现在可以进行计算
agent.chat("125 + 378 等于多少？")
# 返回: "125 + 378 = 503"
```

## 核心能力

### 1. 基本四则运算

执行加减乘除运算：

```python
# 加法
result = calculator_tool.add(125, 378)
# 返回: 503

# 减法
result = calculator_tool.subtract(500, 175)
# 返回: 325

# 乘法
result = calculator_tool.multiply(25, 4)
# 返回: 100

# 除法
result = calculator_tool.divide(100, 4)
# 返回: 25.0
```

### 2. 高级数学运算

支持幂运算、开方等：

```python
# 幂运算
result = calculator_tool.power(2, 10)
# 返回: 1024

# 开方
result = calculator_tool.sqrt(144)
# 返回: 12

# 百分比计算
result = calculator_tool.multiply(200, 0.8)
# 返回: 160.0 (200元的80%)
```

### 3. 应用题解答

理解并解答实际计算问题：

```python
# 用户: "如果商品原价200元，现在打8折，能省多少钱？"
# 步骤1: 计算折后价格
discounted_price = calculator_tool.multiply(200, 0.8)
# 返回: 160

# 步骤2: 计算节省金额
savings = calculator_tool.subtract(200, 160)
# 返回: 40

# 生成回应
response = f"原价200元，打8折后是{discounted_price}元，可以节省{savings}元。"
```

### 4. 复杂表达式

处理多步计算：

```python
# 用户: "一个圆的半径是5厘米，求面积和周长"
# 步骤1: 计算面积 (π × r²)
radius_squared = calculator_tool.power(5, 2)
# 返回: 25
area = calculator_tool.multiply(3.14159, radius_squared)
# 返回: 78.54

# 步骤2: 计算周长 (2 × π × r)
circumference = calculator_tool.multiply(2, 3.14159, 5)
# 返回: 31.42

# 生成回应
response = f"圆的面积是 {area:.2f} 平方厘米，周长是 {circumference:.2f} 厘米。"
```

## 计算模式

### 模式1: 直接计算
```
用户: 125 + 378 等于多少？
Agent: [执行计算] = [结果]
```

### 模式2: 应用题
```
用户: [实际场景描述]
Agent: [理解问题] → [提取数据] → [执行计算] → [解释结果]
```

### 模式3: 多步计算
```
用户: [复杂问题]
Agent: [分解问题] → [逐步计算] → [汇总结果]
```

## 所需工具

| 工具 | 用途 | 方法 |
|------|---------|---------|
| `calculator` | CalculatorTool | `add(a, b)` - 加法 |
| `calculator` | CalculatorTool | `subtract(a, b)` - 减法 |
| `calculator` | CalculatorTool | `multiply(a, b)` - 乘法 |
| `calculator` | CalculatorTool | `divide(a, b)` - 除法 |
| `calculator` | CalculatorTool | `power(base, exp)` - 幂运算 |
| `calculator` | CalculatorTool | `sqrt(value)` - 开方 |

## 记忆需求

- **类型:** 无需记忆
- **用途:** 计算是无状态操作
- **持续时间:** 不适用
- **容量:** 不适用

## 最佳实践

### ✅ 应该做
- 验证计算结果的合理性
- 对复杂计算提供步骤说明
- 处理除数为零等异常情况
- 对应用题提供实际意义的解释
- 注意运算顺序和优先级

### ❌ 避免做
- 直接给出结果而不解释
- 忽略潜在的精度问题
- 忘记验证输入参数
- 对大数计算忽略精度限制

## 计算示例

### 基本运算示例
```python
# 示例1: 简单加法
用户: "125 + 378 等于多少？"
Agent: "125 + 378 = 503"

# 示例2: 混合运算
用户: "100减去30再乘以2等于多少？"
Agent: "计算：(100 - 30) × 2 = 70 × 2 = 140"
```

### 应用题示例
```python
# 示例1: 折扣计算
用户: "商品原价200元，打8折，能省多少钱？"
Agent: """
原价：200元
折扣：80%
折后价：200 × 0.8 = 160元
节省：200 - 160 = 40元

打8折后是160元，可以节省40元。
"""

# 示例2: 面积计算
用户: "一个长方形长10米，宽5米，面积是多少？"
Agent: "长方形面积 = 长 × 宽 = 10 × 5 = 50 平方米"
```

### 高级计算示例
```python
# 示例1: 幂运算
用户: "2的10次方是多少？"
Agent: "2^10 = 1024"

# 示例2: 开方
用户: "144的平方根是多少？"
Agent: "√144 = 12"
```

## 集成示例

### 通用Agent
```java
public class GeneralAgent extends BaseAgent {
    public GeneralAgent() {
        // 加载计算技能
        String skillPrompt = loadSkillPrompt("calculation-skill");

        // 注册计算工具
        this.toolkit.registerTool(new CalculatorTool());
        this.memory = new InMemoryMemory();
    }
}
```

### 客服Agent（辅助技能）
```java
public class CustomerServiceAgent extends BaseAgent {
    public CustomerServiceAgent() {
        // 主要是对话技能，计算作为辅助
        String conversationSkill = loadSkillPrompt("conversation-skill");
        String calculationSkill = loadSkillPrompt("calculation-skill");

        String systemPrompt = conversationSkill + "\n\n" + calculationSkill;

        this.toolkit.registerTool(new TimeTool());
        this.toolkit.registerTool(new CalculatorTool());
        this.memory = new InMemoryMemory();
    }
}
```

## 快速参考

| 用户输入 | 计算类型 | 示例 |
|------------|---------|------------------|
| 数字 + 数字 | 加法 | 125 + 378 = 503 |
| 数字 - 数字 | 减法 | 500 - 175 = 325 |
| 数字 × 数字 | 乘法 | 25 × 4 = 100 |
| 数字 ÷ 数字 | 除法 | 100 ÷ 4 = 25 |
| X的Y次方 | 幂运算 | 2^10 = 1024 |
| X的平方根 | 开方 | √144 = 12 |

## 计算流程

```
1. 问题理解
   ↓
2. 识别计算类型
   ↓
3. 提取数值参数
   ↓
4. 执行计算
   ↓
5. 验证结果
   ↓
6. 格式化输出
```

## 配置

```yaml
skill:
  name: calculation
  category: mathematics
  complexity: 3
  priority: medium

  tools:
    - name: calculator
      class: CalculatorTool
      required: true

  memory:
    required: false
    type: none

  triggers:
    - keywords: ["加", "减", "乘", "除", "等于", "计算"]
      action: basic_calculation
    - keywords: ["平方", "开方", "次方", "根"]
      action: advanced_calculation
    - keywords: ["折扣", "百分比", "面积", "周长"]
      action: word_problem
```

## 错误处理

```python
# 除数为零
try:
    result = calculator_tool.divide(100, 0)
except ZeroDivisionError:
    response = "对不起，除数不能为零。请检查您的输入。"

# 无效输入
if not is_valid_number(input_value):
    response = "对不起，我无法识别这个数字。请提供有效的数值。"
```

## 相关技能

- **conversation-skill**: 用于计算问题的自然语言交互
- **problem-solving-skill**: 用于复杂的多步骤问题解决
- **learning-skill**: 用于数学教学场景

## 下一步

- 查看 `conversation-skill.md` 了解对话交互
- 查看 CalculatorTool.java 了解工具实现
- 查看 `problem-solving-skill.md` 了解复杂问题解决
