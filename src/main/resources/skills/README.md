# Skills 技能库

## 概述

本目录包含AgentScope Demo项目的所有技能定义。每个技能(Skill)是Agent在特定场景下的能力封装，遵循Claude skill标准格式。

## 技能列表

### 1. conversation-skill.md - 对话技能
- **触发条件**: 用户需要自然对话交互时
- **用途**: 问候、时间查询、上下文感知对话
- **适用Agent**: CustomerServiceAgent
- **所需工具**: time (TimeTool)
- **记忆类型**: short_term (InMemoryMemory)

### 2. calculation-skill.md - 计算技能
- **触发条件**: 用户需要进行数学计算时
- **用途**: 基本运算、高级计算、应用题解答
- **适用Agent**: 所有Agent
- **所需工具**: calculator (CalculatorTool)
- **记忆类型**: none

### 3. learning-skill.md - 学习技能
- **触发条件**: 用户需要学习辅导时
- **用途**: 知识讲解、练习生成、答案批改、进度跟踪
- **适用Agent**: StudyPartnerAgent
- **所需工具**: study (StudyTool), calculator (CalculatorTool)
- **记忆类型**: long_term (FilePersistentMemory)

### 4. problem-solving-skill.md - 问题解决技能
- **触发条件**: 用户面临复杂问题需要系统性解决时
- **用途**: 问题分析、方案生成、执行指导
- **适用Agent**: 所有Agent
- **所需工具**: calculator, study
- **记忆类型**: short_term (InMemoryMemory)

### 5. creative-writing-skill.md - 创意写作技能
- **触发条件**: 用户需要创意写作或内容创作时
- **用途**: 文本创作、内容优化、风格调整
- **适用Agent**: 所有Agent
- **所需工具**: 无
- **记忆类型**: none

## Claude Skill 标准格式

每个skill文件遵循以下标准结构：

### 1. YAML 前置元数据
```yaml
---
name: skill-name
description: 详细描述何时使用该技能
license: MIT
---
```

### 2. 主要内容
- **概述** (Overview): 技能简介
- **快速开始** (Quick Start): 使用示例
- **核心能力** (Core Capabilities): 详细功能说明
- **所需工具** (Tools Required): 工具列表
- **记忆需求** (Memory Requirements): 记忆配置
- **最佳实践** (Best Practices): 应做和避免的事项
- **集成示例** (Integration Examples): 代码示例
- **快速参考** (Quick Reference): 参考表格
- **配置** (Configuration): YAML配置示例
- **相关技能** (Related Skills): 关联技能
- **下一步** (Next Steps): 相关文档链接

## 如何使用Skills

### 1. 在AgentFactory中加载Skill

```java
// 创建Agent时指定skill
public BaseAgent createCustomerServiceAgent(String sessionId) {
    // 加载对话技能
    String skillPrompt = loadSkillPrompt("conversation-skill");

    // 创建Agent
    Memory memory = createShortTermMemory();
    String systemPrompt = skillPrompt + "\n" + loadPrompt("customer-service-prompt.md");

    return new CustomerServiceAgent(systemPrompt, chatModel, memory);
}
```

### 2. Skill加载方法

```java
private String loadSkillPrompt(String skillName) {
    String fileName = skillName.endsWith(".md") ? skillName : skillName + ".md";
    String resourcePath = SKILLS_BASE_PATH + fileName;

    try {
        ClassPathResource resource = new ClassPathResource(resourcePath);
        if (!resource.exists()) {
            log.warn("技能文件不存在: {}", resourcePath);
            return "";
        }

        String content = resource.getContentAsString(StandardCharsets.UTF_8);
        log.info("成功加载技能: {} ({} 字符)", skillName, content.length());
        return content;

    } catch (IOException e) {
        log.error("加载技能失败: {} - {}", skillName, e.getMessage());
        return "";
    }
}
```

### 3. 技能提示词组合

```java
// 主技能 + 辅助技能
String mainSkill = loadSkillPrompt("learning-skill");
String supportSkill = loadSkillPrompt("conversation-skill");

String systemPrompt = mainSkill + "\n\n" + supportSkill + "\n\n" + agentPrompt;
```

## 技能开发指南

### 创建新技能

1. **确定技能范围**: 明确技能的功能和边界
2. **编写YAML元数据**: 按标准格式编写前置元数据
3. **编写核心内容**:
   - Overview: 技能概述
   - Quick Start: 快速开始示例
   - Core Capabilities: 核心能力详解
4. **定义工具依赖**: 列出所需工具
5. **配置记忆需求**: 指定记忆类型
6. **提供示例**: 包含使用示例和代码
7. **添加配置**: YAML配置示例

### 技能命名规范

- 文件名: 小写字母和连字符 `skill-name.md`
- YAML中的name: 小写字母和连字符 `skill-name`
- 中文名称: 在Overview中使用中文

### 技能复杂度评级

- **1**: 简单技能，单一功能
- **2**: 基础技能，需要少量工具
- **3**: 中级技能，需要多个工具或复杂逻辑
- **4**: 高级技能，需要长期记忆或复杂推理
- **5**: 专家级技能，需要多步推理和决策

## 技能与Agent的映射

| Agent | 主要技能 | 辅助技能 |
|-------|---------|---------|
| CustomerServiceAgent | conversation | calculation, problem_solving |
| StudyPartnerAgent | learning | calculation, conversation, creative_writing |
| GeneralAgent | calculation, problem_solving | conversation, creative_writing |

## 技能依赖关系

```
problem-solving (高级, 复杂度5)
    ├─ calculation (中级, 复杂度3)
    └─ learning (高级, 复杂度4)

learning (高级, 复杂度4)
    ├─ calculation (中级, 复杂度3)
    └─ creative-writing (中级, 复杂度3)

conversation (基础, 复杂度2)
    └─ calculation (可选, 复杂度3)
```

## 技能管理

### 添加新技能
1. 创建符合标准的skill文件
2. 在本README中注册
3. 更新AgentFactory以支持新技能
4. 编写测试验证

### 修改技能
1. 更新skill文件内容
2. 保持YAML元数据格式
3. 更新相关测试
4. 记录版本变更

### 废弃技能
1. 在YAML中添加 `deprecated: true`
2. 在文件开头添加废弃说明
3. 通知使用该技能的Agent
4. 计划移除时间表

## 最佳实践

1. **遵循标准格式**: 严格按照Claude skill标准格式编写
2. **单一职责**: 每个技能专注于一个领域
3. **可组合性**: 设计可与其他技能组合的技能
4. **明确工具依赖**: 清晰列出所需工具和方法
5. **提供示例**: 包含丰富的使用示例和对话示例
6. **中文内容**: 主要内容使用中文，技术术语保留英文
7. **详细文档**: 提供完整的能力说明和使用指南

## 技能配置示例

### 对话技能配置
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
```

### 学习技能配置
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
```

## 相关文档

- [Agent设计](../../specs/004-customer-service-agent/README.md)
- [工具开发](../../specs/002-tools/Tool-Development-Guide.md)
- [API参考](../../specs/001-react-framework/API-Reference.md)
- [AgentFactory实现](../../src/main/java/com/paic/pafa/agentscope/agents/AgentFactory.java)

## 版本历史

- **v2.0.0** (2026-03-25): 采用Claude skill标准格式，所有技能重构
- **v1.0.0** (2026-03-20): 初始版本，基础技能实现
