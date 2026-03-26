# ReAct框架最佳实践

## 1. Agent设计原则

### 1.1 单一职责原则

每个Agent应该专注于一个特定领域：

```java
// ✅ 好的设计
public class CustomerServiceAgent extends BaseAgent {
    // 专注于客服场景
}

public class StudyPartnerAgent extends BaseAgent {
    // 专注于教育场景
}

// ❌ 不好的设计
public class EverythingAgent extends BaseAgent {
    // 试图处理所有场景，职责不清晰
}
```

### 1.2 提示词设计

#### 清晰定义角色

```markdown
# ✅ 好的提示词
# 角色定义
你是一个专业的智能客服助手，为用户提供友好、高效、专业的客户服务。

# 核心职责
1. 理解用户需求
2. 提供准确信息
3. 问题解决
4. 友好沟通

# ❌ 不好的提示词
你是一个助手，帮用户做事。
```

#### 提供具体示例

```markdown
## 示例对话

**用户**：帮我查一下订单ORD-2024-001
**助手**：[使用query_order工具查询]
        您好，我帮您查询了订单...
```

### 1.3 工具注册

#### 按需注册工具

```java
// ✅ 好的做法：只注册相关工具
public class CustomerServiceAgent extends BaseAgent {
    public CustomerServiceAgent(...) {
        super(...);
        registerTool(new TimeTool());
        registerTool(new CustomerServiceTool());
        // 不需要StudyTool
    }
}

// ❌ 不好的做法：注册所有工具
public class CustomerServiceAgent extends BaseAgent {
    public CustomerServiceAgent(...) {
        super(...);
        registerTool(new TimeTool());
        registerTool(new CalculatorTool());
        registerTool(new WeatherTool());
        registerTool(new CustomerServiceTool());
        registerTool(new StudyTool());  // 不相关！
    }
}
```

## 2. 记忆管理最佳实践

### 2.1 选择合适的记忆类型

#### InMemoryMemory适用场景

```java
// ✅ 适合：短对话、临时会话
Memory memory = new InMemoryMemory(100);
BaseAgent agent = new CustomerServiceAgent(prompt, model, memory);
```

**适用场景**：
- 单次咨询
- 不需要保持上下文
- 快速响应
- 内存敏感环境

#### LongTermMemory适用场景

```java
// ✅ 适合：长期学习、多轮对话
Memory memory = new LongTermMemory("user-123", "./data/memory");
BaseAgent agent = new StudyPartnerAgent(prompt, model, memory);
```

**适用场景**：
- 需要会话恢复
- 长期学习跟踪
- 用户历史分析
- 跨会话上下文

### 2.2 设置合理的记忆容量

```java
// ✅ 好的做法：根据场景调整容量
// 短对话：50条
Memory shortTerm = new InMemoryMemory(50);

// 标准对话：100条
Memory standard = new InMemoryMemory(100);

// 长对话：200条
Memory longTerm = new InMemoryMemory(200);

// ❌ 不好的做法：容量过大或过小
Memory tooSmall = new InMemoryMemory(5);   // 太小
Memory tooLarge = new InMemoryMemory(10000); // 太大
```

### 2.3 定期清理记忆

```java
// ✅ 好的做法：定期清理
public class SessionManager {
    private final Map<String, BaseAgent> sessions = new HashMap<>();

    @Scheduled(cron = "0 0 2 * * ?") // 每天凌晨2点
    public void cleanupOldSessions() {
        // 清理超过24小时的会话
        sessions.entrySet().removeIf(entry -> {
            long lastActivity = getLastActivityTime(entry.getKey());
            return lastActivity < System.currentTimeMillis() - 86400000;
        });
    }
}
```

## 3. 工具开发最佳实践

### 3.1 工具设计原则

#### 无状态设计

```java
// ✅ 好的设计：无状态
@Slf4j
public class CalculatorTool {
    @AgentTool(name = "add")
    public double add(double a, double b) {
        return a + b;
    }
}

// ❌ 不好的设计：有状态
public class CalculatorTool {
    private double result;  // 状态！

    @AgentTool(name = "add")
    public double add(double a, double b) {
        result = a + b;
        return result;
    }
}
```

#### 完整的参数验证

```java
// ✅ 好的设计：完整验证
@AgentTool(name = "query_order")
public String queryOrder(String orderId) {
    // 验证参数
    if (orderId == null || orderId.trim().isEmpty()) {
        return "请提供订单号";
    }

    // 验证格式
    if (!orderId.matches("ORD-\\d{4}-\\d{3}")) {
        return "订单号格式不正确，应为：ORD-YYYY-NNN";
    }

    // 处理业务逻辑
    // ...
}

// ❌ 不好的设计：缺少验证
@AgentTool(name = "query_order")
public String queryOrder(String orderId) {
    // 直接使用，可能导致错误
    return orderDatabase.get(orderId).toString();
}
```

#### 完善的错误处理

```java
// ✅ 好的设计：完善的错误处理
@AgentTool(name = "divide")
public double divide(double a, double b) {
    try {
        if (b == 0) {
            log.error("除数不能为0");
            throw new ArithmeticException("除数不能为0");
        }
        return a / b;
    } catch (Exception e) {
        log.error("计算失败", e);
        throw e;
    }
}
```

### 3.2 工具命名规范

#### 使用清晰的工具名

```java
// ✅ 好的命名：清晰明确
@AgentTool(name = "get_current_time")
@AgentTool(name = "query_order")
@AgentTool(name = "calculate_total")

// ❌ 不好的命名：模糊不清
@AgentTool(name = "time")
@AgentTool(name = "order")
@AgentTool(name = "calc")
```

### 3.3 工具文档

#### 添加详细的参数描述

```java
// ✅ 好的做法：详细描述
@AgentTool(name = "get_weather")
public String getWeather(
    @ToolParam(description = "城市名称，如北京、上海、广州")
    String city,

    @ToolParam(description = "查询天数，1-7天，默认为1天")
    Integer days
) {
    // 实现
}

// ❌ 不好的做法：缺少描述
@AgentTool(name = "get_weather")
public String getWeather(
    @ToolParam(description = "城市")
    String city,
    @ToolParam(description = "天数")
    Integer days
) {
    // 实现
}
```

## 4. 性能优化

### 4.1 缓存策略

```java
// ✅ 使用缓存减少重复计算
public class ProductQueryTool {
    private final Cache<String, ProductInfo> cache =
        Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();

    @AgentTool(name = "query_product")
    public String queryProduct(String productId) {
        return cache.get(productId, id -> {
            // 从数据库查询
            return database.queryProduct(id);
        });
    }
}
```

### 4.2 批量操作

```java
// ✅ 批量查询提高效率
public String queryMultipleOrders(List<String> orderIds) {
    // 一次性查询多个订单
    List<OrderInfo> orders = orderDatabase.queryByIds(orderIds);

    // 批量处理
    return orders.stream()
        .map(this::formatOrder)
        .collect(Collectors.joining("\n"));
}
```

### 4.3 异步处理

```java
// ✅ 异步处理耗时操作
@AgentTool(name = "generate_report")
public String generateReport(String sessionId) {
    // 异步生成报告
    CompletableFuture.supplyAsync(() -> {
        String report = reportGenerator.generate(sessionId);
        // 保存报告
        reportStorage.save(sessionId, report);
        return report;
    });

    return "报告正在生成中，请稍后查看";
}
```

## 5. 安全性

### 5.1 输入验证

```java
// ✅ 严格的输入验证
@AgentTool(name = "execute_command")
public String executeCommand(String command) {
    // 验证命令白名单
    Set<String> allowedCommands = Set.of("status", "version", "info");

    if (!allowedCommands.contains(command.toLowerCase())) {
        return "不允许执行的命令";
    }

    // 执行命令
    return commandExecutor.execute(command);
}
```

### 5.2 敏感信息保护

```java
// ✅ 脱敏处理
@AgentTool(name = "query_user")
public String queryUser(String userId) {
    UserInfo user = userDatabase.query(userId);

    // 脱敏处理
    return String.format(
        "用户: %s, 手机: %s, 邮箱: %s",
        user.getName(),
        maskPhoneNumber(user.getPhone()),   // 138****1234
        maskEmail(user.getEmail())          // a***@example.com
    );
}

private String maskPhoneNumber(String phone) {
    return phone.substring(0, 3) + "****" + phone.substring(7);
}
```

### 5.3 权限控制

```java
// ✅ 权限检查
@AgentTool(name = "delete_order")
public String deleteOrder(String orderId, String sessionId) {
    // 检查用户权限
    User user = sessionManager.getUser(sessionId);

    if (!user.hasPermission("order:delete")) {
        return "您没有删除订单的权限";
    }

    // 执行删除
    orderService.delete(orderId);
    return "订单已删除";
}
```

## 6. 测试最佳实践

### 6.1 单元测试

```java
// ✅ 完整的单元测试
@Test
void testAdd() {
    CalculatorTool calculator = new CalculatorTool();

    // 正常情况
    assertEquals(5.0, calculator.add(2, 3));

    // 边界情况
    assertEquals(0.0, calculator.add(0, 0));
    assertEquals(-1.0, calculator.add(2, -3));

    // 精度测试
    assertEquals(0.3, calculator.add(0.1, 0.2), 0.0001);
}
```

### 6.2 集成测试

```java
// ✅ 端到端测试
@SpringBootTest
@AutoConfigureMockMvc
class AgentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testMultiTurnConversation() throws Exception {
        String sessionId = "test-session";

        // 第一轮对话
        mockMvc.perform(post("/api/agents/chat")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(
                ChatRequest.builder()
                    .agentType("customer-service")
                    .message("查询订单ORD-2024-001")
                    .sessionId(sessionId)
                    .build()
            )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.success").value(true));

        // 第二轮对话（保持上下文）
        mockMvc.perform(post("/api/agents/chat")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(
                ChatRequest.builder()
                    .agentType("customer-service")
                    .message("帮我查一下物流")
                    .sessionId(sessionId)  // 使用相同sessionId
                    .build()
            )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.reply").value(containsString("物流")));
    }
}
```

### 6.3 测试数据管理

```java
// ✅ 使用测试数据工厂
public class TestDataFactory {

    public static ChatRequest createChatRequest(
        String agentType,
        String message
    ) {
        return ChatRequest.builder()
            .agentType(agentType)
            .message(message)
            .sessionId(UUID.randomUUID().toString())
            .build();
    }

    public static Msg createMsg(String role, String content) {
        Msg msg = new Msg();
        msg.setRole(role);
        msg.setContent(content);
        return msg;
    }
}
```

## 7. 日志记录

### 7.1 合理的日志级别

```java
// ✅ 正确使用日志级别
@Slf4j
public class CustomerServiceTool {

    public String queryOrder(String orderId) {
        log.debug("查询订单: {}", orderId);  // 调试信息

        try {
            OrderInfo order = orderDatabase.query(orderId);
            log.info("查询订单成功: {}", orderId);  // 关键操作
            return formatOrder(order);
        } catch (Exception e) {
            log.error("查询订单失败: {}", orderId, e);  // 错误信息
            return "查询失败";
        }
    }
}
```

### 7.2 结构化日志

```java
// ✅ 使用结构化日志
log.info("订单查询成功, orderId={}, userId={}, status={}",
    order.getId(), order.getUserId(), order.getStatus());
```

## 8. 配置管理

### 8.1 外部化配置

```yaml
# application.yml
agent:
  customer-service:
    max-orders-per-query: 10
    default-cache-ttl: 300
```

```java
// ✅ 使用配置类
@ConfigurationProperties(prefix = "agent.customer-service")
public class CustomerServiceProperties {
    private int maxOrdersPerQuery = 10;
    private int defaultCacheTtl = 300;
}
```

### 8.2 环境特定配置

```yaml
# application-dev.yml
agent:
  memory:
    storage-path: ./data/memory-dev

# application-prod.yml
agent:
  memory:
    storage-path: /var/data/agents/memory
```

## 9. 监控和运维

### 9.1 健康检查

```java
// ✅ 自定义健康检查
@Component
public class AgentHealthIndicator implements HealthIndicator {

    @Override
    public Health health() {
        if (isSystemHealthy()) {
            return Health.up()
                .withDetail("agents", agentRegistry.size())
                .withDetail("activeSessions", sessionManager.getActiveCount())
                .build();
        } else {
            return Health.down()
                .withDetail("error", "System unhealthy")
                .build();
        }
    }
}
```

### 9.2 指标收集

```java
// ✅ 收集关键指标
@Slf4j
public class CustomerServiceAgent extends BaseAgent {

    private final MeterRegistry meterRegistry;

    @Override
    public String chat(String userMessage) {
        Timer.Sample sample = Timer.start(meterRegistry);

        try {
            String response = super.chat(userMessage);
            meterRegistry.counter("agent.chat.success",
                "type", "customer-service").increment();
            return response;
        } catch (Exception e) {
            meterRegistry.counter("agent.chat.error",
                "type", "customer-service").increment();
            throw e;
        } finally {
            sample.stop(meterRegistry.timer("agent.chat.duration",
                "type", "customer-service"));
        }
    }
}
```

## 10. 文档维护

### 10.1 保持文档更新

```java
/**
 * 客服Agent
 *
 * <p>智能客服助手，能够处理订单查询、产品咨询、售后支持等。
 *
 * <h3>功能特性：</h3>
 * <ul>
 *   <li>订单查询：根据订单号查询订单详情</li>
 *   <li>产品咨询：查询产品信息和库存</li>
 *   <li>售后支持：处理退换货和投诉</li>
 * </ul>
 *
 * <h3>使用示例：</h3>
 * <pre>{@code
 * BaseAgent agent = agentFactory.createCustomerServiceAgent("session-123");
 * String response = agent.chat("查询订单ORD-2024-001");
 * }</pre>
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 * @since 2026-03-18
 */
```

---

## 总结

遵循这些最佳实践可以帮助您：
1. 构建高质量的ReAct Agent应用
2. 提高代码的可维护性
3. 优化系统性能
4. 增强系统安全性
5. 简化测试和运维

记住：好的代码不仅需要功能正确，还需要易于理解、维护和扩展。
