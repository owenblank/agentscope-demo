# Skills技能系统 SDD文档

## 文档信息
- **文档编号**: SDD-008
- **文档主题**: Skills技能系统设计与实现
- **版本**: 1.0.0
- **创建日期**: 2026-03-27
- **最后更新**: 2026-03-27

## 1. 概述

### 1.1 背景
Skills（技能）是Agent的能力描述和提示词模板，用于增强Agent的特定领域能力。本项目使用AgentScope框架的技能系统，避免重复实现框架已有功能。

### 1.2 目标
- 使用agentscope-core的ClasspathSkillRepository加载技能
- 使用agentscope-core的AgentSkill管理技能元数据
- 支持技能组合和动态加载
- 为不同Agent提供专属技能集

### 1.3 范围
本文档描述Skills技能系统的设计和实现，包括：
- SkillManager设计和实现
- agentscope-core技能组件的使用
- 技能文件结构和格式
- 技能加载和组合机制
- 与AgentFactory的集成

## 2. 架构设计

### 2.1 总体架构

```
┌─────────────────────────────────────────┐
│           SkillManager                  │
│  ┌─────────────────────────────────┐   │
│  │ repository: ClasspathSkillRepo │   │
│  │ loadSkill(skillName)            │   │
│  │ listAllSkills()                  │   │
│  │ combineSkills(skillNames)        │   │
│  └─────────────────────────────────┘   │
└──────────────┬──────────────────────────┘
               │ 使用
               │
       ┌───────┴────────┐
       │                │
   ┌───▼──────────┐   ┌▼───────────────┐
   │ AgentSkill   │   │ ClasspathSkill │
   │ (框架提供)    │   │ Repository     │
   ├──────────────┤   ├─────────────────┤
   │ name         │   │ getSkill()     │
   │ content      │   │ getAllSkills() │
   │ metadata     │   │ loadFromDir()  │
   └──────────────┘   └─────────────────┘
                          │
                          │ 从classpath加载
                          │
                   ┌──────▼──────┐
                   │ skills/     │
                   │ *.md 文件   │
                   ├─────────────┤
                   │ conversation│
                   │ learning    │
                   │ calculation │
                   │ ...         │
                   └─────────────┘
```

### 2.2 核心组件

#### 2.2.1 SkillManager
**职责**：
- 封装agentscope-core的ClasspathSkillRepository
- 提供技能加载、查询、组合功能
- 管理技能生命周期

**关键方法**：
```java
// 加载单个技能
public AgentSkill loadSkill(String skillName)

// 列出所有可用技能
public List<String> listAllSkills()

// 组合多个技能内容
public String combineSkills(List<String> skillNames)

// 获取技能内容
public String getSkillContent(String skillName)
```

**实现细节**：
```java
@Component
public class SkillManager {
    private static final String SKILLS_BASE_PATH = "skills/";
    private final ClasspathSkillRepository repository;

    public SkillManager() {
        this.repository = new ClasspathSkillRepository(SKILLS_BASE_PATH);
    }

    public AgentSkill loadSkill(String skillName) {
        String skillKey = skillName.endsWith(".md") ? skillName : skillName + ".md";
        return repository.getSkill(skillKey);
    }
}
```

#### 2.2.2 agentscope-core的AgentSkill
**职责**：
- 定义技能数据结构（由agentscope-core提供）
- 包含技能名称、内容、元数据
- 支持技能序列化和反序列化

**关键属性**：
```java
public class AgentSkill {
    private String name;           // 技能名称
    private String content;        // 技能内容（提示词）
    private SkillMetadata metadata; // 技能元数据
}
```

#### 2.2.3 agentscope-core的ClasspathSkillRepository
**职责**：
- 从classpath加载技能文件（由agentscope-core提供）
- 支持从JAR或文件系统加载
- 自动扫描skills/目录

**关键方法**：
```java
// 获取单个技能
public AgentSkill getSkill(String skillName)

// 获取所有技能名称
public List<String> getAllSkillNames()

// 从目录加载
public void loadFromDirectory(String path)
```

## 3. 技能文件结构

### 3.1 技能目录组织

```
src/main/resources/skills/
├── README.md                          # Skills文档中心
├── conversation-skill.md              # 对话技能
├── learning-skill.md                  # 学习技能
├── calculation-skill.md               # 计算技能
├── problem-solving-skill.md           # 问题解决技能
└── creative-writing-skill.md          # 创意写作技能
```

### 3.2 技能文件格式

每个技能文件包含以下部分：

```markdown
# [技能名称]

## 技能描述
[技能的功能描述和适用场景]

## 核心能力
- 能力1
- 能力2
- 能力3

## 提示词模板
[Agent使用的提示词内容]

## 工具推荐
- 工具1
- 工具2

## 使用示例
[具体的使用案例]
```

### 3.3 实例：conversation-skill.md

```markdown
# 对话技能 (Conversation Skill)

## 技能描述
提供自然、友好的对话能力，适用于客服、咨询等需要频繁交互的场景。

## 核心能力
- 友好的问候和回应
- 上下文理解和对话管理
- 时间查询功能
- 自然语言交互

## 提示词模板
你是一个友好的AI助手，擅长进行自然流畅的对话。

对话原则：
1. 使用友好、专业的语言
2. 理解上下文并保持连贯性
3. 提供有用的信息和建议
4. 适时使用工具（如查询时间、计算等）

## 工具推荐
- TimeTool：查询当前时间
- CalculatorTool：进行简单计算

## 使用示例
用户：你好
AI：您好！我是您的AI助手，很高兴为您服务。有什么我可以帮助您的吗？

用户：现在几点了？
AI：[使用TimeTool查询后回复] 现在是下午3点15分。
```

## 4. 工作流程

### 4.1 技能加载流程

```java
// 1. AgentFactory注入SkillManager
public class AgentFactory {
    private final SkillManager skillManager;

    public AgentFactory(ModelFactory modelFactory,
                       AgentScopeProperties properties,
                       SkillManager skillManager) {
        this.skillManager = skillManager;
    }
}

// 2. 创建Agent时加载技能
public BaseAgent createCustomerServiceAgent(String sessionId) {
    // 加载对话技能
    AgentSkill conversationSkill = skillManager.loadSkill("conversation-skill");
    String skillPrompt = conversationSkill != null ?
        conversationSkill.getContent() : "";

    // 加载Agent专用提示词
    String agentPrompt = loadPrompt("customer-service-prompt.md");

    // 组合提示词
    String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

    return new CustomerServiceAgent(systemPrompt, chatModel, memory);
}
```

### 4.2 技能组合流程

```java
public String combineSkills(List<String> skillNames) {
    if (skillNames == null || skillNames.isEmpty()) {
        return "";
    }

    StringBuilder combined = new StringBuilder();
    for (String skillName : skillNames) {
        AgentSkill skill = loadSkill(skillName);
        if (skill != null && skill.getContent() != null) {
            combined.append(skill.getContent()).append("\n\n");
        }
    }

    return combined.toString();
}
```

### 4.3 提示词组合策略

**组合顺序**：
1. 基础技能提示词（如conversation-skill）
2. Agent专用提示词（如customer-service-prompt.md）
3. RAG知识库提示词（如果启用）
4. MCP工具提示词（如果启用）

**示例**：
```java
String systemPrompt = """
# {技能名称}

{技能内容}

---

{Agent专用提示词}

{RAG提示词}

{MCP提示词}
""";
```

## 5. 与AgentFactory集成

### 5.1 客服Agent技能配置

```java
public BaseAgent createCustomerServiceAgent(String sessionId) {
    // 1. 创建短期记忆
    Memory memory = createShortTermMemory();

    // 2. 加载对话技能
    String skillPrompt = skillManager.getSkillContent("conversation-skill");

    // 3. 加载Agent专用提示词
    String agentPrompt = loadPrompt("customer-service-prompt.md");

    // 4. 组合提示词
    String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

    return new CustomerServiceAgent(systemPrompt, chatModel, memory);
}
```

### 5.2 学习伴侣Agent技能配置

```java
public BaseAgent createStudyPartnerAgent(String sessionId) {
    // 1. 创建长期记忆
    Memory memory = createLongTermMemory(sessionId);

    // 2. 加载学习技能
    String skillPrompt = skillManager.getSkillContent("learning-skill");

    // 3. 加载Agent专用提示词
    String agentPrompt = loadPrompt("study-partner-prompt.md");

    // 4. 组合提示词
    String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

    return new StudyPartnerAgent(systemPrompt, chatModel, memory);
}
```

## 6. 技能元数据

### 6.1 技能元数据结构

```java
public class SkillMetadata {
    private String name;           // 技能名称
    private String description;    // 技能描述
    private String category;       // 技能分类
    private String version;        // 技能版本
    private List<String> tags;     // 技能标签
    private List<String> dependencies; // 依赖的其他技能
}
```

### 6.2 技能分类

| 分类 | 技能 | 描述 |
|------|------|------|
| **对话** | conversation-skill | 自然对话能力 |
| **学习** | learning-skill | 知识讲解和学习辅导 |
| **计算** | calculation-skill | 数学计算能力 |
| **问题解决** | problem-solving-skill | 逻辑推理和问题解决 |
| **创意写作** | creative-writing-skill | 文本创作能力 |

## 7. 使用示例

### 7.1 创建新技能

**步骤1：创建技能文件**
```bash
# 在src/main/resources/skills/目录下创建
touch src/main/resources/skills/my-custom-skill.md
```

**步骤2：编写技能内容**
```markdown
# 自定义技能

## 技能描述
这是一个自定义技能示例。

## 核心能力
- 能力1
- 能力2

## 提示词模板
你是专注于特定领域的专家...

## 工具推荐
- Tool1
- Tool2
```

**步骤3：在AgentFactory中使用**
```java
AgentSkill customSkill = skillManager.loadSkill("my-custom-skill");
String customPrompt = customSkill.getContent();
```

### 7.2 组合多个技能

```java
// 创建具有多种能力的Agent
List<String> skillNames = List.of(
    "conversation-skill",
    "calculation-skill",
    "problem-solving-skill"
);

String combinedSkills = skillManager.combineSkills(skillNames);
String systemPrompt = combinedSkills + "\n\n" + agentPrompt;
```

## 8. 性能考虑

### 8.1 技能加载优化

**策略**：
1. **按需加载**：只在创建Agent时加载所需技能
2. **缓存机制**：ClasspathSkillRepository内部实现缓存
3. **延迟加载**：技能文件在首次访问时加载

### 8.2 技能文件管理

**建议**：
- 保持技能文件简洁（< 5KB）
- 避免循环依赖
- 使用清晰的命名约定
- 定期审查和更新技能内容

## 9. 错误处理

### 9.1 异常类型

| 异常 | 原因 | 处理方式 |
|------|------|----------|
| SkillNotFoundException | 技能文件不存在 | 返回null或使用默认技能 |
| InvalidSkillFormatException | 技能文件格式错误 | 记录日志并跳过 |
| IOException | 文件读取失败 | 抛出RuntimeException |

### 9.2 错误恢复

```java
public AgentSkill loadSkill(String skillName) {
    try {
        return repository.getSkill(skillName);
    } catch (Exception e) {
        log.error("加载技能失败: {}, {}", skillName, e.getMessage());
        return null; // 或返回默认技能
    }
}

// 使用时提供默认值
AgentSkill skill = skillManager.loadSkill("custom-skill");
String prompt = skill != null ? skill.getContent() : DEFAULT_PROMPT;
```

## 10. 测试策略

### 10.1 单元测试

```java
@Test
public void testLoadSkill() {
    AgentSkill skill = skillManager.loadSkill("conversation-skill");
    assertNotNull(skill);
    assertEquals("conversation", skill.getName());
    assertNotNull(skill.getContent());
}

@Test
public void testListAllSkills() {
    List<String> skills = skillManager.listAllSkills();
    assertFalse(skills.isEmpty());
    assertTrue(skills.contains("conversation-skill.md"));
}

@Test
public void testCombineSkills() {
    List<String> skillNames = List.of("conversation-skill", "learning-skill");
    String combined = skillManager.combineSkills(skillNames);
    assertNotNull(combined);
    assertTrue(combined.contains("对话"));
    assertTrue(combined.contains("学习"));
}
```

### 10.2 集成测试

```java
@Test
public void testAgentFactoryWithSkills() {
    BaseAgent agent = agentFactory.createCustomerServiceAgent("test");
    assertNotNull(agent);

    String systemPrompt = agent.getSystemPrompt();
    assertNotNull(systemPrompt);
    // 验证包含技能提示词
    assertTrue(systemPrompt.contains("对话") ||
               systemPrompt.contains("conversation"));
}
```

## 11. 未来改进

### 11.1 计划功能
- [ ] 支持技能版本管理
- [ ] 技能依赖关系自动解析
- [ ] 技能效果评估
- [ ] 动态技能热加载

### 11.2 技术债务
- [ ] 技能文件验证机制
- [ ] 技能测试覆盖率提升
- [ ] 技能文档自动生成

## 12. 参考资料

- [AgentScope官方文档](https://github.com/modelscope/agentscope)
- [agentscope-core 1.0.9 API文档](https://javadoc.io/doc/io.agentscope/agentscope-core/1.0.9/)
- [项目Skills文件](../src/main/resources/skills/README.md)

---

**文档维护者**: AgentScope Demo Team
**最后更新**: 2026-03-27
**项目版本**: 3.0.0
