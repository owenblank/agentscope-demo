# 智能客服Agent技术实施计划

## 文档信息
- **文档编号**: SDD-004-PLAN
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 技术架构

### 1.1 整体架构

```
┌─────────────────────────────────────────────────────┐
│         CustomerServiceAgent                        │
│  ┌───────────────────────────────────────────────┐  │
│  │  继承自BaseAgent                               │  │
│  │  - name: "CustomerServiceAgent"                │  │
│  │  - systemPrompt: 客服系统提示词                │  │
│  │  - llmModel: DashScope模型                     │  │
│  │  - memory: LongTermMemory                      │  │
│  └───────────────────────────────────────────────┘  │
│                      │                              │
│         registerTool()                            │
│                      │                              │
│         ┌─────────────┴──────────────┐            │
│         │                            │            │
│    ┌────▼────┐  ┌──────────┐  ┌─────▼──────┐    │
│    │TimeTool │  │Calculator│  │Customer   │    │
│    │         │  │Tool      │  │ServiceTool│    │
│    └─────────┘  └──────────┘  └────────────┘    │
└─────────────────────────────────────────────────────┘
```

### 1.2 技术栈

**核心框架**:
- AgentScope 1.0.9
- Spring Boot 3.2.0
- Java 17

**LLM服务**:
- DashScope qwen-max
- 支持工具调用
- 流式响应

**数据存储**:
- 内存模拟数据库
- JSON文件持久化

## 2. 实施步骤

### 2.1 Phase 1: Agent基础实现（已完成）

#### 任务1.1: 创建Agent类
```java
@Component
public class CustomerServiceAgent extends BaseAgent {

    public CustomerServiceAgent(
        LLMModel llmModel,
        Memory memory
    ) {
        super(
            "CustomerServiceAgent",
            loadSystemPrompt(),
            llmModel,
            memory
        );

        // 注册工具
        registerTool(new TimeTool());
        registerTool(new CalculatorTool());
        registerTool(new CustomerServiceTool());
    }
}
```

#### 任务1.2: 加载系统提示词
```java
private String loadSystemPrompt() {
    try {
        Resource resource = new ClassPathResource(
            "prompts/customer-service-prompt.md"
        );
        return new String(resource.getInputStream().readAllBytes());
    } catch (IOException e) {
        return getDefaultPrompt();
    }
}
```

**验收标准**:
- ✅ Agent类正确继承BaseAgent
- ✅ 系统提示词加载成功
- ✅ 工具注册完成

### 2.2 Phase 2: 客服工具实现（已完成）

#### 任务2.1: 创建数据模型
```java
public class Order {
    private String id;
    private String productName;
    private double amount;
    private String status;
    private LocalDateTime createTime;
    // getter和setter
}

public class Product {
    private String id;
    private String name;
    private String category;
    private double price;
    private String description;
    // getter和setter
}
```

#### 任务2.2: 实现客服工具
```java
@Slf4j
public class CustomerServiceTool {

    @AgentTool(name = "query_order")
    public String queryOrder(
        @ToolParam(description = "订单号，如ORD-2024-001")
        String orderId
    ) {
        Order order = orderDatabase.get(orderId);
        if (order == null) {
            return "未找到订单: " + orderId;
        }

        return String.format(
            "订单号: %s, 产品: %s, 金额: %.2f元, 状态: %s",
            order.getId(), order.getProductName(),
            order.getAmount(), order.getStatus()
        );
    }

    // 其他工具方法...
}
```

**验收标准**:
- ✅ 所有客服工具实现
- ✅ 模拟数据完整
- ✅ 工具注解正确

### 2.3 Phase 3: 系统提示词优化（已完成）

#### 任务3.1: 设计系统提示词
```markdown
你是一个专业、友好、高效的智能客服助手，服务于XX电商平台。

你的职责是：
1. 帮助用户查询订单信息
2. 解答产品相关问题
3. 提供物流跟踪服务
4. 处理售后问题

服务规范：
- 使用礼貌用语（您好、请、谢谢）
- 避免专业术语，通俗易懂
- 及时回应，不推诿
- 遇到无法解决的问题，建议联系人工客服
```

#### 任务3.2: 工作流程定义
```markdown
当用户咨询时，请遵循以下流程：

1. 问候与理解
   - 热情问候用户
   - 仔细理解需求
   - 识别关键信息

2. 信息确认
   - 礼貌询问缺失信息
   - 确认具体需求

3. 工具调用
   - 调用相应工具
   - 准确传递参数
   - 解读结果

4. 答复与建议
   - 清晰回答
   - 提供建议
   - 询问其他需求
```

**验收标准**:
- ✅ 提示词结构清晰
- ✅ 角色定义明确
- ✅ 工作流程合理

### 2.4 Phase 4: REST API集成（已完成）

#### 任务4.1: AgentFactory配置
```java
@Component
public class AgentFactory {

    private final Map<String, BaseAgent> agents = new ConcurrentHashMap<>();

    public BaseAgent createAgent(String type) {
        switch (type) {
            case "customer-service":
                return new CustomerServiceAgent(
                    llmModel,
                    memoryManager.getMemory("customer-service")
                );
            default:
                throw new IllegalArgumentException("Unknown type: " + type);
        }
    }
}
```

#### 任务4.2: 配置文件
```yaml
agentscope:
  dashscope:
    api-key: ${DASHSCOPE_API_KEY}
    model: qwen-max

  memory:
    type: long-term
    max-messages: 100
    storage-path: ./data/memory/customer-service

  tool:
    time-enabled: true
    calculator-enabled: true
```

**验收标准**:
- ✅ Agent正确注册
- ✅ 配置加载成功
- ✅ API可访问

### 2.5 Phase 5: 测试和文档（已完成）

#### 任务5.1: 单元测试
```java
@SpringBootTest
class CustomerServiceAgentTest {

    @Autowired
    private CustomerServiceAgent agent;

    @Test
    void testOrderQuery() {
        String response = agent.chat("帮我查订单ORD-2024-001");
        assertNotNull(response);
        assertTrue(response.contains("订单"));
    }

    @Test
    void testProductQuery() {
        String response = agent.chat("耳机怎么样？");
        assertNotNull(response);
        assertTrue(response.contains("耳机"));
    }
}
```

#### 任务5.2: 集成测试
```java
@SpringBootTest
@AutoConfigureMockMvc
class CustomerServiceIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testChatAPI() throws Exception {
        String request = """
            {
              "agentType": "customer-service",
              "message": "你好"
            }
            """;

        mockMvc.perform(post("/api/agents/chat")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));
    }
}
```

**验收标准**:
- ✅ 所有测试通过
- ✅ 测试覆盖率≥80%
- ✅ 文档完整

## 3. 技术细节

### 3.1 订单查询实现

**数据结构**:
```java
private final Map<String, Order> orderDatabase = new HashMap<>();

public CustomerServiceTool() {
    // 初始化模拟数据
    Order order1 = new Order();
    order1.setId("ORD-2024-001");
    order1.setProductName("无线蓝牙耳机");
    order1.setAmount(299.0);
    order1.setStatus("已发货");
    order1.setCreateTime(LocalDateTime.now().minusDays(3));

    orderDatabase.put(order1.getId(), order1);
}
```

**查询逻辑**:
```java
@AgentTool(name = "query_order")
public String queryOrder(String orderId) {
    log.info("查询订单: {}", orderId);

    Order order = orderDatabase.get(orderId);
    if (order == null) {
        return "抱歉，未找到订单: " + orderId;
    }

    return String.format(
        "找到订单信息：\n" +
        "订单号：%s\n" +
        "产品：%s\n" +
        "金额：%.2f元\n" +
        "状态：%s\n" +
        "下单时间：%s",
        order.getId(),
        order.getProductName(),
        order.getAmount(),
        order.getStatus(),
        order.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    );
}
```

### 3.2 产品咨询实现

**产品数据库**:
```java
private final Map<String, Product> productDatabase = new HashMap<>();

public CustomerServiceTool() {
    Product product1 = new Product();
    product1.setId("PROD-001");
    product1.setName("无线蓝牙耳机");
    product1.setCategory("电子产品");
    product1.setPrice(299.0);
    product1.setDescription("蓝牙5.0，续航8小时，降噪功能");

    productDatabase.put(product1.getId(), product1);
}
```

**查询逻辑**:
```java
@AgentTool(name = "query_product")
public String queryProduct(String productId) {
    log.info("查询产品: {}", productId);

    Product product = productDatabase.get(productId);
    if (product == null) {
        return "抱歉，未找到产品: " + productId;
    }

    return String.format(
        "产品信息：\n" +
        "产品ID：%s\n" +
        "产品名称：%s\n" +
        "类别：%s\n" +
        "价格：%.2f元\n" +
        "产品描述：%s",
        product.getId(),
        product.getName(),
        product.getCategory(),
        product.getPrice(),
        product.getDescription()
    );
}
```

### 3.3 物流查询实现

**物流数据**:
```java
private final Map<String, Logistics> logisticsDatabase = new HashMap<>();

public CustomerServiceTool() {
    Logistics logistics1 = new Logistics();
    logistics1.setOrderId("ORD-2024-001");
    logistics1.setCarrier("顺丰速运");
    logistics1.setTrackingNumber("SF1234567890");
    logistics1.setHistory(Arrays.asList(
        "已下单",
        "已揽收",
        "运输中",
        "派送中"
    ));

    logisticsDatabase.put(logistics1.getOrderId(), logistics1);
}
```

**查询逻辑**:
```java
@AgentTool(name = "query_logistics")
public String queryLogistics(String orderId) {
    log.info("查询物流: {}", orderId);

    Logistics logistics = logisticsDatabase.get(orderId);
    if (logistics == null) {
        return "抱歉，未找到物流信息: " + orderId;
    }

    return String.format(
        "物流信息：\n" +
        "订单号：%s\n" +
        "承运商：%s\n" +
        "运单号：%s\n" +
        "物流状态：%s\n" +
        "物流轨迹：%s",
        logistics.getOrderId(),
        logistics.getCarrier(),
        logistics.getTrackingNumber(),
        logistics.getHistory().get(logistics.getHistory().size() - 1),
        String.join(" → ", logistics.getHistory())
    );
}
```

### 3.4 售后服务实现

**退换货政策**:
```java
private final Map<String, String> returnPolicies = new HashMap<>();

public CustomerServiceTool() {
    returnPolicies.put("电子产品",
        "电子产品退换货政策：\n" +
        "1. 7天无理由退货（未拆封）\n" +
        "2. 15天质量问题换货\n" +
        "3. 一年质保");

    returnPolicies.put("服装",
        "服装退换货政策：\n" +
        "1. 7天无理由退货\n" +
        "2. 15天尺寸不合适换货");
}
```

**政策查询**:
```java
@AgentTool(name = "query_return_policy")
public String queryReturnPolicy(String productType) {
    log.info("查询退换货政策: {}", productType);

    String policy = returnPolicies.get(productType);
    if (policy == null) {
        return "通用退换货政策：7天无理由退货，具体请联系客服";
    }

    return policy;
}
```

**工单创建**:
```java
private int ticketCounter = 1000;

@AgentTool(name = "create_support_ticket")
public String createSupportTicket(
    @ToolParam(description = "订单号")
    String orderId,

    @ToolParam(description = "问题类型")
    String issueType,

    @ToolParam(description = "问题描述")
    String description
) {
    log.info("创建售后工单: orderId={}, type={}", orderId, issueType);

    String ticketId = "TKT-" + (++ticketCounter);

    SupportTicket ticket = new SupportTicket();
    ticket.setId(ticketId);
    ticket.setOrderId(orderId);
    ticket.setIssueType(issueType);
    ticket.setDescription(description);
    ticket.setStatus("待处理");
    ticket.setCreateTime(LocalDateTime.now());

    ticketDatabase.put(ticketId, ticket);

    return String.format(
        "售后工单已创建：\n" +
        "工单号：%s\n" +
        "订单号：%s\n" +
        "问题类型：%s\n" +
        "状态：%s\n" +
        "我们会尽快处理，请耐心等待",
        ticket.getId(),
        ticket.getOrderId(),
        ticket.getIssueType(),
        ticket.getStatus()
    );
}
```

## 4. 性能优化

### 4.1 响应时间优化

**目标**: API响应 < 3秒

**措施**:
1. 预加载常用数据
2. 优化工具执行
3. 使用缓存

**实现**:
```java
@PostConstruct
public void initData() {
    // 预加载数据到内存
    loadOrderData();
    loadProductData();
    loadLogisticsData();
}
```

### 4.2 并发处理优化

**配置**:
```yaml
spring:
  task:
    execution:
      pool:
        core-size: 10
        max-size: 50
        queue-capacity: 100
```

**异步工具**:
```java
@Async
public CompletableFuture<String> queryOrderAsync(String orderId) {
    return CompletableFuture.supplyAsync(() -> queryOrder(orderId));
}
```

## 5. 监控和日志

### 5.1 日志配置

```yaml
logging:
  level:
    com.paic.pafa.agentscope.agent: DEBUG
    com.paic.pafa.agentscope.tool: DEBUG

  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

### 5.2 监控指标

```java
@Component
public class CustomerServiceMonitor {

    private final MeterRegistry meterRegistry;

    public void recordQuery(String orderId, long duration) {
        Timer.builder("customer.order.query")
            .tag("status", "success")
            .register(meterRegistry)
            .record(duration, TimeUnit.MILLISECONDS);
    }
}
```

## 6. 部署配置

### 6.1 环境变量

```bash
export DASHSCOPE_API_KEY=your-api-key
export SPRING_PROFILES_ACTIVE=prod
```

### 6.2 应用配置

```yaml
server:
  port: 8080

spring:
  application:
    name: customer-service-agent

  jackson:
    time-zone: GMT+8
    date-format: yyyy-MM-dd HH:mm:ss
```

## 7. 时间计划

| 阶段 | 任务 | 计划时间 | 实际时间 | 状态 |
|------|------|----------|----------|------|
| Phase 1 | Agent基础实现 | 0.5天 | 0.5天 | ✅ |
| Phase 2 | 客服工具实现 | 1天 | 1天 | ✅ |
| Phase 3 | 系统提示词优化 | 0.5天 | 0.5天 | ✅ |
| Phase 4 | REST API集成 | 1天 | 1天 | ✅ |
| Phase 5 | 测试和文档 | 1天 | 1天 | ✅ |

**总计**: 4天（实际完成）

## 8. 风险管理

### 8.1 技术风险

**风险1: 模拟数据不足**
- **影响**: 中
- **应对**: 丰富模拟数据，考虑连接真实数据库

**风险2: LLM理解偏差**
- **影响**: 高
- **应对**: 优化系统提示词，增加示例

### 8.2 业务风险

**风险1: 客户满意度**
- **影响**: 高
- **应对**: 定期收集反馈，持续优化

**风险2: 响应时间**
- **影响**: 中
- **应对**: 性能监控，及时优化

## 9. 参考资料

- [spec.md](./spec.md) - 功能规格
- [README.md](./README.md) - 总体设计
- [customer-service-prompt.md](../../src/main/resources/prompts/customer-service-prompt.md) - 系统提示词

---

**本实施计划指导智能客服Agent的技术实现，确保所有开发活动有序进行。**
