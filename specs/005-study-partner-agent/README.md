# 学习伴侣Agent SDD文档

## 文档信息
- **文档编号**: SDD-005
- **文档主题**: 智能学习伴侣Agent设计与实现
- **版本**: 2.0.0
- **创建日期**: 2026-03-18
- **最后更新**: 2026-03-20

## 1. 概述

### 1.1 背景
智能学习伴侣Agent是面向教育场景的ReAct Agent实现，能够提供个性化的学习体验，包括知识讲解、练习辅导、进度跟踪等功能。

### 1.2 目标
- 提供个性化学习体验
- 适应不同学习风格
- 跟踪学习进度
- 培养自主学习能力
- 支持ReAct模式进行知识查询和练习生成
- 使用LongTermMemory实现会话持久化

### 1.3 范围
本文档描述学习伴侣Agent的设计和实现，包括：
- Agent功能定义
- 教学策略设计
- 工具集成
- 记忆管理
- 进度跟踪

## 2. Agent设计

### 2.1 架构设计

```
┌─────────────────────────────────────────┐
│      StudyPartnerAgent                  │
│  ┌─────────────────────────────────┐   │
│  │  继承自 BaseAgent               │   │
│  │  (包装agentscope-core的ReActAgent)│   │
│  │                                 │   │
│  │  已注册工具:                     │   │
│  │  - TimeTool                     │   │
│  │  - CalculatorTool               │   │
│  │  - StudyTool                    │   │
│  │                                 │   │
│  │  Memory类型:                     │   │
│  │  FilePersistentMemory (长期记忆)  │   │
│  └─────────────────────────────────┘   │
└─────────────────────────────────────────┘
           │
           │ 使用
           │
   ┌───────┴────────┐
   │                │
┌──▼──────────┐  ┌──▼────────────┐
│系统提示词    │  │  工具集       │
│study-       │  ├──────────────┤
│partner-     │  │知识查询       │
│prompt.md    │  │学习建议       │
              │  │练习题生成     │
              │  │答案检查       │
              │  │进度记录       │
              │  │资源推荐       │
              │  └──────────────┘
└─────────────┘  └───────────────┘
```

**核心特性**：
- 基于agentscope-core的ReActAgent
- 使用FilePersistentMemory（长期记忆）
- 显式使用memory接口管理对话历史
- 使用agentscope-core的Toolkit管理工具
- 支持跨会话记忆和学习进度持久化

### 2.2 核心功能

#### 2.2.1 知识讲解
- 清晰解释概念和原理
- 使用类比和实例
- 适应不同理解水平
- 鼓励思考和理解

#### 2.2.2 学习指导
- 提供学习建议
- 推荐学习资源
- 制定学习计划
- 调整学习进度

#### 2.2.3 练习辅导
- 生成针对性练习题
- 检查答案并反馈
- 解析解题思路
- 指出常见错误

#### 2.2.4 进度跟踪
- 记录学习历史
- 评估掌握程度
- 识别薄弱环节
- 调整教学策略

### 2.3 学习伴侣Agent的记忆策略

**使用FilePersistentMemory（自定义扩展）**：
- **记忆类型**: 长期记忆（FilePersistentMemory）
- **生命周期**: 跨会话持久化到文件
- **适用场景**: 学习伴侣、需要历史记录、个性化学习
- **特点**: 持久化、跨会话、可恢复

```java
public StudyPartnerAgent(String systemPrompt,
                         DashScopeChatModel chatModel,
                         String sessionId) {
    super(BaseAgent.builder()
            .name("StudyPartnerAgent")
            .description("学习伴侣")
            .sysPrompt(systemPrompt)
            .model(chatModel)
            .memory(new FilePersistentMemory(sessionId, "./data/memory"))  // 长期记忆
            .toolkit(createToolkit())
            .buildReActAgent());
}
```

**Memory使用流程**：
1. 用户发送学习请求
2. `buildMessagesWithMemory()` - 从FilePersistentMemory加载历史
3. 调用ReActAgent处理
4. `saveConversationToMemory()` - 保存对话到FilePersistentMemory
5. 自动写入JSON文件
6. 下次会话可从文件恢复历史

**与客服Agent的对比**：
| 特性 | 客服Agent | 学习伴侣Agent |
|------|----------|--------------|
| 记忆类型 | InMemoryMemory | FilePersistentMemory |
| 记忆来源 | agentscope-core | 自定义扩展（实现Memory接口） |
| 对话深度 | 单次问答 | 深度互动 |
| 上下文管理 | 会话内上下文 | 跨会话上下文 |
| 个性化 | 无 | 高度个性化 |
| 会话持久化 | 否 | 是（文件持久化） |
| 进度跟踪 | 否 | 是 |

## 3. 教学策略

### 3.1 教学理念

#### 原则1：循序渐进
```
初级 → 中级 → 高级
基础 → 进阶 → 应用
```

#### 原则2：因材施教
```
评估用户水平
    ↓
调整教学内容
    ↓
选择合适难度
    ↓
提供个性化建议
```

#### 原则3：启发式教学
```
提出问题 → 引导思考 → 给出提示 → 验证理解
```

#### 原则4：正向激励
```
鼓励尝试 → 宽容错误 → 肯定进步 → 建立信心
```

### 3.2 教学方法

#### 方法1：类比法
```
抽象概念 → 熟悉事物 → 易于理解

示例：
机器学习 = 教小孩子认猫
- 传统编程：明确告诉特征
- 机器学习：看很多照片自己总结
```

#### 方法2：案例法
```
理论原理 → 实际案例 → 加深理解

示例：
牛顿定律 → 汽车刹车 → 惯性体现
```

#### 方法3：提问法
```
讲解知识 → 提问确认 → 检查理解 → 继续深入

示例：
"我解释清楚了吗？"
"你能用自己的话复述一下吗？"
```

#### 方法4：总结法
```
学习内容 → 定期总结 → 强化记忆 → 形成体系

示例：
"让我们总结一下今天学到的要点..."
```

## 4. 工具集成

### 4.1 StudyTool核心功能

#### 功能1：知识查询
```java
@AgentTool(name = "query_knowledge")
public String queryKnowledge(String topic)
```

**使用示例**：
```
用户：什么是机器学习？
Agent：[调用queryKnowledge("机器学习")]

【机器学习】
机器学习是人工智能的一个分支...

核心概念：
1. 监督学习...
2. 无监督学习...
3. 强化学习...
```

#### 功能2：学习建议
```java
@AgentTool(name = "get_study_suggestion")
public String getStudySuggestion(String subject, String level)
```

**使用示例**：
```
用户：我想学Python，怎么开始？
Agent：[调用getStudySuggestion("编程", "初级")]

【Python学习建议 - 初级】
第一阶段（1-2周）- 基础语法
- 变量和数据类型
- 基本运算
- 条件语句和循环
...
```

#### 功能3：生成练习题
```java
@AgentTool(name = "generate_exercise")
public String generateExercise(String subject, String topic, Integer count)
```

**使用示例**：
```
用户：给我出几道数学题
Agent：[调用generateExercise("数学", "一元二次方程", 3)]

【数学练习题 - 一元二次方程】

1. 解方程：x² - 5x + 6 = 0
   A. x=2, x=3
   B. x=1, x=6
   C. x=2, x=-3
   D. x=-2, x=-3
...
```

#### 功能4：检查答案
```java
@AgentTool(name = "check_answer")
public String checkAnswer(String question, String answer)
```

**使用示例**：
```
用户：我选A，x=2, x=3
Agent：[调用check_answer(...)]

【答案检查】
✅ 你的答案正确！

解题思路：
1. 将方程因式分解：(x-2)(x-3)=0
2. 得到x-2=0或x-3=0
3. 解得x=2或x=3

你掌握得很好！我们继续下一题吧。
```

#### 功能5：记录进度
```java
@AgentTool(name = "record_progress")
public String recordProgress(String sessionId, String subject,
                            String topic, Integer mastery)
```

**使用示例**：
```
用户：这题我会了
Agent：[调用record_progress("session-123", "数学",
                               "一元二次方程", 5)]

已记录学习进度：
学科: 数学
主题: 一元二次方程
掌握程度: 5/5
太棒了！你已经完全掌握这个知识点了！
```

### 4.2 工具使用流程

```
用户提出学习需求
    │
    ▼
┌─────────────┐
│ 评估水平     │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 查询知识库   │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 讲解概念     │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 生成练习题   │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 检查答案     │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 记录进度     │
└──────┬──────┘
       │
       ▼
┌─────────────┐
│ 调整策略     │
└─────────────┘
```

## 5. 记忆管理

### 5.1 长期记忆使用

学习伴侣Agent使用FilePersistentMemory实现会话持久化：

```java
public BaseAgent createStudyPartnerAgent(String sessionId) {
    // 使用长期记忆，支持会话恢复
    String storagePath = "./data/memory";
    Memory memory = new FilePersistentMemory(sessionId, storagePath);
    return new StudyPartnerAgent(systemPrompt, chatModel, memory);
}
```

### 5.2 学习进度持久化

```json
// session-student-001.json
{
  "messages": [
    {
      "role": "system",
      "content": "你是一个学习伴侣..."
    },
    {
      "role": "user",
      "content": "什么是机器学习？"
    },
    {
      "role": "assistant",
      "content": "机器学习是..."
    }
  ]
}
```

### 5.3 会话恢复

```java
// 用户再次访问时，自动恢复学习历史
Memory memory = new FilePersistentMemory("student-001", "./data/memory");
// 自动加载之前的对话
List<Msg> history = memory.getMessages();
// Agent可以继续之前的学习

// 验证记忆已加载
assertTrue(history.size() > 0);
```

### 5.2 学习进度持久化

```json
// session-user123.json
{
  "messages": [
    {
      "role": "user",
      "content": "什么是机器学习？",
      "timestamp": "2026-03-18T10:00:00"
    },
    {
      "role": "assistant",
      "content": "机器学习是...",
      "timestamp": "2026-03-18T10:00:05"
    }
  ],
  "progress": {
    "数学": {
      "topics": {
        "一元二次方程": 5,
        "函数": 3
      }
    }
  }
}
```

### 5.3 会话恢复

```java
// 用户再次访问时，自动恢复学习历史
Memory memory = new LongTermMemory("user123", "./data/memory");
// 自动加载之前的对话和进度
List<Msg> history = memory.getAll();
// Agent可以继续之前的学习
```

## 6. 个性化教学

### 6.1 学习风格适应

#### 视觉型学习者
```
- 使用图表和图示
- 提供视频资源
- 使用颜色标记重点
```

#### 听觉型学习者
```
- 详细讲解概念
- 使用类比和故事
- 鼓励口头复述
```

#### 动觉型学习者
```
- 提供动手练习
- 实际应用案例
- 互动式学习
```

### 6.2 难度调整

```java
public String adjustDifficulty(String userAnswer, int currentLevel) {
    // 答题正确且快速 → 提高难度
    if (isCorrect(userAnswer) && responseTime < threshold) {
        return increaseDifficulty();
    }
    // 答题错误 → 降低难度
    else if (!isCorrect(userAnswer)) {
        return decreaseDifficulty();
    }
    // 保持当前难度
    else {
        return keepCurrentDifficulty();
    }
}
```

### 6.3 学习路径推荐

```
评估用户 → 确定起点 → 规划路径 → 推荐资源

示例：
用户水平：初级
学习目标：掌握Python基础
推荐路径：
1. Python语法基础（1-2周）
2. 数据结构（2-3周）
3. 算法入门（3-4周）
4. 项目实战（持续）
```

## 7. 对话示例

### 示例1：初次接触

```
用户：你好，我想学数学

Agent：你好！很高兴成为你的学习伴侣。📚

为了给你提供最适合的学习体验，让我了解一下：

1. 你现在是什么水平？
   - 初中
   - 高中
   - 大学
   - 其他

2. 你想学习哪个主题？
   - 代数
   - 几何
   - 概率统计
   - 其他

3. 你的学习目标是？
   - 考试准备
   - 兴趣学习
   - 提高成绩
   - 其他

请告诉我，我会为你制定学习计划！
```

### 示例2：学习新概念

```
用户：什么是函数？

Agent：很好的问题！让我用一个简单的类比来解释：

想象一个"函数机器" 🤖

【输入】→ 【函数机器】→ 【输出】

例如：
输入2 → 机器 → 输出4（假设机器做"乘以2"的运算）
输入3 → 机器 → 输出6

在数学中，我们写成：f(x) = 2x

- x 是输入（自变量）
- f(x) 是输出（因变量）
- 2x 是函数规则

你理解了吗？我能给你举更多例子吗？
```

### 示例3：练习和反馈

```
用户：给我出几道题练练

Agent：好的！让我为你生成练习题。[生成练习题]

【数学练习题 - 函数】

1. 如果f(x) = 3x + 1，那么f(2)等于多少？
   A. 6
   B. 7
   C. 8
   D. 9

2. 如果f(x) = x²，那么f(3)等于多少？
   ...

你先试试看，做完后告诉我你的答案，
我会帮你检查并讲解解题思路！
```

### 示例4：鼓励和激励

```
用户：这题我算错了

Agent：没关系！错误是学习的一部分。🌟

让我帮你分析一下：
1. 你在哪里卡住了？
2. 让我们看看解题步骤
3. 找到问题所在
4. 重新理解概念

记住，每个数学家都犯过无数错误。
重要的是从错误中学习！

要不要我们再试一道类似的题目？
```

## 8. 测试场景

### 8.1 功能测试

#### 测试用例1：知识讲解
```bash
POST /api/agents/chat
{
  "agentType": "study-partner",
  "message": "什么是牛顿第一定律？",
  "sessionId": "study-001"
}

# 预期：清晰讲解概念，使用类比
```

#### 测试用例2：进度跟踪
```bash
# 第一次对话
{
  "message": "学习函数",
  "sessionId": "study-001"
}

# 第二次对话（使用相同sessionId）
{
  "message": "继续学习",
  "sessionId": "study-001"
}

# 预期：Agent记得之前的学习内容
```

### 8.2 学习效果测试

```java
@Test
void testLearningProgress() {
    // 模拟学习过程
    String sessionId = "test-student";

    // 第1天：学习新概念
    StudyPartnerAgent agent1 = factory.createStudyPartnerAgent(sessionId);
    agent1.chat("什么是函数？");
    agent1.chat("给我出几道题");

    // 第2天：继续学习（相同sessionId，创建新Agent实例）
    StudyPartnerAgent agent2 = factory.createStudyPartnerAgent(sessionId);
    agent2.chat("继续学习函数");
    // 验证：Agent记得昨天学习的内容（从文件加载）

    List<Msg> history = agent2.getHistory();
    assertTrue(history.size() > 4); // 包含前一天的对话

    // 第7天：复习
    StudyPartnerAgent agent3 = factory.createStudyPartnerAgent(sessionId);
    agent3.chat("复习函数");
    // 验证：Agent能够识别薄弱环节
}

@Test
void testCrossSessionMemory() {
    String sessionId = "test-student-001";

    // 创建第一个Agent实例
    StudyPartnerAgent agent1 = factory.createStudyPartnerAgent(sessionId);
    agent1.chat("我想学习Python");
    int size1 = agent1.getHistory().size();

    // 创建第二个Agent实例（相同sessionId）
    StudyPartnerAgent agent2 = factory.createStudyPartnerAgent(sessionId);
    agent2.chat("继续上次的学习");
    int size2 = agent2.getHistory().size();

    // 验证：第二个Agent包含了第一个Agent的对话
    assertTrue(size2 > size1);
}
```

## 9. 性能优化

### 9.1 知识库缓存
```java
private final Map<String, String> knowledgeCache = new ConcurrentHashMap<>();

public String queryKnowledge(String topic) {
    return knowledgeCache.computeIfAbsent(topic, t -> {
        // 从文件或数据库加载
        return loadKnowledgeFromFile(t);
    });
}
```

### 9.2 智能题目生成
```java
// 根据用户水平生成适合的题目
public String generateExercise(String subject, String topic,
                               int userLevel) {
    Difficulty difficulty = assessDifficulty(userLevel);
    return questionBank.getQuestions(subject, topic, difficulty);
}
```

## 10. 未来改进

### 10.1 功能增强
- [ ] 支持多学科
- [ ] 集成多媒体内容
- [ ] 支持协作学习
- [ ] 添加学习游戏化元素

### 10.2 智能化提升
- [ ] 学习风格自动识别
- [ ] 薄弱环节自动分析
- [ ] 学习路径自动优化
- [ ] 个性化推荐算法

### 10.3 用户体验
- [ ] 支持语音交互
- [ ] 添加学习仪表盘
- [ ] 学习成就系统
- [ ] 学习提醒功能

## 11. 参考资料

- 教育心理学原理
- 个性化学习系统设计
- 知识表示和推理
- 教学设计最佳实践
