# ReAct框架 SDD文档

## 文档信息
- **文档编号**: SDD-001
- **文档主题**: ReAct框架设计与实现
- **版本**: 3.0.0
- **创建日期**: 2026-03-18
- **最后更新**: 2026-03-27

## 1. 概述

### 1.1 背景
ReAct（Reasoning + Acting）是一种结合推理和行动的Agent范式，使AI能够在执行行动之前进行推理思考。本项目基于AgentScope Java框架实现ReAct Agent。

### 1.2 目标
- 提供易于使用的ReAct Agent基类（BaseAgent）
- **100%使用agentscope-core标准组件**
- 统一的工具注册和管理机制（使用agentscope-core的Toolkit）
- 灵活的记忆管理接口（使用agentscope-core的Memory接口）
- 支持DashScope LLM模型集成
- 自动工具Schema生成和参数类型推断
- 支持流式和非流式响应模式
- **消除重复造轮子，遵循框架最佳实践**

### 1.3 范围
本文档描述ReAct框架的核心架构设计，包括：
- BaseAgent包装器设计
- 工具系统设计
- 记忆管理系统设计
- LLM模型集成

## 2. 架构设计

### 2.1 总体架构

```
┌─────────────────────────────────────────────────────────┐
│                    Application Layer                     │
│  ┌───────────────────────────────────────────────────┐  │
│  │              AgentFactory                          │  │
│  │  + createCustomerServiceAgent(sessionId)          │  │
│  │  + createStudyPartnerAgent(sessionId)             │  │
│  │  + createAgent(type, sessionId)                   │  │
│  └─────┬─────────────────────────────────────────────┘  │
│        │                                                 │
│        │ 使用                                           │
│        ▼                                                 │
│  ┌───────────────────────────────────────────────────┐  │
│  │              BaseAgent                             │  │
│  │  ┌─────────────────────────────────────────┐     │  │
│  │  │     name: String                        │     │  │
│  │  │     systemPrompt: String                │     │  │
│  │  │     model: Model (多模型支持)            │     │  │
│  │  │     memory: Memory                       │     │  │
│  │  │     toolkit: Toolkit                    │     │  │
│  │  └─────────────────────────────────────────┘     │  │
│  │                                                    │  │
│  │  + chat(message): String                          │  │
│  │  + getHistory(): List<Msg>                        │  │
│  │  + clearMemory(): void                             │  │
│  └──────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
                          │
                          │ 使用
                          │
┌─────────────────────────┴──────────────────────────────┐
│                 Framework Components                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ ModelFactory │  │ SkillManager │  │   Memory     │  │
│  ├──────────────┤  ├──────────────┤  │  Interface   │  │
│  │ 支持多模型   │  │ 加载技能     │  │ (agentscope- │  │
│  │ DashScope    │  │ 组合技能     │  │  core)       │  │
│  │ OpenAI       │  │ 管理         │  │              │  │
│  │ Claude       │  │              │  │ - add()      │  │
│  │ Enterprise   │  │ Classpath    │  │ - get()      │  │
│  └──────────────┘  │ SkillRepo    │  │ - clear()    │  │
│                   └──────────────┘  └──────┬───────┘  │
│                                            │          │
│                                            ▼          │
│  ┌──────────────────────────────────────────────┐    │
│  │              Toolkit                        │    │
│  │  + registerTool(tool)                       │    │
│  │  + getTool(name)                            │    │
│  └──────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────┘
                           │
                           │ 实现
                           │
┌──────────────────────────┴────────────────────────────┐
│                  Concrete Implementations               │
│  ┌───────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │InMemory   │  │FilePersisten│  │AutoContext   │    │
│  │Memory     │  │tMemory      │  │Memory        │    │
│  │(框架提供)  │  │(自定义)      │  │(扩展)        │    │
│  └───────────┘  └──────────────┘  └──────────────┘    │
│                                                            │
│  ┌───────────┐  ┌──────────────┐  ┌──────────────┐    │
│  │TimeTool   │  │CustomerServ │  │StudyTool     │    │
│  │           │  │iceTool      │  │              │    │
│  └───────────┘  └──────────────┘  └──────────────┘    │
└──────────────────────────────────────────────────────┘
```

### 2.2 核心组件

#### 2.2.1 BaseAgent
**职责**：
- **包装agentscope-core的ReActAgent**
- 提供统一的chat()接口
- **显式使用memory接口管理对话历史**
- 提供便捷的Builder模式
- 简化Agent创建和使用

**关键方法**：
```java
// 公共接口
public String chat(String userMessage)
public List<Msg> getHistory()
public void clearMemory()
public String getName()
public String getSystemPrompt()
public io.agentscope.core.memory.Memory getMemory()

// Builder模式
static Builder builder()
    .name(String)
    .description(String)
    .sysPrompt(String)
    .model(DashScopeChatModel)
    .memory(Memory)
    .toolkit(Toolkit)
    .buildReActAgent()
```

**Memory使用（显式调用）**：
```java
public String chat(String userMessage) {
    // 1. 获取memory组件
    Memory memory = reactAgent.getMemory();

    // 2. 从memory读取历史消息
    List<Msg> messages = buildMessagesWithMemory(userMessage, memory);

    // 3. 调用ReActAgent
    Msg result = reactAgent.call(messages).block();

    // 4. 保存对话到memory
    if (memory != null && result != null) {
        saveConversationToMemory(userMessage, result, memory);
    }

    return result.getTextContent();
}

protected List<Msg> buildMessagesWithMemory(String userMessage, Memory memory) {
    List<Msg> messages = new ArrayList<>();

    // 添加系统提示词
    if (sysPrompt != null && !sysPrompt.isEmpty()) {
        messages.add(Msg.builder()
            .role(MsgRole.SYSTEM)
            .textContent(sysPrompt)
            .build());
    }

    // 从memory读取历史消息
    if (memory != null) {
        List<Msg> history = memory.getMessages();
        int maxHistory = Math.min(20, history.size());
        int startIndex = Math.max(0, history.size() - maxHistory);

        for (int i = startIndex; i < history.size(); i++) {
            messages.add(history.get(i));
        }
    }

    // 添加当前用户消息
    messages.add(Msg.builder()
        .role(MsgRole.USER)
        .textContent(userMessage)
        .build());

    return messages;
}

protected void saveConversationToMemory(String userMessage, Msg agentReply, Memory memory) {
    // 保存用户消息
    Msg userMsg = Msg.builder()
        .role(MsgRole.USER)
        .textContent(userMessage)
        .build();
    memory.addMessage(userMsg);

    // 保存Agent回复
    memory.addMessage(agentReply);
}
```

#### 2.2.2 agentscope-core的Memory接口
**职责**：
- 定义记忆管理的基本操作（由agentscope-core提供）
- 支持多种存储实现
- 提供统一的消息访问接口

#### 2.2.3 AgentFactory
**职责**：
- 统一管理Agent创建过程
- 集成Skills系统（SkillManager）
- 支持RAG功能集成
- 管理Agent生命周期

**关键方法**：
```java
// 创建客服Agent（短期记忆）
public BaseAgent createCustomerServiceAgent(String sessionId)

// 创建学习伴侣Agent（长期记忆）
public BaseAgent createStudyPartnerAgent(String sessionId)

// 通用Agent创建
public BaseAgent createAgent(String agentType, String sessionId)
```

#### 2.2.4 ModelFactory
**职责**：
- 支持多种LLM模型切换
- 管理模型配置（ModelConfig）
- 提供模型实例缓存

**支持的模型**：
- DashScope（阿里云通义千问）
- OpenAI（GPT系列）
- Claude（Anthropic系列）
- 企业私有模型（OpenAI兼容API）

**关键方法**：
```java
// 创建默认模型
public Model createModel()

// 创建指定提供商的模型
public Model createModel(String provider)

// 注册自定义模型提供商
public void registerModelProvider(String providerName,
                                  Function<ModelConfig.ProviderConfig, Model> modelCreator)
```

#### 2.2.5 SkillManager
**职责**：
- 封装agentscope-core的ClasspathSkillRepository
- 提供技能加载、查询、组合功能
- 管理技能提示词

**关键方法**：
```java
// 加载技能
public AgentSkill loadSkill(String skillName)

// 列出所有技能
public List<String> listAllSkills()

// 组合多个技能
public String combineSkills(List<String> skillNames)
```

**关键方法**：
```java
// agentscope-core提供的接口
void addMessage(Msg message)
List<Msg> getMessages()
void clear()
```

**框架提供的实现**：
```java
// 短期记忆（框架提供）
io.agentscope.core.memory.InMemoryMemory

// 自定义长期记忆（扩展框架接口）
com.paic.pafa.agentscope.memory.FilePersistentMemory
```

## 3. 工作流程

### 3.1 ReAct推理循环

**完整的ReAct循环流程**：

```
┌─────────────┐
│ 用户消息输入 │
└──────┬──────┘
       │
       ▼
┌─────────────────┐
│ 创建用户消息    │
│ 添加到记忆      │
└──────┬──────────┘
       │
       ▼
┌─────────────────┐
│ 获取历史上下文  │
│ getRecent(50)   │
└──────┬──────────┘
       │
       ▼
┌─────────────────┐
│ 构建消息列表    │
│ (系统提示词+历史)│
└──────┬──────────┘
       │
       ▼
┌─────────────────┐
│ 生成工具Schema  │
│ ToolSchemaGenerator
└──────┬──────────┘
       │
       ▼
┌─────────────────┐
│ ReAct循环开始   │
│ (最多5轮)       │
└──────┬──────────┘
       │
       ▼
┌─────────────────┐
│ LLM推理         │
│ callLLM()       │
└──────┬──────────┘
       │
       ▼
    ┌──┴──┐
    │需要 │
    │工具 │
    └──┬──┘
       │
   ┌───┴───┐
   │是     │否
   ▼       ▼
┌──────────┐ ┌──────────┐
│解析工具  │ │返回最终  │
│调用      │ │答案      │
└───┬──────┘ └─────┬────┘
    │              │
    ▼              │
┌──────────────┐  │
│执行工具调用  │  │
│ToolExecutor  │  │
└───┬──────────┘  │
    │              │
    ▼              │
┌──────────────┐  │
│添加工具结果  │  │
│到消息历史    │  │
└───┬──────────┘  │
    │              │
    └──────┬───────┘
           │
           ▼
┌─────────────────┐
│ 保存助手回复    │
│ 到记忆          │
└──────┬──────────┘
       │
       ▼
┌─────────────────┐
│ 返回给用户      │
└─────────────────┘
```

### 3.2 对话处理流程

```java
public String chat(String userMessage) {
    // 1. 创建用户消息
    Msg userMsg = new Msg();
    userMsg.setRole("user");
    userMsg.setContent(userMessage);

    // 2. 添加到记忆
    memory.add(userMsg);

    // 3. 获取历史对话
    List<Msg> history = memory.getRecent(50);

    // 4. 构建完整消息列表
    List<Msg> messages = buildMessages(history);

    // 5. 调用LLM生成回复
    String response = generateResponse(messages);

    // 6. 保存助手回复到记忆
    Msg assistantMsg = new Msg();
    assistantMsg.setRole("assistant");
    assistantMsg.setContent(response);
    memory.add(assistantMsg);

    return response;
}
```

## 4. 技术实现

### 4.1 依赖关系
```
agentscope-core (1.0.9) - groupId: io.agentscope
├── ReActAgent（ReAct推理循环实现）
├── Toolkit（工具管理）
├── ToolExecutor（工具执行）
├── ToolSchemaGenerator（Schema生成）
├── Memory（记忆接口）
├── InMemoryMemory（短期记忆实现）
├── DashScopeChatModel（DashScope模型集成）
├── Msg（消息对象）
├── MsgRole（消息角色：SYSTEM、USER、ASSISTANT）
├── ChatResponse（流式响应）
└── Flux（响应式流）

项目核心组件：
├── BaseAgent（包装ReActAgent，简化使用）
├── FilePersistentMemory（扩展Memory，提供文件持久化）
├── AgentFactory（Agent工厂，管理创建）
└── 具体Agent实现
    ├── CustomerServiceAgent（使用InMemoryMemory）
    └── StudyPartnerAgent（使用FilePersistentMemory）
```

### 4.2 关键代码片段

#### 4.2.1 BaseAgent实现
```java
public class BaseAgent {
    private final io.agentscope.core.ReActAgent reactAgent;
    private final String sysPrompt;

    // 包装agentscope-core的ReActAgent
    protected BaseAgent(io.agentscope.core.ReActAgent reactAgent, String sysPrompt) {
        this.reactAgent = reactAgent;
        this.sysPrompt = sysPrompt;
    }

    // Builder模式
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String name;
        private String description;
        private String sysPrompt;
        private DashScopeChatModel model;
        private Memory memory;
        private Toolkit toolkit;

        public Builder name(String name) { this.name = name; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder sysPrompt(String sysPrompt) { this.sysPrompt = sysPrompt; return this; }
        public Builder model(DashScopeChatModel model) { this.model = model; return this; }
        public Builder memory(Memory memory) { this.memory = memory; return this; }
        public Builder toolkit(Toolkit toolkit) { this.toolkit = toolkit; return this; }

        public io.agentscope.core.ReActAgent buildReActAgent() {
            return new io.agentscope.core.ReActAgent(
                name,
                description,
                sysPrompt,
                model,
                memory,
                toolkit
            );
        }
    }
}
```

#### 4.2.2 工具注册（使用agentscope-core的Toolkit）
```java
// 创建Toolkit
Toolkit toolkit = new Toolkit();

// 注册工具（框架提供）
toolkit.registerTool(new TimeTool());
toolkit.registerTool(new CalculatorTool());
toolkit.registerTool(new CustomerServiceTool());

// 通过Builder创建Agent
BaseAgent agent = new BaseAgent(
    BaseAgent.builder()
        .name("CustomerServiceAgent")
        .description("客服助手")
        .sysPrompt(systemPrompt)
        .model(chatModel)
        .memory(new InMemoryMemory())
        .toolkit(toolkit)
        .buildReActAgent()
);
```

## 5. 扩展性设计

### 5.1 自定义Agent
继承BaseAgent实现特定领域的Agent：

```java
public class CustomerServiceAgent extends BaseAgent {
    public CustomerServiceAgent(String systemPrompt,
                                DashScopeChatModel chatModel,
                                Memory memory) {
        super(BaseAgent.builder()
                .name("CustomerServiceAgent")
                .description("智能客服助手")
                .sysPrompt(systemPrompt)
                .model(chatModel)
                .memory(memory)  // 使用InMemoryMemory
                .toolkit(createToolkit())
                .buildReActAgent());
    }

    private static Toolkit createToolkit() {
        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(new TimeTool());
        toolkit.registerTool(new CalculatorTool());
        toolkit.registerTool(new CustomerServiceTool());
        return toolkit;
    }
}
```

### 5.2 自定义Memory
实现agentscope-core的Memory接口支持不同的存储策略：

```java
// 扩展agentscope-core的Memory接口
public class FilePersistentMemory implements io.agentscope.core.memory.Memory {
    // 实现接口方法
    @Override
    public void addMessage(Msg message) {
        // 自定义持久化逻辑
    }

    @Override
    public List<Msg> getMessages() {
        // 自定义读取逻辑
    }

    @Override
    public void clear() {
        // 自定义清理逻辑
    }
}
```

### 5.3 自定义工具
使用@AgentTool注解定义工具：

```java
@AgentTool(name = "my_tool")
public String myTool(
    @ToolParam(description = "参数说明")
    String param
) {
    // 工具逻辑
}
```

### 5.4 使用AgentFactory创建Agent
AgentFactory统一管理Agent的创建过程，集成Skills、RAG、MCP等功能：

```java
@Component
public class AgentFactory {
    private final ModelFactory modelFactory;
    private final SkillManager skillManager;
    private final AgentScopeProperties properties;

    // 创建客服Agent（短期记忆 + conversation-skill）
    public BaseAgent createCustomerServiceAgent(String sessionId) {
        // 1. 创建短期记忆
        Memory memory = new InMemoryMemory();

        // 2. 加载对话技能
        String skillPrompt = skillManager.getSkillContent("conversation-skill");

        // 3. 加载Agent提示词
        String agentPrompt = loadPrompt("customer-service-prompt.md");

        // 4. 组合提示词
        String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

        // 5. 创建模型
        Model model = modelFactory.createModel();

        return new CustomerServiceAgent(systemPrompt, model, memory);
    }
}
```

### 5.5 使用ModelFactory切换模型
ModelFactory支持多种LLM模型的动态切换：

```java
// 使用默认模型
Model model = modelFactory.createModel();

// 切换到OpenAI
Model openaiModel = modelFactory.createModel("openai");

// 切换到企业私有模型
Model enterpriseModel = modelFactory.createModel("enterprise");

// 注册自定义模型提供商
modelFactory.registerModelProvider("custom-llm",
    (config) -> new CustomChatModel(config));
```

**配置示例（application.yml）**：
```yaml
llm:
  default-provider: dashscope  # 默认使用DashScope
  providers:
    dashscope:
      enabled: true
      api-key: ${DASHSCOPE_API_KEY}
      model: qwen-max
    openai:
      enabled: false
      api-key: ${OPENAI_API_KEY}
      model: gpt-4
    enterprise:
      enabled: false
      api-key: ${ENTERPRISE_API_KEY}
      model: enterprise-model-v1
      base-url: https://your-llm.company.com/v1
      type: openai-compatible
```

### 5.6 使用SkillManager加载技能
SkillManager使用agentscope-core的技能系统管理Agent能力：

```java
// 加载单个技能
AgentSkill conversationSkill = skillManager.loadSkill("conversation-skill");

// 获取技能内容
String skillContent = skillManager.getSkillContent("conversation-skill");

// 列出所有技能
List<String> allSkills = skillManager.listAllSkills();

// 组合多个技能
String combined = skillManager.combineSkills(
    List.of("conversation-skill", "learning-skill")
);

// 在Agent创建时使用
String systemPrompt = skillManager.getSkillContent("conversation-skill")
    + "\n\n"
    + loadPrompt("agent-prompt.md");
```

## 6. 性能考虑

### 6.1 记忆管理
- **InMemoryMemory**（agentscope-core提供）：内存存储，会话内使用
- **FilePersistentMemory**（自定义扩展）：文件持久化，跨会话使用
- 显式使用memory接口方法：`addMessage()`, `getMessages()`, `clear()`

### 6.2 并发处理
- LongTermMemory使用ReentrantReadWriteLock保证线程安全
- 工具调用应该是无状态的

## 7. 错误处理

### 7.1 异常类型
- `IllegalArgumentException`: 不支持的参数
- `IllegalStateException`: 非法状态
- `RuntimeException`: 运行时错误

### 7.2 错误恢复
```java
try {
    String response = agent.chat(message);
} catch (Exception e) {
    log.error("处理消息失败", e);
    return "抱歉，处理您的请求时发生了错误。";
}
```

## 8. 测试策略

### 8.1 单元测试
- Memory实现测试
- Tool功能测试
- Agent行为测试

### 8.2 集成测试
- 端到端对话测试
- 工具调用测试
- 记忆持久化测试

## 9. 未来改进

### 9.1 计划功能
- [ ] 支持流式输出
- [ ] 增强工具调用机制
- [ ] 支持多模态输入
- [ ] 性能优化和缓存

### 9.2 技术债务
- [ ] 完善错误处理
- [ ] 增加日志记录
- [ ] 优化LLM调用效率

## 10. 参考资料

- AgentScope官方文档: https://github.com/modelscope/agentscope
- ReAct论文: "ReAct: Synergizing Reasoning and Acting in Language Models"
- Spring Boot文档: https://spring.io/projects/spring-boot
