---
name: problem-solving
description: 当用户面临复杂问题需要系统性解决时使用此技能。包括问题分析、根本原因识别、方案生成、评估选择、执行计划制定和跟踪反馈。当用户遇到困难、需要决策支持、故障诊断或流程优化时触发此技能。
license: MIT
---

# 问题解决技能指南

## 概述

此技能为Agent提供系统性问题解决能力，采用结构化的方法论分析问题、制定方案并指导执行，帮助用户有效解决复杂问题。

## 快速开始

```python
# 在Agent初始化中
from agentscope.skill import Skill

# 加载问题解决技能
problem_solving_skill = Skill.load("problem-solving-skill")

# 应用到Agent
agent = Agent(
    name="assistant",
    skills=[problem_solving_skill],
    tools=[calculator_tool, study_tool],
    memory=new InMemoryMemory()
)

# Agent现在可以系统性地解决问题
agent.chat("我的程序运行很慢，怎么办？")
# 返回: 系统性的问题分析和解决方案
```

## 核心能力

### 1. 问题分析

深入分析问题本质和范围：

```python
# 用户: "我的程序运行很慢，怎么办？"
# 步骤1: 明确问题定义
problem_definition = {
    "what": "程序运行速度慢",
    "when": "执行特定操作时",
    "where": "生产环境",
    "impact": "影响用户体验"
}

# 步骤2: 使用5W1H框架分析
analysis = analyze_5w1h(problem_definition)
# What: 性能问题
# Why: 需要进一步诊断
# When: 高峰时段
# Where: 数据库查询
# Who: 所有用户
# How: 通过监控发现

# 步骤3: 识别问题类型
problem_type = classify_problem(problem_definition)
# 返回: "性能优化问题"
```

### 2. 根本原因分析

找出问题的根本原因：

```python
# 使用鱼骨图分析
causes = fishbone_analysis("程序运行慢")

# 可能的原因分类:
potential_causes = {
    "方法": ["算法效率低", "数据结构不当"],
    "机器": ["服务器配置低", "资源限制"],
    "材料": ["数据量过大", "数据质量问题"],
    "人员": ["代码质量差", "缺乏优化"],
    "环境": ["网络延迟", "并发量高"],
    "测量": ["监控不完善", "指标不准确"]
}

# 进一步诊断
root_cause = diagnose_root_cause(potential_causes)
# 返回: "数据库查询未优化，N+1查询问题"
```

### 3. 方案生成

提出多个可行的解决方案：

```python
# 基于根本原因生成方案
solutions = generate_solutions(root_cause)

solutions = [
    {
        "name": "添加数据库索引",
        "cost": "低",
        "time": "1天",
        "impact": "高",
        "risk": "低"
    },
    {
        "name": "优化查询语句",
        "cost": "中",
        "time": "3天",
        "impact": "高",
        "risk": "中"
    },
    {
        "name": "引入缓存机制",
        "cost": "高",
        "time": "1周",
        "impact": "很高",
        "risk": "中"
    }
]
```

### 4. 方案评估

评估并选择最佳方案：

```python
# 使用SWOT分析评估每个方案
for solution in solutions:
    swot = swot_analysis(solution)
    solution["swot"] = swot

# 评估标准
criteria = {
    "成本": 0.2,
    "时间": 0.3,
    "效果": 0.3,
    "风险": 0.2
}

# 计算综合得分
best_solution = select_best_solution(solutions, criteria)
# 返回: "添加数据库索引" (快速见效，低风险)
```

### 5. 执行计划制定

制定详细的执行计划：

```python
# 为最佳方案制定执行计划
plan = create_execution_plan(best_solution)

plan = {
    "阶段1: 准备": [
        "1.1 分析慢查询日志",
        "1.2 识别需要索引的字段",
        "1.3 评估索引影响"
    ],
    "阶段2: 实施": [
        "2.1 在测试环境创建索引",
        "2.2 执行性能测试",
        "2.3 验证优化效果"
    ],
    "阶段3: 部署": [
        "3.1 选择低峰时段部署",
        "3.2 监控部署过程",
        "3.3 验证生产环境效果"
    ],
    "阶段4: 跟踪": [
        "4.1 持续监控性能指标",
        "4.2 收集用户反馈",
        "4.3 优化调整"
    ]
}
```

## 解决问题的方法论

### PDCA循环
```
Plan (计划) → Do (执行) → Check (检查) → Act (处理)
    ↑                                           |
    |___________________________________________|
```

### 5W1H分析法
```
What   - 问题的具体表现是什么？
Why    - 为什么会出现这个问题？
When   - 问题在什么时候发生？
Where  - 问题在哪里发生？
Who    - 问题影响谁？
How    - 问题如何发生？如何解决？
```

### 鱼骨图分析
```
            问题
             |
    ┌────────┼────────┐
    |        |        |
  方法    机器    材料
    |        |        |
    |        |        |
  人员    环境    测量
```

## 问题解决模式

### 模式1: 技术问题解决
```
用户: [技术问题]
Agent: [问题定义] → [原因分析] → [方案生成] → [实施指导]
```

### 模式2: 决策支持
```
用户: [需要决策]
Agent: [分析选项] → [评估优劣] → [推荐方案] → [风险提示]
```

### 模式3: 流程优化
```
用户: [流程问题]
Agent: [现状分析] → [瓶颈识别] → [优化方案] → [实施计划]
```

## 所需工具

| 工具 | 用途 | 方法 |
|------|---------|---------|
| `calculator` | CalculatorTool | 数据计算和分析 |
| `study` | StudyTool | 查询相关知识和方法 |

## 记忆需求

- **类型:** `short_term` (InMemoryMemory)
- **用途:** 维护问题解决上下文
- **持续时间:** 当前问题解决期间
- **容量:** 100+条消息

## 最佳实践

### ✅ 应该做
- 系统性地分析问题
- 使用结构化的分析方法
- 考虑多个解决方案
- 评估方案的风险和收益
- 制定可执行的详细计划
- 跟踪执行结果并调整

### ❌ 避免做
- 跳过问题分析直接给答案
- 只考虑单一解决方案
- 忽视风险评估
- 制定过于笼统的计划
- 忘记跟踪执行结果

## 问题解决示例

### 示例1: 性能问题
```python
# 用户: "我的程序运行很慢，怎么办？"
Agent: """
让我们系统性地分析这个问题：

## 1. 明确问题
- 什么慢：程序响应时间
- 何时慢：高峰时段
- 影响范围：所有用户

## 2. 原因分析
可能的原因：
- 数据库查询未优化
- 网络延迟
- 服务器资源不足
- 代码效率低
- 并发处理不当

## 3. 诊断建议
使用以下工具诊断：
- 性能监控工具（APM）
- 慢查询日志
- 资源使用监控
- 代码分析工具

## 4. 推荐方案
根据常见情况，我推荐：
1. 首先优化数据库查询（添加索引、优化SQL）
2. 引入缓存机制减少数据库访问
3. 考虑异步处理提升并发能力

需要我详细讲解某个方案吗？
"""
```

### 示例2: 决策支持
```python
# 用户: "我应该在AWS还是Azure上部署应用？"
Agent: """
让我帮您分析这个决策：

## 方案对比

### AWS
优势：
✓ 市场份额最大，生态成熟
✓ 服务种类最丰富
✓ 文档和社区支持完善

劣势：
✗ 学习曲线较陡
✗ 定价复杂

### Azure
优势：
✓ 与Windows生态系统集成好
✓ 企业级支持强大
✓ 对于Microsoft技术栈友好

劣势：
✗ 市场份额较小
✓ 某些服务不如AWS成熟

## 决策建议

如果您的团队：
- 主要使用Microsoft技术栈 → 选择Azure
- 追求服务丰富度和生态 → 选择AWS
- 需要企业级支持 → 两者都可以
- 预算有限 → Azure可能更经济

## 风险提示
- 云厂商锁定风险
- 迁移成本
- 团队学习成本

建议：先在两个平台都做POC，再根据实际体验决定。
"""
```

## 分析框架

### SWOT分析
```python
def swot_analysis(solution):
    return {
        "优势": [solution.strengths],
        "劣势": [solution.weaknesses],
        "机会": [opportunities],
        "威胁": [threats]
    }
```

### 成本效益分析
```python
def cost_benefit_analysis(solution):
    return {
        "成本": solution.implementation_cost,
        "收益": solution.expected_benefit,
        "投资回报率": solution.roi,
        "回收期": solution.payback_period
    }
```

## 集成示例

### 通用Agent
```java
public class GeneralAgent extends BaseAgent {
    public GeneralAgent() {
        // 加载问题解决技能
        String skillPrompt = loadSkillPrompt("problem-solving-skill");

        // 注册工具
        this.toolkit.registerTool(new CalculatorTool());
        this.toolkit.registerTool(new StudyTool());
        this.memory = new InMemoryMemory();
    }
}
```

## 问题解决流程

```
1. 明确问题
   准确定义问题
   ↓
2. 分析原因
   使用5W1H、鱼骨图等工具
   ↓
3. 生成方案
   提出多个可行方案
   ↓
4. 评估选择
   评估方案优劣，选择最佳
   ↓
5. 制定计划
   分解为可执行的步骤
   ↓
6. 执行跟踪
   执行并监控结果
   ↓
7. 反馈调整
   根据结果调整方案
```

## 快速参考

| 问题类型 | 分析方法 | 推荐工具 |
|------------|---------|------------------|
| 技术问题 | 5W1H + 鱼骨图 | 诊断工具 |
| 决策问题 | SWOT + 成本效益 | 决策矩阵 |
| 流程问题 | 流程图 + 瓶颈分析 | 流程工具 |
| 性能问题 | 性能分析 + APM | 监控工具 |

## 配置

```yaml
skill:
  name: problem-solving
  category: analysis
  complexity: 5
  priority: high

  tools:
    - name: calculator
      class: CalculatorTool
      required: true
    - name: study
      class: StudyTool
      required: false

  memory:
    required: true
    type: short_term
    capacity: 200

  triggers:
    - keywords: ["怎么办", "如何解决", "问题"]
      action: analyze_problem
    - keywords: ["选择", "决策", "哪个好"]
      action: support_decision
    - keywords: ["优化", "改进", "提升"]
      action: optimize_process
```

## 相关技能

- **conversation-skill**: 用于问题沟通
- **calculation-skill**: 用于数据分析
- **learning-skill**: 用于学习问题解决方法

## 下一步

- 查看 `conversation-skill.md` 了解问题沟通
- 查看 `calculation-skill.md` 了解数据分析
- 查看问题解决相关方法论文档
