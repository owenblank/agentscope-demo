# ReAct框架 API参考文档

## BaseAgent API

### 构造函数

```java
protected BaseAgent(
    String name,
    String systemPrompt,
    LLMModel llmModel,
    Memory memory
)
```

**参数说明**：
- `name`: Agent名称，用于标识Agent实例
- `systemPrompt`: 系统提示词，定义Agent的角色和行为
- `llmModel`: LLM模型实例，用于生成回复
- `memory`: 记忆组件，用于存储对话历史

**示例**：
```java
String systemPrompt = "你是一个智能客服助手。";
LLMModel llmModel = new DashScopeChatModel();
Memory memory = new InMemoryMemory(100);

BaseAgent agent = new CustomerServiceAgent(systemPrompt, llmModel, memory);
```

---

### 核心方法

#### chat()

```java
public String chat(String userMessage)
```

**功能**：与Agent进行对话

**参数**：
- `userMessage`: 用户消息内容

**返回值**：Agent的回复

**异常**：
- 无显式异常，内部错误会返回错误提示

**示例**：
```java
String response = agent.chat("你好");
System.out.println(response);
```

---

#### registerTool()

```java
protected void registerTool(Object tool)
```

**功能**：注册工具到Agent

**参数**：
- `tool`: 工具实例（使用@AgentTool注解的类）

**示例**：
```java
registerTool(new TimeTool());
registerTool(new CalculatorTool());
```

---

#### getHistory()

```java
public List<Msg> getHistory()
```

**功能**：获取完整的对话历史

**返回值**：消息列表（不可修改）

**示例**：
```java
List<Msg> history = agent.getHistory();
for (Msg msg : history) {
    System.out.println(msg.getRole() + ": " + msg.getContent());
}
```

---

#### clearMemory()

```java
public void clearMemory()
```

**功能**：清空Agent的记忆

**示例**：
```java
agent.clearMemory();
```

---

#### getName()

```java
public String getName()
```

**功能**：获取Agent名称

**返回值**：Agent名称字符串

---

#### getMemory()

```java
public Memory getMemory()
```

**功能**：获取记忆组件

**返回值**：Memory实例

---

#### getTools()

```java
public List<Object> getTools()
```

**功能**：获取已注册的工具列表

**返回值**：工具列表

---

## Memory API

### 接口定义

```java
public interface Memory {
    void add(Msg message);
    List<Msg> getAll();
    List<Msg> getRecent(int n);
    void clear();
    int size();
    boolean isEmpty();
}
```

---

### InMemoryMemory API

#### 构造函数

```java
public InMemoryMemory()
public InMemoryMemory(int maxMessages)
```

**参数**：
- `maxMessages`: 最大消息数量（默认100）

**示例**：
```java
Memory memory = new InMemoryMemory(100);
```

---

#### getMaxMessages()

```java
public int getMaxMessages()
```

**功能**：获取最大消息数

---

### LongTermMemory API

#### 构造函数

```java
public LongTermMemory(String sessionId, String storagePath)
```

**参数**：
- `sessionId`: 会话ID，用于区分不同会话
- `storagePath`: 存储路径，JSON文件保存位置

**示例**：
```java
Memory memory = new LongTermMemory("user-123", "./data/memory");
```

---

#### getSessionId()

```java
public String getSessionId()
```

**功能**：获取会话ID

---

#### getStoragePath()

```java
public String getStoragePath()
```

**功能**：获取存储路径

---

## AgentFactory API

### createMemory()

```java
public Memory createMemory(String sessionId, boolean useLongTermMemory)
```

**功能**：创建记忆组件

**参数**：
- `sessionId`: 会话ID
- `useLongTermMemory`: 是否使用长期记忆

**返回值**：Memory实例

**示例**：
```java
// 使用内存记忆
Memory memory1 = agentFactory.createMemory("session-1", false);

// 使用长期记忆
Memory memory2 = agentFactory.createMemory("session-2", true);
```

---

### createAgent()

```java
public BaseAgent createAgent(String agentType, String sessionId)
```

**功能**：创建Agent实例

**参数**：
- `agentType`: Agent类型（"customer-service" 或 "study-partner"）
- `sessionId`: 会话ID

**返回值**：BaseAgent实例

**支持的Agent类型**：
- `customer-service`: 客服Agent
- `study-partner`: 学习伴侣Agent

**异常**：
- `IllegalArgumentException`: 不支持的Agent类型

**示例**：
```java
BaseAgent agent = agentFactory.createAgent("customer-service", "session-123");
String response = agent.chat("查询订单");
```

---

### createCustomerServiceAgent()

```java
public BaseAgent createCustomerServiceAgent(String sessionId)
```

**功能**：创建客服Agent

---

### createStudyPartnerAgent()

```java
public BaseAgent createStudyPartnerAgent(String sessionId)
```

**功能**：创建学习伴侣Agent

---

## REST API

### POST /api/agents/chat

与Agent进行对话

**请求URL**：
```
POST http://localhost:8080/api/agents/chat
```

**请求头**：
```
Content-Type: application/json
```

**请求体**：
```json
{
  "agentType": "customer-service",
  "message": "查询订单ORD-2024-001",
  "sessionId": "test-001",
  "clearHistory": false
}
```

**请求参数**：
| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| agentType | String | 是 | Agent类型（customer-service/study-partner） |
| message | String | 是 | 用户消息 |
| sessionId | String | 否 | 会话ID（可选，自动生成） |
| clearHistory | Boolean | 否 | 是否清空历史（默认false） |

**响应体**：
```json
{
  "reply": "您的订单信息...",
  "sessionId": "test-001",
  "agentType": "customer-service",
  "agentName": "CustomerServiceAgent",
  "history": [
    {
      "role": "user",
      "content": "查询订单ORD-2024-001",
      "name": "User"
    },
    {
      "role": "assistant",
      "content": "您的订单信息...",
      "name": "CustomerServiceAgent"
    }
  ],
  "timestamp": 1710732000000,
  "success": true,
  "error": null
}
```

**响应字段**：
| 字段 | 类型 | 说明 |
|------|------|------|
| reply | String | Agent回复 |
| sessionId | String | 会话ID |
| agentType | String | Agent类型 |
| agentName | String | Agent名称 |
| history | Array | 对话历史 |
| timestamp | Long | 时间戳 |
| success | Boolean | 是否成功 |
| error | String | 错误信息（失败时） |

---

### GET /api/agents/types

获取支持的Agent类型列表

**请求URL**：
```
GET http://localhost:8080/api/agents/types
```

**响应体**：
```json
[
  {
    "type": "customer-service",
    "name": "智能客服助手",
    "description": "处理订单查询、产品咨询、售后支持"
  },
  {
    "type": "study-partner",
    "name": "学习伴侣",
    "description": "提供个性化学习体验，支持知识讲解和练习"
  }
]
```

---

### DELETE /api/agents/history

清空会话历史

**请求URL**：
```
DELETE http://localhost:8080/api/agents/history?agentType=customer-service&sessionId=test-001
```

**查询参数**：
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| agentType | String | 是 | Agent类型 |
| sessionId | String | 是 | 会话ID |

**响应体**：
```json
{
  "sessionId": "test-001",
  "agentType": "customer-service",
  "agentName": "CustomerServiceAgent",
  "reply": "会话历史已清空",
  "timestamp": 1710732000000,
  "success": true
}
```

---

### GET /api/agents/health

健康检查

**请求URL**：
```
GET http://localhost:8080/api/agents/health
```

**响应体**：
```json
{
  "status": "UP",
  "service": "AgentScope Demo",
  "timestamp": 1710732000000
}
```

---

## 配置API

### application.yml配置

```yaml
server:
  port: 8080

dashscope:
  api-key: ${DASHSCOPE_API_KEY:your-api-key}
  model: qwen-max
  temperature: 0.7
  max-tokens: 2000

agent:
  memory:
    max-messages: 100
    storage-path: ./data/memory
  tools:
    time-enabled: true
    calculator-enabled: true
    weather-enabled: true
    customer-service-enabled: true
    study-enabled: true

logging:
  level:
    com.paic.pafa.agentscope: DEBUG
    io.agentscope: DEBUG
```

### 配置属性映射

```java
@ConfigurationProperties(prefix = "dashscope")
public static class DashScopeProperties {
    private String apiKey;
    private String model = "qwen-max";
    private Double temperature = 0.7;
    private Integer maxTokens = 2000;
}

@ConfigurationProperties(prefix = "agent.memory")
public static class MemoryConfig {
    private int maxMessages = 100;
    private String storagePath = "./data/memory";
}
```

---

## 错误码

### HTTP状态码

| 状态码 | 说明 |
|--------|------|
| 200 | 成功 |
| 400 | 请求参数错误 |
| 500 | 服务器内部错误 |

### 错误响应示例

```json
{
  "success": false,
  "error": "agentType不能为空",
  "timestamp": 1710732000000
}
```

---

## 工具注解API

### @AgentTool

用于标记工具方法

```java
@AgentTool(name = "tool_name")
public String toolMethod(
    @ToolParam(description = "参数说明")
    String param
)
```

**属性**：
- `name`: 工具名称（必填）

---

### @ToolParam

用于标记工具参数

**属性**：
- `description`: 参数描述（建议填写）

---

## 消息API

### Msg类

```java
public class Msg {
    private String role;      // 角色：system/user/assistant
    private String content;   // 消息内容
    private String name;      // 名称（可选）
}
```

**使用示例**：
```java
Msg msg = new Msg();
msg.setRole("user");
msg.setContent("你好");
msg.setName("User");

memory.add(msg);
```

---

## 使用示例

### 完整示例

```java
// 1. 创建AgentFactory
AgentFactory agentFactory = new AgentFactory(llmModel, properties);

// 2. 创建Agent
BaseAgent agent = agentFactory.createCustomerServiceAgent("session-123");

// 3. 进行对话
String response1 = agent.chat("查询订单ORD-2024-001");
String response2 = agent.chat("帮我查一下物流");

// 4. 获取历史
List<Msg> history = agent.getHistory();

// 5. 清空记忆
agent.clearMemory();
```

### REST API调用示例

```bash
# 对话
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "查询订单ORD-2024-001",
    "sessionId": "test-001"
  }'

# 清空历史
curl -X DELETE "http://localhost:8080/api/agents/history?agentType=customer-service&sessionId=test-001"

# 健康检查
curl http://localhost:8080/api/agents/health
```
