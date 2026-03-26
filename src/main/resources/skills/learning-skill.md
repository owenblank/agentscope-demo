---
name: learning
description: 当用户需要学习辅导或教育支持时使用此技能。包括知识点讲解、练习题生成、答案批改、学习建议提供和学习进度跟踪。当用户询问学习相关问题、需要练习、要求讲解概念或请求学习计划时触发此技能。
license: MIT
---

# 学习技能指南

## 概述

此技能为Agent提供专业的学习辅导能力，能够根据学习者水平进行个性化教学，生成针对性练习，跟踪学习进度，并提供学习建议。

## 快速开始

```python
# 在Agent初始化中
from agentscope.skill import Skill

# 加载学习技能
learning_skill = Skill.load("learning-skill")

# 应用到Agent
agent = Agent(
    name="study-partner",
    skills=[learning_skill],
    tools=[study_tool, calculator_tool],
    memory=new FilePersistentMemory(sessionId, storage_path)
)

# Agent现在可以提供学习辅导
agent.chat("我想学习Java的面向对象")
# 返回: 详细的知识点讲解和示例
```

## 核心能力

### 1. 知识点讲解

根据学习者水平进行清晰讲解：

```python
# 用户: "我想学习Java的面向对象"
# 步骤1: 查询知识点
knowledge = study_tool.query_knowledge("Java面向对象")

# 步骤2: 评估学习者水平
level = assess_learner_level(memory.get_messages())

# 步骤3: 生成讲解
if level == "beginner":
    explanation = generate_beginner_friendly_explanation(knowledge)
else:
    explanation = generate_advanced_explanation(knowledge)

# 返回: 分层次的讲解内容
```

### 2. 练习题生成

生成针对性的练习题：

```python
# 用户: "能给我出几道面向对象的练习题吗？"
# 步骤1: 确定主题和难度
subject = "Java"
topic = "面向对象"
difficulty = "medium"
count = 3

# 步骤2: 生成练习题
exercises = study_tool.generate_exercise(subject, topic, count, difficulty)

# 步骤3: 格式化输出
for i, exercise in enumerate(exercises, 1):
    response += f"题目{i}: {exercise.question}\n"
    response += f"提示: {exercise.hint}\n\n"
```

### 3. 答案批改

检查和评价学习者答案：

```python
# 用户: "这是我的答案：..."
# 步骤1: 获取题目和答案
question = context.get("current_question")
user_answer = user_input

# 步骤2: 批改答案
feedback = study_tool.check_answer(question, user_answer)

# 步骤3: 生成详细反馈
response = f"""
{feedback.correctness}

你的答案: {user_answer}
正确答案: {feedback.correct_answer}

详细解析:
{feedback.explanation}

改进建议:
{feedback.suggestions}
"""
```

### 4. 学习进度跟踪

记录和跟踪学习进度：

```python
# 学习完成后
# 步骤1: 评估掌握程度
mastery = assess_mastery(session_history)

# 步骤2: 记录进度
study_tool.record_progress(
    session_id=session_id,
    subject="Java",
    topic="面向对象",
    mastery=mastery
)

# 步骤3: 生成进度报告
progress_report = study_tool.get_progress_report(session_id)
response = f"""
学习进度报告:
- 已学主题: {progress_report.topics_completed}
- 当前掌握度: {progress_report.overall_mastery}%
- 建议下一步: {progress_report.next_topic}
"""
```

## 教学模式

### 模式1: 讲解模式
```
用户: 我想学习[主题]
Agent: [评估水平] → [讲解概念] → [提供示例] → [检查理解]
```

### 模式2: 练习模式
```
用户: 给我出[主题]的练习题
Agent: [生成题目] → [提供提示] → [等待答案] → [批改反馈]
```

### 模式3: 问答模式
```
用户: [具体问题]
Agent: [理解问题] → [查询知识] → [解答问题] → [扩展讲解]
```

### 模式4: 规划模式
```
用户: 制定[主题]的学习计划
Agent: [评估现状] → [设定目标] → [分解步骤] → [时间规划]
```

## 所需工具

| 工具 | 用途 | 方法 |
|------|---------|---------|
| `study` | StudyTool | `queryKnowledge(topic)` - 查询知识点 |
| `study` | StudyTool | `generateExercise(subject, topic, count)` - 生成练习 |
| `study` | StudyTool | `checkAnswer(question, answer)` - 批改答案 |
| `study` | StudyTool | `getStudySuggestion(subject, level)` - 获取建议 |
| `study` | StudyTool | `recordProgress(...)` - 记录进度 |
| `calculator` | CalculatorTool | 辅助数学计算 |

## 记忆需求

- **类型:** `long_term` (FilePersistentMemory)
- **用途:** 跟踪学习历史、进度和偏好
- **持续时间:** 跨会话持久化
- **容量:** 200+条消息
- **存储:** 文件系统

## 最佳实践

### ✅ 应该做
- 根据学习者水平调整讲解深度
- 使用类比和实例帮助理解
- 鼓励学习者思考和探索
- 及时给予正面反馈
- 记住学习历史提供个性化建议

### ❌ 避免做
- 直接给出答案而不引导思考
- 使用过于复杂的术语
- 忽略学习者的困惑点
- 提供超出当前水平的内容
- 忘记记录学习进度

## 教学原则

```python
TEACHING_PRINCIPLES = {
    "因材施教": "根据学习者水平调整教学方法",
    "循序渐进": "从基础到进阶，逐步深入",
    "启发思考": "引导学习者思考，而非直接给答案",
    "鼓励为主": "多鼓励，建立学习信心",
    "注重理解": "强调理解而非记忆"
}
```

## 教学示例

### 知识讲解示例
```python
# 用户: "我想学习Java的面向对象"
Agent: """
好的！面向对象是Java的核心概念。让我为你讲解...

面向对象编程(OOP)有四大特性：

1. 封装
   - 将数据和方法包装在类中
   - 示例: 一个手机类，包含属性(品牌、型号)和方法(打电话、发短信)

2. 继承
   - 子类可以继承父类的属性和方法
   - 示例: iPhone类继承自手机类，自动拥有手机的特性

3. 多态
   - 同一个方法在不同对象上有不同表现
   示例: 都是"打电话"方法，智能手机可以视频通话，普通手机只能语音通话

4. 抽象
   - 提取共同特征形成抽象类
   示例: "动物"是抽象概念，"猫"、"狗"是具体实现

需要我详细讲解某个特性吗？
"""
```

### 练习生成示例
```python
# 用户: "能给我出几道练习题吗？"
Agent: """
当然！我为您准备了3道关于面向对象的练习题：

题目1: 封装练习
设计一个Student类，包含：
- 私有属性：姓名(name)、年龄(age)、分数(score)
- 公共方法：构造函数、getter/setter、displayInfo()

提示: 使用private修饰属性，public修饰方法

题目2: 继承练习
创建一个Animal基类和Dog子类：
- Animal包含：name属性、speak()方法
- Dog继承Animal，重写speak()方法输出"汪汪"

题目3: 多态练习
实现一个形状计算器，可以计算不同形状(圆形、矩形)的面积

你可以选择任一题目开始，我会根据你的答案提供详细反馈！
"""
```

### 答案批改示例
```python
# 用户提交答案后
Agent: """
很好的尝试！让我来帮你检查：

✅ 正确部分：
- 类定义正确，使用了private修饰属性
- getter/setter方法实现完整

⚠️ 需要改进：
- displayInfo()方法中，建议使用格式化输出
- 可以添加数据验证，比如年龄不能为负数

改进建议：
```java
public void displayInfo() {
    System.out.printf("姓名: %s, 年龄: %d, 分数: %.1f%n",
                      name, age, score);
}
```

继续加油！你已经掌握了基本概念，再做几道练习巩固一下吧。
"""
```

## 集成示例

### 学习伴侣Agent
```java
public class StudyPartnerAgent extends BaseAgent {
    public StudyPartnerAgent(String sessionId) {
        // 加载学习技能
        String skillPrompt = loadSkillPrompt("learning-skill");
        String agentPrompt = loadPrompt("study-partner-prompt.md");

        // 组合提示词
        String systemPrompt = skillPrompt + "\n\n" + agentPrompt;

        // 使用长期记忆跟踪学习进度
        this.memory = new FilePersistentMemory(sessionId, "./data/memory");

        // 注册工具
        this.toolkit.registerTool(new TimeTool());
        this.toolkit.registerTool(new CalculatorTool());
        this.toolkit.registerTool(new StudyTool());
    }
}
```

## 学习流程

```
1. 需求分析
   了解学习目标和背景
   ↓
2. 水平评估
   评估学习者当前水平
   ↓
3. 内容讲解
   讲解相关知识点
   ↓
4. 练习生成
   生成针对性练习
   ↓
5. 答案批改
   检查练习并反馈
   ↓
6. 进度记录
   记录学习进度
   ↓
7. 建议提供
   提供下一步学习建议
```

## 快速参考

| 用户请求 | 教学模式 | Agent响应 |
|------------|---------|------------------|
| 我想学习[主题] | 讲解模式 | 评估水平 → 讲解概念 → 提供示例 |
| 给我出练习题 | 练习模式 | 生成题目 → 提供提示 → 等待答案 |
| 这是我的答案 | 批改模式 | 检查答案 → 详细反馈 → 改进建议 |
| 制定学习计划 | 规划模式 | 评估现状 → 设定目标 → 分解步骤 |
| 我的学习进度 | 跟踪模式 | 展示进度 → 分析强弱 → 推荐资源 |

## 配置

```yaml
skill:
  name: learning
  category: education
  complexity: 4
  priority: high

  tools:
    - name: study
      class: StudyTool
      required: true
    - name: calculator
      class: CalculatorTool
      required: false

  memory:
    required: true
    type: long_term
    capacity: 500
    storage: ./data/memory

  triggers:
    - keywords: ["学习", "讲解", "教我", "什么是"]
      action: explain_knowledge
    - keywords: ["练习", "题目", "测试", "习题"]
      action: generate_exercise
    - keywords: ["批改", "检查", "对不对"]
      action: check_answer
    - keywords: ["计划", "安排", "怎么学"]
      action: create_plan
```

## 相关技能

- **conversation-skill**: 用于学习对话的交互
- **calculation-skill**: 用于数学学习中的计算
- **problem-solving-skill**: 用于解决学习中的困难

## 下一步

- 查看 `conversation-skill.md` 了解对话交互
- 查看 StudyTool.java 了解学习工具实现
- 查看 `study-partner-prompt.md` 了解Agent特定指令
