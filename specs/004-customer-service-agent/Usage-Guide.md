# 客服Agent使用指南

## 1. 快速开始

### 1.1 启动服务

```bash
# 设置API密钥
export DASHSCOPE_API_KEY=your-api-key

# 启动服务
mvn spring-boot:run
```

### 1.2 基本使用

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "你好",
    "sessionId": "test-001"
  }'
```

## 2. 功能详解

### 2.1 订单查询

#### 查询单个订单

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "查询订单ORD-2024-001",
    "sessionId": "test-001"
  }'
```

**预期回复**：
```
【订单信息】
订单号: ORD-2024-001
产品: 无线蓝牙耳机
数量: 1
金额: ¥299.00
状态: 已发货
下单时间: 2024-03-15 10:30
预计送达: 2024-03-18
```

#### 查询订单物流

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "帮我查一下订单ORD-2024-001的物流",
    "sessionId": "test-001"
  }'
```

### 2.2 产品咨询

#### 查询产品信息

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "PROD-001这个产品怎么样？",
    "sessionId": "test-002"
  }'
```

**预期回复**：
```
【产品信息】
产品ID: PROD-001
产品名称: 无线蓝牙耳机
价格: ¥299.00
库存: 500
描述: 高品质音质，主动降噪，30小时续航
评分: 4.5/5.0
```

#### 价格计算

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "买3个PROD-002多少钱？",
    "sessionId": "test-003"
  }'
```

### 2.3 退换货咨询

#### 查询退换货政策

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "电子产品怎么退货？",
    "sessionId": "test-004"
  }'
```

**预期回复**：
```
【电子产品退换货政策】
电子产品支持7天无理由退货，15天换货。
需保证产品包装完好，配件齐全。

请问您要退的是什么产品呢？
```

### 2.4 售后服务

#### 创建售后工单

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "我收到的产品有质量问题，订单号是ORD-2024-001",
    "sessionId": "test-005"
  }'
```

**预期回复**：
```
很抱歉听到这个消息。让我为您创建售后工单。

【售后工单已创建】
工单号: TKT-1234567890
关联订单: ORD-2024-001
问题类型: 质量问题
客服将在24小时内与您联系

请您保持电话畅通，我们的客服会尽快联系您处理。
```

## 3. 多轮对话示例

### 3.1 订单查询流程

```bash
# 第1轮：查询订单
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"customer-service","message":"查询订单ORD-2024-001","sessionId":"demo-001"}'

# 第2轮：查询物流（保持上下文）
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"customer-service","message":"帮我查一下物流","sessionId":"demo-001"}'

# 第3轮：确认收货
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"customer-service","message":"收到了，谢谢","sessionId":"demo-001"}'
```

### 3.2 售后处理流程

```bash
# 第1轮：报告问题
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"customer-service","message":"产品有质量问题","sessionId":"demo-002"}'

# 第2轮：提供订单号
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"customer-service","message":"订单号是ORD-2024-002","sessionId":"demo-002"}'

# 第3轮：描述问题
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"customer-service","message":"耳机左耳没有声音","sessionId":"demo-002"}'
```

## 4. 高级用法

### 4.1 自定义客服Agent

```java
/**
 * 自定义客服Agent
 */
public class CustomCustomerServiceAgent extends BaseAgent {

    public CustomCustomerServiceAgent(
        String systemPrompt,
        LLMModel llmModel,
        Memory memory
    ) {
        super("CustomCustomerServiceAgent", systemPrompt, llmModel, memory);

        // 注册自定义工具
        registerTool(new TimeTool());
        registerTool(new CalculatorTool());
        registerTool(new CustomServiceTool());
    }

    /**
     * 自定义工具
     */
    public static class CustomServiceTool {

        @AgentTool(name = "vip_benefit_query")
        public String queryVipBenefit(String userId) {
            // 查询VIP权益
            return "【VIP权益】\n" +
                   "积分: 1000\n" +
                   "优惠券: 3张\n" +
                   "免费配送: 已开通";
        }
    }
}
```

### 4.2 集成真实系统

```java
/**
 * 集成真实订单系统
 */
public class RealOrderService {

    private final OrderApiClient orderApiClient;

    @AgentTool(name = "query_real_order")
    public String queryRealOrder(String orderId) {
        try {
            // 调用真实API
            Order order = orderApiClient.getOrder(orderId);

            return String.format(
                "【订单信息】\n" +
                "订单号: %s\n" +
                "产品: %s\n" +
                "状态: %s\n" +
                "金额: ¥%.2f",
                order.getId(),
                order.getProductName(),
                order.getStatus(),
                order.getAmount()
            );

        } catch (ApiException e) {
            log.error("查询订单失败", e);
            return "查询订单失败：" + e.getMessage();
        }
    }
}
```

### 4.3 批量操作

```java
/**
 * 批量查询工具
 */
public class BatchQueryTool {

    @AgentTool(name = "batch_query_orders")
    public String batchQueryOrders(List<String> orderIds) {
        StringBuilder result = new StringBuilder();
        result.append("【批量订单查询】\n\n");

        for (String orderId : orderIds) {
            try {
                Order order = orderService.get(orderId);
                result.append(formatOrder(order)).append("\n\n");
            } catch (Exception e) {
                result.append(String.format("订单 %s 查询失败: %s\n\n",
                    orderId, e.getMessage()));
            }
        }

        return result.toString();
    }
}
```

## 5. 配置优化

### 5.1 调整记忆容量

```yaml
# application.yml
agent:
  memory:
    max-messages: 200  # 增加到200条，支持更长的对话
```

### 5.2 自定义提示词

创建 `src/main/resources/prompts/custom-service-prompt.md`:

```markdown
# 自定义客服助手

## 角色定义
你是XX公司的高级客服专员，专注于为客户提供优质服务。

## 服务标准
- 响应时间：30秒内
- 解决率：首次解决率≥90%
- 满意度：客户满意度≥4.5/5.0

## 品牌特色
- 专业：熟悉所有产品细节
- 贴心：主动预判客户需求
- 高效：快速解决问题

## 可用工具
（列出所有可用工具）
```

### 5.3 添加业务规则

```java
/**
 * 业务规则引擎
 */
public class BusinessRuleEngine {

    @AgentTool(name = "check_return_eligibility")
    public String checkReturnEligibility(String orderId, String reason) {
        Order order = orderService.get(orderId);

        // 规则1：检查时间
        if (order.getDaysSinceDelivery() > 7) {
            return "抱歉，已超过7天退货期限";
        }

        // 规则2：检查产品类型
        if (order.getProductType().equals("custom")) {
            return "定制产品不支持退货";
        }

        // 规则3：检查商品状态
        if (!order.isProductIntact()) {
            return "商品包装已拆封，不支持退货";
        }

        return "您符合退货条件，可以申请退货";
    }
}
```

## 6. 监控和分析

### 6.1 对话质量监控

```java
/**
 * 对话质量监控
 */
@Slf4j
public class QualityMonitor {

    private final MeterRegistry meterRegistry;

    public void monitorConversation(BaseAgent agent, String sessionId) {
        // 监控对话轮次
        int turns = agent.getHistory().size() / 2;
        meterRegistry.gauge("conversation.turns",
            Tags.of("session", sessionId), turns);

        // 监控响应时间
        Timer timer = Timer.builder("conversation.response.time")
            .tag("session", sessionId)
            .register(meterRegistry);

        // 监控解决率
        if (isResolved(agent.getHistory())) {
            meterRegistry.counter("conversation.resolved").increment();
        }
    }

    private boolean isResolved(List<Msg> history) {
        // 检查最后一条用户消息是否包含感谢等表示解决的词汇
        if (history.isEmpty()) return false;

        Msg lastMsg = history.get(history.size() - 1);
        String content = lastMsg.getContent().toLowerCase();

        return content.contains("谢谢") ||
               content.contains("好的") ||
               content.contains("解决了");
    }
}
```

### 6.2 常见问题分析

```java
/**
 * 常见问题分析
 */
public class FAQAnalyzer {

    private final Map<String, AtomicInteger> questionCounts = new ConcurrentHashMap<>();

    public void analyzeQuestion(String userMessage) {
        // 提取关键词
        String keyword = extractKeyword(userMessage);
        questionCounts.computeIfAbsent(keyword, k -> new AtomicInteger())
            .incrementAndGet();
    }

    public List<String> getTopQuestions(int n) {
        return questionCounts.entrySet().stream()
            .sorted(Map.Entry.<String, AtomicInteger>comparingByValue(
                Comparator.comparingInt(AtomicInteger::get)).reversed())
            .limit(n)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }

    private String extractKeyword(String message) {
        // 简单的关键词提取
        if (message.contains("订单")) return "订单查询";
        if (message.contains("退货")) return "退换货";
        if (message.contains("产品")) return "产品咨询";
        return "其他";
    }
}
```

## 7. 测试技巧

### 7.1 单元测试

```java
@SpringBootTest
class CustomerServiceAgentTest {

    @Autowired
    private AgentFactory agentFactory;

    @Test
    void testOrderQuery() {
        BaseAgent agent = agentFactory.createCustomerServiceAgent("test-001");

        String response = agent.chat("查询订单ORD-2024-001");

        assertNotNull(response);
        assertTrue(response.contains("订单号"));
        assertTrue(response.contains("ORD-2024-001"));
    }

    @Test
    void testMultiTurnConversation() {
        BaseAgent agent = agentFactory.createCustomerServiceAgent("test-002");

        // 第1轮
        String response1 = agent.chat("查询订单ORD-2024-001");
        assertTrue(response1.contains("已发货"));

        // 第2轮
        String response2 = agent.chat("帮我查一下物流");
        assertTrue(response2.contains("物流"));

        // 验证上下文保持
        assertEquals(4, agent.getHistory().size());  // 系统提示词+3条消息
    }
}
```

### 7.2 压力测试

```java
@SpringBootTest
@AutoConfigureMockMvc
class CustomerServiceLoadTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testConcurrentRequests() throws InterruptedException {
        int threadCount = 10;
        int requestsPerThread = 100;
        CountDownLatch latch = new CountDownLatch(threadCount);

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < requestsPerThread; j++) {
                        mockMvc.perform(post("/api/agents/chat")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                ChatRequest.builder()
                                    .agentType("customer-service")
                                    .message("你好")
                                    .sessionId(UUID.randomUUID().toString())
                                    .build()
                            )))
                            .andExpect(status().isOk());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await(60, TimeUnit.SECONDS);
        executor.shutdown();
    }
}
```

## 8. 故障排除

### 8.1 常见问题

#### 问题1：Agent不记得之前的对话

**原因**：使用了InMemoryMemory，会话结束后记忆丢失

**解决**：
```java
// 使用长期记忆
Memory memory = new LongTermMemory(sessionId, "./data/memory");
```

#### 问题2：工具调用失败

**原因**：工具未注册或参数错误

**解决**：
```java
// 确保工具已注册
public CustomerServiceAgent(...) {
    super(...);
    registerTool(new CustomerServiceTool());  // 检查工具注册
}

// 检查工具参数
@AgentTool(name = "query_order")
public String queryOrder(String orderId) {
    if (orderId == null) {
        return "请提供订单号";  // 参数验证
    }
    // ...
}
```

#### 问题3：响应速度慢

**原因**：LLM调用耗时或记忆数据过多

**解决**：
```yaml
# 减少上下文长度
dashscope:
  max-tokens: 1000  # 降低max-tokens

agent:
  memory:
    max-messages: 50  # 减少记忆容量
```

### 8.2 调试技巧

```java
/**
 * 调试工具
 */
public class DebugTool {

    @AgentTool(name = "debug_show_history")
    public String showHistory(BaseAgent agent) {
        StringBuilder sb = new StringBuilder();
        sb.append("【对话历史】\n\n");

        for (Msg msg : agent.getHistory()) {
            sb.append(String.format("[%s] %s: %s\n\n",
                msg.getName(),
                msg.getRole(),
                msg.getContent()
            ));
        }

        return sb.toString();
    }

    @AgentTool(name = "debug_show_memory_info")
    public String showMemoryInfo(BaseAgent agent) {
        Memory memory = agent.getMemory();

        return String.format(
            "【记忆信息】\n" +
            "类型: %s\n" +
            "大小: %d\n" +
            "是否为空: %s",
            memory.getClass().getSimpleName(),
            memory.size(),
            memory.isEmpty()
        );
    }
}
```

## 9. 最佳实践

### 9.1 提示词优化

1. **明确角色定位**
```markdown
你是一个专业的智能客服助手，专注于为客户提供优质服务。
```

2. **列出可用工具**
```markdown
## 可用工具
- query_order: 查询订单信息（需要订单号）
- query_product: 查询产品信息（需要产品ID）
```

3. **提供对话示例**
```markdown
## 示例对话
**用户**：查询订单ORD-2024-001
**助手**：[使用query_order工具查询]
        您好，我帮您查询了订单...
```

### 9.2 性能优化

1. **使用缓存**
```java
private final Cache<String, String> orderCache =
    Caffeine.newBuilder()
        .maximumSize(1000)
        .expireAfterWrite(5, TimeUnit.MINUTES)
        .build();
```

2. **批量操作**
```java
// 批量查询比单个查询效率高
public String batchQueryOrders(List<String> orderIds) {
    return orderService.batchQuery(orderIds);
}
```

3. **异步处理**
```java
@Async
public Future<String> asyncQueryOrder(String orderId) {
    String result = orderService.query(orderId);
    return new AsyncResult<>(result);
}
```

## 10. 扩展方向

### 10.1 功能扩展

- [ ] 支持语音交互
- [ ] 集成真实CRM系统
- [ ] 支持多语言
- [ ] 情感识别和应对

### 10.2 智能化提升

- [ ] 意图识别优化
- [ ] 自动问题分类
- [ ] 知识库扩展
- [ ] 学习用户偏好

---

通过本指南，您应该能够：
1. 快速上手客服Agent
2. 处理常见客服场景
3. 集成真实系统
4. 优化性能和质量
5. 排查和解决问题
