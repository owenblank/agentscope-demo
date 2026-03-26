---
name: creative-writing
description: 当用户需要创意写作或文本内容创作时使用此技能。包括文案创作、内容生成、文本优化、风格调整和各类文本写作。当用户请求写作帮助、内容创作、文本优化或风格转换时触发此技能。
license: MIT
---

# 创意写作技能指南

## 概述

此技能为Agent提供专业的创意写作能力，能够根据用户需求创作各类文本内容，优化已有文本，调整文本风格，并确保内容质量和一致性。

## 快速开始

```python
# 在Agent初始化中
from agentscope.skill import Skill

# 加载创意写作技能
writing_skill = Skill.load("creative-writing-skill")

# 应用到Agent
agent = Agent(
    name="content-creator",
    skills=[writing_skill]
)

# Agent现在可以进行创意写作
agent.chat("帮我写一个产品宣传文案")
# 返回: 创意的宣传文案内容
```

## 核心能力

### 1. 文本创作

根据需求创作各类文本：

```python
# 用户: "帮我写一个产品宣传文案"
# 步骤1: 了解需求
requirements = {
    "产品": "智能手表",
    "目标受众": "年轻白领",
    "核心特点": ["健康监测", "长续航", "时尚设计"],
    "风格": "活力时尚"
}

# 步骤2: 创作文案
copy = generate_copy(requirements)

# 返回创意文案
"""
【你的健康，时刻关注】

⌚ 智能生活，从手腕开始

✨ 时尚外观，彰显个性品味
💪 全天健康监测，守护你的每一次心跳
🔋 超长续航，一周一充无压力
📱 智能提醒，重要消息不错过

不仅仅是手表，更是你的健康管家
让科技温暖生活

#智能生活 #健康相伴
"""
```

### 2. 内容优化

改善已有文本的质量：

```python
# 用户: "帮我优化这段文字：[原文]"
# 原文分析
original_text = user_input

# 步骤1: 识别问题
issues = analyze_text(original_text)
# 可能的问题:
# - 语法错误
# - 表达不清晰
# - 结构混乱
# - 用词不当

# 步骤2: 优化改进
optimized_text = optimize_text(original_text, issues)

# 步骤3: 提供对比和建议
response = f"""
【原文】
{original_text}

【优化后】
{optimized_text}

【改进点】
{list_improvements(issues)}

【说明】
{explain_changes(original_text, optimized_text)}
"""
```

### 3. 风格调整

调整文本的风格和语气：

```python
# 用户: "把这段文字改成更正式的风格"
# 步骤1: 识别当前风格
current_style = identify_style(text)
# 返回: "随意、口语化"

# 步骤2: 确定目标风格
target_style = "正式、专业"

# 步骤3: 调整风格
adjusted_text = adjust_style(text, current_style, target_style)

# 变化示例
"""
原文: "这个东西挺好用的，你可以试试"
调整后: "该产品性能优异，建议您考虑使用"
"""
```

### 4. 多种写作类型

支持各类文本创作：

```python
# 文案写作
ad_copy = write_ad_copy(product, audience, tone)

# 内容创作
article = write_article(topic, style, length)

# 商务写作
email = write_business_email(purpose, recipient, key_points)

# 创意写作
story = write_creative_story(theme, characters, plot)
```

## 写作类型

### 类型1: 文案写作
```
用途: 广告宣传、营销推广
特点: 简洁有力、吸引注意、促进行动
要素: 标题、正文、号召性用语
```

### 类型2: 内容创作
```
用途: 文章、博客、社交媒体
特点: 有价值、有趣味、有观点
要素: 标题、引言、正文、结论
```

### 类型3: 商务写作
```
用途: 邮件、报告、总结
特点: 专业、清晰、简洁
要素: 目的、背景、内容、行动
```

### 类型4: 创意写作
```
用途: 故事、诗歌、剧本
特点: 富有想象力、情感丰富
要素: 主题、人物、情节、高潮
```

## 写作原则

```python
WRITING_PRINCIPLES = {
    "明确目标": "理解写作目的和受众",
    "结构清晰": "保持文本结构清晰合理",
    "语言优美": "使用准确、生动的语言",
    "风格统一": "保持全文风格一致",
    "简洁有力": "避免冗余，每句话都有价值"
}
```

## 优化维度

### 语法优化
```python
# 修正语法错误
- 主谓不一致 → 主谓一致
- 时态错误 → 正确时态
- 标点错误 → 正确标点
```

### 表达优化
```python
# 改善表达方式
- 用词不当 → 准确用词
- 句式单一 → 丰富句式
- 表达啰嗦 → 简洁表达
```

### 结构优化
```python
# 优化文本结构
- 逻辑混乱 → 清晰逻辑
- 段落不当 → 合理分段
- 过渡生硬 → 自然过渡
```

### 风格优化
```python
# 调整文本风格
- 风格不统一 → 统一风格
- 语气不当 → 适当语气
- 文采不足 → 提升文采
```

## 写作示例

### 示例1: 产品文案
```python
# 用户: "帮我写一个智能手表的产品文案"
Agent: """
好的！我来为您创作一份产品文案。请先告诉我：

1. 主要目标受众是谁？
2. 最突出的3个特点是什么？
3. 希望什么风格？（如：科技感、时尚、亲民）

基于常见需求，我先提供一个示例：

---

⌚ 【智能生活，从手腕开始】

✨ 时尚外观，彰显个性
💪 健康监测，全天守护
🔋 超长续航，无忧使用
📱 智能提醒，不错过重要消息

不仅仅是手表，更是您的健康管家

让科技温暖生活 💙

---

您可以根据实际情况调整，需要我针对特定方面修改吗？
"""
```

### 示例2: 文本优化
```python
# 用户: "帮我优化这段话：这个产品质量很好价格也不贵大家可以买"
Agent: """
【原文】
这个产品质量很好价格也不贵大家可以买

【优化后】
该产品品质优异，价格实惠，值得您考虑购买。

【改进点】
1. "这个" → "该"（更正式）
2. "质量很好" → "品质优异"（更精准）
3. "价格也不贵" → "价格实惠"（更简洁）
4. "可以买" → "值得您考虑购买"（更专业）

【不同风格版本】

**简洁版:**
品质优良，价格实惠，值得拥有。

**活泼版:**
质量棒棒哒，价格超美丽，快来入手吧！

**专业版:**
该产品具备卓越的品质与合理的定价，建议您考虑选购。

需要其他风格或进一步优化吗？
"""
```

### 示例3: 风格调整
```python
# 用户: "把这段话改成更正式的风格：嘿，这个东西挺好用的，你要不要试试？"
Agent: """
【原文】
嘿，这个东西挺好用的，你要不要试试？

【正式风格】
您好，该产品性能优异，建议您考虑体验。

【调整说明】
- "嘿" → "您好"（礼貌称呼）
- "这个东西" → "该产品"（正式指代）
- "挺好用的" → "性能优异"（专业表达）
- "你要不要试试" → "建议您考虑体验"（商务措辞）

【其他可选风格】

**专业风格:**
经测试，该产品表现出色，诚挚推荐您试用。

**营销风格:**
这款产品效果出众，诚邀您体验！

需要更具体的专业领域风格吗（如法律、医学、技术等）？
"""
```

## 所需工具

此技能不需要特定工具，主要依靠Agent的语言生成能力。

## 记忆需求

- **类型:** 无需记忆
- **用途:** 写作通常是独立任务
- **持续时间:** 不适用
- **容量:** 不适用

## 最佳实践

### ✅ 应该做
- 理解写作目的和受众
- 保持结构清晰
- 使用准确、生动的语言
- 保持风格一致性
- 提供多个版本供选择
- 说明修改的原因

### ❌ 避免做
- 脱离上下文创作
- 使用不当的词汇
- 风格混乱不统一
- 忽略目标受众特点
- 直接复制粘贴模板

## 集成示例

### 通用Agent
```java
public class GeneralAgent extends BaseAgent {
    public GeneralAgent() {
        // 加载创意写作技能
        String skillPrompt = loadSkillPrompt("creative-writing-skill");

        // 写作技能不需要特定工具
        this.memory = new InMemoryMemory();
    }
}
```

### 内容创作Agent
```java
public class ContentCreatorAgent extends BaseAgent {
    public ContentCreatorAgent() {
        // 创意写作作为主要技能
        String writingSkill = loadSkillPrompt("creative-writing-skill");
        String conversationSkill = loadSkillPrompt("conversation-skill");

        String systemPrompt = writingSkill + "\n\n" + conversationSkill;

        this.memory = new InMemoryMemory();
    }
}
```

## 写作流程

```
1. 需求理解
   明确写作目的、受众、风格
   ↓
2. 素材收集
   收集必要信息和关键点
   ↓
3. 结构规划
   设计文本结构和段落安排
   ↓
4. 内容创作
   按结构创作具体内容
   ↓
5. 审核优化
   检查并优化文本质量
   ↓
6. 风格调整
   调整为符合要求的风格
   ↓
7. 最终润色
   完成最终版本
```

## 快速参考

| 写作类型 | 用途 | 特点 | 关键要素 |
|------------|---------|------------------|------|
| 文案写作 | 广告宣传 | 简洁有力 | 标题、卖点、号召 |
| 内容创作 | 文章博客 | 有价值有趣味 | 主题、观点、论据 |
| 商务写作 | 邮件报告 | 专业清晰 | 目的、内容、行动 |
| 创意写作 | 故事诗歌 | 富有想象力 | 主题、人物、情节 |

## 文本质量检查清单

```python
QUALITY_CHECKLIST = {
    "语法": ["无语法错误", "标点正确", "拼写正确"],
    "表达": ["用词准确", "句式丰富", "逻辑清晰"],
    "结构": ["层次分明", "过渡自然", "段落合理"],
    "风格": ["风格统一", "语气适当", "文采优美"],
    "效果": ["达到目的", "吸引读者", "易于理解"]
}
```

## 配置

```yaml
skill:
  name: creative-writing
  category: content
  complexity: 3
  priority: medium

  tools: []

  memory:
    required: false
    type: none

  triggers:
    - keywords: ["写", "创作", "文案", "文章"]
      action: create_content
    - keywords: ["优化", "改进", "润色"]
      action: optimize_text
    - keywords: ["风格", "改写", "调整"]
      action: adjust_style
```

## 相关技能

- **conversation-skill**: 用于了解写作需求
- **learning-skill**: 用于教育类内容创作
- **problem-solving-skill**: 用于解决写作中的问题

## 下一步

- 查看 `conversation-skill.md` 了解需求沟通
- 查看创意写作相关资源
- 查看写作最佳实践指南
