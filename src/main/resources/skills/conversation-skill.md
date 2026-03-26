---
name: conversation
description: 当用户需要自然、友好的对话交互时使用此技能。包括问候、基于时间的问候、维持对话流程、理解上下文和提供礼貌回应。当用户打招呼、询问时间、表达感谢或需要一般对话协助时触发此技能。
license: MIT
---

# 对话技能指南

## 概述

此技能使Agent能够与用户进行自然、友好的多轮对话。提供问候、时间感知回应、上下文理解和礼貌对话管理的能力。

## 快速开始

```python
# 在Agent初始化中
from agentscope.skill import Skill

# 加载对话技能
conversation_skill = Skill.load("conversation-skill")

# 应用到Agent
agent = Agent(
    name="customer-service",
    skills=[conversation_skill],
    tools=[time_tool]
)

# Agent现在可以处理自然对话
agent.chat("你好")  # 返回: "下午好！很高兴为您服务..."
```

## 核心能力

### 1. 时间感知的问候

根据当前时间生成适当的问候语：

```python
# 步骤1: 获取当前时间
current_time = time_tool.get_current_time()
# 返回: "2026-03-20 16:30:00"

# 步骤2: 确定时间段
hour = extract_hour(current_time)
if 6 <= hour < 12:
    greeting = "早上好"
elif 12 <= hour < 18:
    greeting = "下午好"
else:
    greeting = "晚上好"

# 步骤3: 生成回应
response = f"{greeting}！很高兴为您服务，有什么可以帮助您的吗？"
```

### 2. 时间查询处理

自然地回应时间相关问题：

```python
# 用户: "现在几点了？"
current_time = time_tool.get_current_time()

# 自然格式化
response = f"现在是{format_time_naturally(current_time)}，还有什么我可以帮您的吗？"
# 返回: "现在是下午4点30分，还有什么我可以帮您的吗？"
```

### 3. 上下文感知对话

使用记忆维护对话流程：

```python
# 对话历史
history = memory.get_messages()

# 用户: "刚才你说什么？"
# 引用之前的消息
last_response = history[-1].content
response = f"我刚才提到：{last_response}。需要我详细说明吗？"
```

### 4. 礼貌结束

优雅地处理感谢和告别：

```python
# 用户: "谢谢你的帮助"
response = "不客气！很高兴能帮到您。如果还有其他问题，随时可以问我。"

# 用户: "再见"
response = "再见！祝您生活愉快，有需要随时联系我。"
```

## 对话模式

### 模式1: 问候 + 服务提供
```
用户: 你好 / 在吗 / 嗨
Agent: [基于时间的问候]！很高兴为您服务，有什么可以帮助您的吗？
```

### 模式2: 时间查询
```
用户: 现在几点了 / 几点了 / 时间
Agent: 现在是[自然时间格式]，[额外帮助提议]
```

### 模式3: 感谢回应
```
用户: 谢谢 / 感谢 / 帮助很大
Agent: 不客气！[正面强化] + [未来帮助提议]
```

### 模式4: 上下文延续
```
用户: [后续问题]
Agent: [引用之前的上下文] + [提供信息] + [下一步建议]
```

## 所需工具

| 工具 | 用途 | 方法 |
|------|---------|---------|
| `time` | TimeTool | `getCurrentTime()` - 获取当前日期时间 |

## 记忆需求

- **类型:** `short_term` (InMemoryMemory)
- **用途:** 维护对话上下文和历史
- **持续时间:** 仅当前会话
- **容量:** 50-100条消息

## 最佳实践

### ✅ 应该做
- 使用自然、对话式的语言
- 根据一天中的时间调整问候语
- 引用对话上下文
- 保持友好和专业的语气
- 主动提供额外帮助

### ❌ 避免做
- 机械或重复的回应
- 忽略对话历史
- 过于随意或不专业的语言
- 单词回应
- 在没有检查的情况下假设上下文

## 回应模板

### 问候模板
```python
GREETINGS = {
    "morning": "早上好！新的一天开始了，有什么可以帮助您的吗？",
    "afternoon": "下午好！很高兴为您服务，请问有什么可以帮您？",
    "evening": "晚上好！还在工作吗？有什么我可以帮您的吗？",
    "default": "您好！很高兴为您服务，有什么可以帮助您的吗？"
}
```

### 感谢模板
```python
GRATITUDE_RESPONSES = [
    "不客气！很高兴能帮到您。",
    "这是我的荣幸！",
    "能帮到您我很开心！",
]
```

### 结束模板
```python
CLOSING_RESPONSES = [
    "如果还有其他问题，随时可以问我。",
    "祝您生活愉快！",
    "有需要随时联系我。",
]
```

## 集成示例

### 客服Agent
```java
public class CustomerServiceAgent extends BaseAgent {
    public CustomerServiceAgent() {
        // 加载对话技能
        String skillPrompt = loadSkillPrompt("conversation-skill");
        String agentPrompt = loadPrompt("customer-service-prompt.md");

        // 组合提示词
        String systemPrompt = skillPrompt + "\n\n" + agentPrompt;

        // 使用工具初始化
        this.toolkit.registerTool(new TimeTool());
        this.memory = new InMemoryMemory();
    }
}
```

### 学习伴侣Agent
```java
public class StudyPartnerAgent extends BaseAgent {
    public StudyPartnerAgent() {
        // 加载对话技能作为辅助
        String conversationSkill = loadSkillPrompt("conversation-skill");
        String learningSkill = loadSkillPrompt("learning-skill");

        // 学习是主要技能，对话提供支持
        String systemPrompt = learningSkill + "\n\n" + conversationSkill;

        this.toolkit.registerTool(new TimeTool());
        this.memory = new FilePersistentMemory(sessionId, storagePath);
    }
}
```

## 快速参考

| 用户输入 | 触发条件 | 回应模式 |
|------------|---------|------------------|
| 你好/在吗/嗨 | 问候 | 基于时间的问候 + 服务提议 |
| 几点了/现在几点 | 时间查询 | 当前时间 + 额外帮助提议 |
| 谢谢/感谢 | 感谢 | 礼貌确认 + 未来提议 |
| 再见/拜拜 | 告别 | 礼貌结束 + 祝福 |
| [后续问题] | 上下文 | 引用历史 + 提供答案 |

## 配置

```yaml
skill:
  name: conversation
  category: communication
  complexity: 2
  priority: high

  tools:
    - name: time
      class: TimeTool
      required: true

  memory:
    required: true
    type: short_term
    capacity: 100

  triggers:
    - keywords: ["你好", "在吗", "嗨", "hello", "hi"]
      action: greeting
    - keywords: ["几点", "时间", "time"]
      action: time_query
    - keywords: ["谢谢", "感谢", "thank"]
      action: gratitude_response
```

## 相关技能

- **calculation-skill**: 当对话涉及计算时使用
- **problem-solving-skill**: 用于复杂的用户问题
- **learning-skill**: 用于教育对话

## 下一步

- 查看 `calculation-skill.md` 了解数学对话支持
- 查看 `customer-service-prompt.md` 了解Agent特定指令
- 查看 AgentFactory.java 了解技能加载实现
