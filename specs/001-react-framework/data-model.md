# ReAct框架数据模型

## 文档信息
- **文档编号**: SDD-001-DATA
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

本文档详细描述ReAct框架中使用的数据模型，包括核心实体、值对象、枚举类型以及它们之间的关系。

## 2. 核心数据模型

### 2.1 Agent模型

#### BaseAgent
**描述**: Agent的抽象基类，定义Agent的基本属性和行为

**数据结构**:
```java
public abstract class BaseAgent {
    // 基本属性
    protected final String name;                    // Agent名称
    protected final String systemPrompt;            // 系统提示词
    protected final LLMModel llmModel;              // LLM模型实例
    protected final Memory memory;                  // 记忆管理
    protected final List<Object> tools;             // 工具列表

    // 构造函数
    protected BaseAgent(
        String name,
        String systemPrompt,
        LLMModel llmModel,
        Memory memory
    ) {
        this.name = name;
        this.systemPrompt = systemPrompt;
        this.llmModel = llmModel;
        this.memory = memory;
        this.tools = new ArrayList<>();
    }
}
```

**字段说明**:
- `name`: Agent的唯一标识符
- `systemPrompt`: 定义Agent角色和行为的系统提示词
- `llmModel`: AgentScope的LLM模型实例
- `memory`: 记忆管理接口实例
- `tools`: 已注册的工具对象列表

**约束**:
- name不能为空
- systemPrompt不能为空
- llmModel必须已初始化
- memory不能为null

### 2.2 Memory模型

#### Memory接口
**描述**: 记忆管理的接口定义

**接口定义**:
```java
public interface Memory {
    /**
     * 添加消息到记忆
     * @param message 消息对象
     */
    void add(Msg message);

    /**
     * 获取所有消息
     * @return 消息列表
     */
    List<Msg> getAll();

    /**
     * 获取最近N条消息
     * @param n 消息数量
     * @return 消息列表
     */
    List<Msg> getRecent(int n);

    /**
     * 清空记忆
     */
    void clear();

    /**
     * 获取消息总数
     * @return 消息数量
     */
    int size();
}
```

#### InMemoryMemory
**描述**: 基于内存的记忆实现

**数据结构**:
```java
public class InMemoryMemory implements Memory {
    private final int maxSize;           // 最大消息数
    private final List<Msg> messages;    // 消息列表

    public InMemoryMemory(int maxSize) {
        this.maxSize = maxSize;
        this.messages = new ArrayList<>();
    }
}
```

**特性**:
- 使用ArrayList存储消息
- 实现滑动窗口机制
- 线程不安全（单线程使用）

#### LongTermMemory
**描述**: 持久化记忆实现

**数据结构**:
```java
public class LongTermMemory implements Memory {
    private final String storagePath;     // 存储路径
    private final List<Msg> messages;     // 消息列表
    private final ReadWriteLock lock;     // 读写锁

    public LongTermMemory(String storagePath) {
        this.storagePath = storagePath;
        this.messages = new ArrayList<>();
        this.lock = new ReentrantReadWriteLock();
        loadFromFile();  // 自动加载
    }
}
```

**特性**:
- JSON文件持久化
- 使用ReentrantReadWriteLock保证线程安全
- 支持自动加载和保存

**文件格式**:
```json
{
  "sessionId": "session-123",
  "messages": [
    {
      "role": "user",
      "content": "你好",
      "timestamp": "2026-03-19T10:30:00"
    },
    {
      "role": "assistant",
      "content": "您好！有什么可以帮助您的？",
      "timestamp": "2026-03-19T10:30:01"
    }
  ],
  "lastUpdated": "2026-03-19T10:30:01"
}
```

### 2.3 工具模型

#### ToolSchema
**描述**: 工具的Schema定义

**数据结构**:
```java
public static class ToolSchema {
    private final String name;                             // 工具名称
    private final String description;                      // 工具描述
    private final Map<String, ToolParameter> parameters;   // 参数列表
    private final Object toolInstance;                     // 工具实例
    private final Method method;                           // 工具方法

    public ToolSchema(
        String name,
        String description,
        Map<String, ToolParameter> parameters,
        Object toolInstance,
        Method method
    ) {
        this.name = name;
        this.description = description;
        this.parameters = parameters;
        this.toolInstance = toolInstance;
        this.method = method;
    }
}
```

**命名规范**: 工具名称使用snake_case（如get_current_time）

#### ToolParameter
**描述**: 工具参数的定义

**数据结构**:
```java
public static class ToolParameter {
    private final String type;         // 参数类型
    private final String description;  // 参数描述

    public ToolParameter(String type, String description) {
        this.type = type;
        this.description = description;
    }
}
```

**类型映射**:
- `String` → "string"
- `int/Integer/long/Long` → "number"
- `double/Double/float/Float` → "number"
- `boolean/Boolean` → "boolean"
- `数组/Collection` → "array"
- `其他类型` → "object"

#### ToolExecutionResult
**描述**: 工具执行的结果

**数据结构**:
```java
public static class ToolExecutionResult {
    private final boolean success;    // 执行是否成功
    private final String result;      // 执行结果
    private final String error;       // 错误信息
    private final String toolName;    // 工具名称

    public ToolExecutionResult(
        boolean success,
        String result,
        String error,
        String toolName
    ) {
        this.success = success;
        this.result = result;
        this.error = error;
        this.toolName = toolName;
    }
}
```

### 2.4 API模型

#### ChatRequest
**描述**: 对话请求模型

**数据结构**:
```java
public class ChatRequest {
    private String agentType;    // Agent类型
    private String message;      // 用户消息
    private String sessionId;    // 会话ID（可选）

    // Getters and Setters
}
```

**验证规则**:
- agentType: 必填，必须是支持的类型
- message: 必填，长度1-1000字符
- sessionId: 可选，自动生成如果未提供

#### ChatResponse
**描述**: 对话响应模型

**数据结构**:
```java
public class ChatResponse {
    private boolean success;       // 成功标志
    private String response;       // Agent回复
    private String sessionId;      // 会话ID
    private String timestamp;      // 时间戳

    // Getters and Setters
}
```

#### ApiResponse<T>
**描述**: 统一API响应格式

**数据结构**:
```java
public class ApiResponse<T> {
    private boolean success;    // 成功标志
    private T data;            // 响应数据
    private String error;      // 错误信息
    private String timestamp;  // 时间戳

    public static <T> ApiResponse<T> success(T data) {
        // 返回成功响应
    }

    public static <T> ApiResponse<T> error(String error) {
        // 返回错误响应
    }
}
```

## 3. 消息模型

### 3.1 Msg（AgentScope消息对象）

**描述**: AgentScope框架中的消息对象

**数据结构**:
```java
public class Msg {
    private String role;        // 消息角色
    private String content;     // 消息内容
    private String name;        // 消息名称（可选）

    // Getters and Setters
}
```

**角色类型**:
- `system`: 系统消息
- `user`: 用户消息
- `assistant`: Assistant消息
- `function`: 函数调用结果

### 3.2 消息流

**描述**: 对话过程中的消息序列

```
用户消息 → Agent思考 → 工具调用 → 工具结果 → Agent回复
```

**消息示例**:
```java
// 1. 用户消息
Msg userMsg = new Msg();
userMsg.setRole("user");
userMsg.setContent("帮我计算25的平方根");

// 2. LLM响应（包含工具调用）
Msg llmResponse = new Msg();
llmResponse.setRole("assistant");
llmResponse.setContent("我需要调用计算器工具");

// 3. 工具调用消息
Msg toolMsg = new Msg();
toolMsg.setRole("function");
toolMsg.setName("sqrt");
toolMsg.setContent("{\"result\": 5.0}");

// 4. 最终回复
Msg finalResponse = new Msg();
finalResponse.setRole("assistant");
finalResponse.setContent("25的平方根是5.0");
```

## 4. 配置模型

### 4.1 AgentScope配置

**描述**: Spring Boot自动配置类

**数据结构**:
```java
@Configuration
@ConfigurationProperties(prefix = "agentscope")
public class AgentScopeConfig {
    private DashScopeConfig dashscope;    // DashScope配置
    private MemoryConfig memory;          // 记忆配置
    private ToolConfig tool;              // 工具配置

    // Getters and Setters
}
```

#### DashScopeConfig
```java
public static class DashScopeConfig {
    private String apiKey;           // API密钥
    private String model;            // 模型名称
    private int maxTokens;           // 最大token数
    private double temperature;      // 温度参数

    // Getters and Setters
}
```

#### MemoryConfig
```java
public static class MemoryConfig {
    private String type;             // 记忆类型（in-memory/long-term）
    private int maxMessages;         // 最大消息数
    private String storagePath;      // 存储路径

    // Getters and Setters
}
```

#### ToolConfig
```java
public static class ToolConfig {
    private boolean timeEnabled;     // 时间工具开关
    private boolean calculatorEnabled;  // 计算器工具开关
    private boolean weatherEnabled;  // 天气工具开关

    // Getters and Setters
}
```

### 4.2 application.yml配置示例

```yaml
agentscope:
  dashscope:
    api-key: ${DASHSCOPE_API_KEY}
    model: qwen-max
    max-tokens: 2000
    temperature: 0.7
  memory:
    type: long-term
    max-messages: 100
    storage-path: ./data/memory
  tool:
    time-enabled: true
    calculator-enabled: true
    weather-enabled: true
```

## 5. 数据流图

### 5.1 对话流程数据流

```
┌──────────────┐
│ ChatRequest  │
│ - agentType  │
│ - message    │
│ - sessionId  │
└──────┬───────┘
       │
       ▼
┌──────────────┐
│ AgentFactory │ → 获取或创建Agent
└──────┬───────┘
       │
       ▼
┌──────────────┐
│  BaseAgent   │
│  .chat()     │
└──────┬───────┘
       │
       ├─→ Memory.add(userMsg)
       │
       ├─→ Memory.getRecent(50)
       │
       ├─→ generateResponse()
       │     │
       │     ├─→ ToolSchemaGenerator.generateSchemas()
       │     │
       │     ├─→ reactLoop()
       │     │     │
       │     │     ├─→ callLLM()
       │     │     │
       │     │     ├─→ parseToolCalls()
       │     │     │
       │     │     └─→ ToolExecutor.executeBatch()
       │     │
       │     └─→ Memory.add(assistantMsg)
       │
       ▼
┌──────────────┐
│ChatResponse  │
│ - response   │
│ - sessionId  │
│ - timestamp  │
└──────────────┘
```

### 5.2 工具调用数据流

```
LLM响应
  ↓
parseToolCalls()
  ↓
List<Map<String, Object>> toolCalls
  [
    {
      "name": "sqrt",
      "arguments": {"a": 25}
    }
  ]
  ↓
ToolExecutor.executeBatch()
  ↓
For each toolCall:
  1. findToolByName() → ToolSchema
  2. prepareArguments() → Object[]
  3. method.invoke() → Object
  4. convertValue() → String
  ↓
List<ToolExecutionResult>
  ↓
buildToolMessages()
  ↓
List<Msg> → 添加到对话历史
```

## 6. 数据验证

### 6.1 输入验证

#### ChatRequest验证
```java
public class ChatRequestValidator {
    public static void validate(ChatRequest request) {
        if (request.getAgentType() == null) {
            throw new IllegalArgumentException("agentType不能为空");
        }

        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            throw new IllegalArgumentException("message不能为空");
        }

        if (request.getMessage().length() > 1000) {
            throw new IllegalArgumentException("message长度不能超过1000字符");
        }

        if (!isSupportedAgentType(request.getAgentType())) {
            throw new IllegalArgumentException("不支持的Agent类型");
        }
    }
}
```

### 6.2 输出验证

#### ChatResponse验证
```java
public class ChatResponseValidator {
    public static void validate(ChatResponse response) {
        if (response == null) {
            throw new IllegalStateException("响应不能为空");
        }

        if (response.getSessionId() == null) {
            throw new IllegalStateException("sessionId不能为空");
        }

        if (response.isSuccess() && response.getResponse() == null) {
            throw new IllegalStateException("成功响应必须包含回复内容");
        }
    }
}
```

## 7. 数据序列化

### 7.1 JSON序列化

#### Memory持久化格式
```json
{
  "sessionId": "session-123",
  "messages": [
    {
      "role": "user",
      "content": "你好",
      "timestamp": "2026-03-19T10:30:00"
    },
    {
      "role": "assistant",
      "content": "您好！有什么可以帮助您的？",
      "timestamp": "2026-03-19T10:30:01"
    }
  ],
  "lastUpdated": "2026-03-19T10:30:01"
}
```

#### API响应格式
```json
{
  "success": true,
  "response": "您好！有什么可以帮助您的？",
  "sessionId": "session-123",
  "timestamp": "2026-03-19T10:30:01"
}
```

### 7.2 工具Schema格式

#### AgentScope格式
```json
{
  "type": "function",
  "function": {
    "name": "get_current_time",
    "description": "获取当前时间",
    "parameters": {
      "type": "object",
      "properties": {
        "timeZone": {
          "type": "string",
          "description": "时区ID，如Asia/Shanghai"
        },
        "format": {
          "type": "string",
          "description": "时间格式，如yyyy-MM-dd HH:mm:ss"
        }
      },
      "required": []
    }
  }
}
```

## 8. 数据关系

### 8.1 ER图

```
┌──────────────┐
│   BaseAgent  │
│ ──────────── │
│ - name       │
│ - systemPrompt
│ - llmModel   │
│ - memory     │
│ - tools      │
└──────┬───────┘
       │ 1
       │
       │ N
┌──────▼────────┐
│ Memory        │
│ ───────────── │
│ + add()       │
│ + getAll()    │
│ + getRecent() │
│ + clear()     │
└───────────────┘

┌──────────────┐
│ ToolSchema   │
│ ──────────── │
│ - name       │
│ - description
│ - parameters │
│ - toolInstance
│ - method     │
└──────────────┘
```

### 8.2 关系说明

1. **Agent → Memory**: 1对1关系
   - 每个Agent有且仅有一个Memory实例
   - Memory管理Agent的所有对话历史

2. **Agent → Tool**: 1对N关系
   - 每个Agent可以注册多个工具
   - 工具是独立的无状态对象

3. **ToolSchema → ToolParameter**: 1对N关系
   - 每个工具有多个参数
   - 参数有序且类型明确

## 9. 参考资料

- [spec.md](./spec.md) - 功能规格
- [plan.md](./plan.md) - 实施计划
- [API-Reference.md](./API-Reference.md) - API参考

---

**本文档详细描述了ReAct框架的所有数据模型，是开发和维护的重要参考资料。**
