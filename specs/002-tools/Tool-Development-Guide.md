# 工具开发指南

## 1. 快速开始

### 1.1 创建第一个工具

```java
package com.paic.pafa.agentscope.tool;

import io.agentscope.core.annotation.AgentTool;
import io.agentscope.core.annotation.ToolParam;
import lombok.extern.slf4j.Slf4j;

/**
 * 我的第一个工具
 */
@Slf4j
public class MyFirstTool {

    /**
     * 问候工具
     *
     * @param name 姓名
     * @return 问候语
     */
    @AgentTool(name = "greet")
    public String greet(
        @ToolParam(description = "要问候的人名")
        String name
    ) {
        log.debug("执行问候工具，姓名: {}", name);

        if (name == null || name.trim().isEmpty()) {
            return "请提供您的姓名";
        }

        return String.format("你好，%s！很高兴见到你。", name);
    }
}
```

### 1.2 注册工具

```java
public class MyAgent extends BaseAgent {
    public MyAgent(String systemPrompt, LLMModel llmModel, Memory memory) {
        super("MyAgent", systemPrompt, llmModel, memory);

        // 注册工具
        registerTool(new MyFirstTool());
    }
}
```

### 1.3 使用工具

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "my-agent",
    "message": "问候张三"
  }'
```

## 2. 工具注解详解

### 2.1 @AgentTool注解

**作用**：标记方法为Agent可调用的工具

**属性**：
- `name`：工具名称（必填）
  - 使用小写字母和下划线
  - 使用动词开头
  - 示例：`get_current_time`、`query_order`、`calculate_total`

**示例**：
```java
// ✅ 好的工具名
@AgentTool(name = "get_weather")
@AgentTool(name = "query_order_status")
@AgentTool(name = "calculate_discount")

// ❌ 不好的工具名
@AgentTool(name = "weather")
@AgentTool(name = "order")
@AgentTool(name = "calc")
```

### 2.2 @ToolParam注解

**作用**：描述工具参数

**属性**：
- `description`：参数描述（强烈建议填写）
  - 说明参数的用途
  - 说明参数的格式要求
  - 说明参数的可选值（如果有）

**示例**：
```java
@AgentTool(name = "send_email")
public String sendEmail(
    @ToolParam(description = "收件人邮箱地址，必须是有效的邮箱格式")
    String to,

    @ToolParam(description = "邮件主题，不超过100个字符")
    String subject,

    @ToolParam(description = "邮件内容，支持纯文本或HTML格式")
    String body
) {
    // 实现
}
```

## 3. 工具开发规范

### 3.1 返回值规范

#### 字符串返回值

```java
// ✅ 推荐：返回格式化的字符串
@AgentTool(name = "get_user_info")
public String getUserInfo(String userId) {
    User user = userService.get(userId);
    return String.format(
        "【用户信息】\n" +
        "姓名: %s\n" +
        "邮箱: %s\n" +
        "注册时间: %s",
        user.getName(),
        user.getEmail(),
        user.getRegisterTime()
    );
}
```

#### 结构化返回

```java
// ✅ 对于复杂结构，返回JSON字符串
@AgentTool(name = "get_order_details")
public String getOrderDetails(String orderId) {
    Order order = orderService.get(orderId);

    Map<String, Object> details = new HashMap<>();
    details.put("orderId", order.getId());
    details.put("status", order.getStatus());
    details.put("items", order.getItems());
    details.put("total", order.getTotal());

    return JsonUtils.toJson(details);
}
```

### 3.2 异常处理

```java
@Slf4j
public class RobustTool {

    @AgentTool(name = "divide")
    public String divide(double a, double b) {
        try {
            // 参数验证
            if (b == 0) {
                log.warn("除数不能为0");
                return "错误：除数不能为0";
            }

            // 执行计算
            double result = a / b;

            log.debug("计算成功: {} / {} = {}", a, b, result);
            return String.format("计算结果：%.2f", result);

        } catch (Exception e) {
            log.error("计算失败", e);
            return "计算失败：" + e.getMessage();
        }
    }
}
```

### 3.3 参数验证

```java
public class ValidatedTool {

    @AgentTool(name = "send_sms")
    public String sendSms(
        @ToolParam(description = "手机号码，必须是11位数字")
        String phoneNumber,

        @ToolParam(description = "短信内容，不超过500字符")
        String message
    ) {
        // 验证手机号
        if (phoneNumber == null || !phoneNumber.matches("^1[3-9]\\d{9}$")) {
            return "手机号码格式不正确";
        }

        // 验证消息长度
        if (message == null || message.length() > 500) {
            return "消息内容不能超过500字符";
        }

        // 执行发送
        return smsService.send(phoneNumber, message);
    }
}
```

## 4. 高级工具开发

### 4.1 带缓存的工具

```java
public class CachedProductQueryTool {
    private final Cache<String, Product> cache;

    public CachedProductQueryTool() {
        this.cache = Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(10, TimeUnit.MINUTES)
            .build();
    }

    @AgentTool(name = "query_product_cached")
    public String queryProduct(String productId) {
        return cache.get(productId, id -> {
            Product product = productService.query(id);
            return formatProduct(product);
        });
    }
}
```

### 4.2 异步工具

```java
public class AsyncTool {
    private final ExecutorService executor = Executors.newFixedThreadPool(10);

    @AgentTool(name = "generate_report")
    public String generateReport(String reportType) {
        // 提交异步任务
        Future<String> future = executor.submit(() -> {
            return reportGenerator.generate(reportType);
        });

        return "报告正在生成中，请稍后查询";
    }

    @AgentTool(name = "check_report_status")
    public String checkReportStatus(String reportId) {
        if (reportGenerator.isReady(reportId)) {
            return "报告已生成：" + reportGenerator.getReport(reportId);
        } else {
            return "报告还在生成中...";
        }
    }
}
```

### 4.3 组合工具

```java
public class OrderManagementTool {
    private final OrderQueryTool queryTool;
    private final OrderCancelTool cancelTool;
    private final OrderRefundTool refundTool;

    public OrderManagementTool() {
        this.queryTool = new OrderQueryTool();
        this.cancelTool = new OrderCancelTool();
        this.refundTool = new OrderRefundTool();
    }

    @AgentTool(name = "process_order_request")
    public String processOrderRequest(
        String orderId,
        String requestType
    ) {
        // 根据请求类型调用不同的子工具
        return switch (requestType.toLowerCase()) {
            case "query" -> queryTool.query(orderId);
            case "cancel" -> cancelTool.cancel(orderId);
            case "refund" -> refundTool.refund(orderId);
            default -> "不支持的操作类型：" + requestType;
        };
    }
}
```

## 5. 工具测试

### 5.1 单元测试

```java
@SpringBootTest
class CalculatorToolTest {

    private CalculatorTool calculator;

    @BeforeEach
    void setUp() {
        calculator = new CalculatorTool();
    }

    @Test
    void testAdd() {
        assertEquals(5.0, calculator.add(2, 3));
        assertEquals(-1.0, calculator.add(2, -3));
        assertEquals(0.0, calculator.add(0, 0), 0.001);
    }

    @Test
    void testDivideByZero() {
        assertThrows(ArithmeticException.class, () -> {
            calculator.divide(5, 0);
        });
    }

    @Test
    void testDivideNormalCase() {
        double result = calculator.divide(10, 2);
        assertEquals(5.0, result);
    }
}
```

### 5.2 集成测试

```java
@SpringBootTest
@AutoConfigureMockMvc
class ToolIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testToolCallThroughAgent() throws Exception {
        mockMvc.perform(post("/api/agents/chat")
            .contentType(MediaType.APPLICATION_JSON)
            .content(objectMapper.writeValueAsString(
                ChatRequest.builder()
                    .agentType("customer-service")
                    .message("2+3等于多少？")
                    .sessionId("test-001")
                    .build()
            )))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.reply").value(containsString("5")));
    }
}
```

## 6. 工具分类

### 6.1 信息查询类

```java
// 示例：查询工具
@AgentTool(name = "query_user_info")
public String queryUserInfo(String userId) {
    User user = userService.query(userId);
    return formatUserInfo(user);
}
```

**特点**：
- 只查询不修改
- 幂等操作
- 可以缓存

### 6.2 计算类

```java
// 示例：计算工具
@AgentTool(name = "calculate_total")
public String calculateTotal(
    double price,
    int quantity,
    double discount
) {
    double subtotal = price * quantity;
    double total = subtotal * (1 - discount);
    return String.format("总价: ¥%.2f", total);
}
```

**特点**：
- 纯函数式
- 无副作用
- 可重复执行

### 6.3 操作类

```java
// 示例：操作工具
@AgentTool(name = "create_order")
public String createOrder(
    String productId,
    int quantity
) {
    Order order = orderService.create(productId, quantity);
    return "订单创建成功：" + order.getId();
}
```

**特点**：
- 修改系统状态
- 需要权限控制
- 不可重复执行

### 6.4 验证类

```java
// 示例：验证工具
@AgentTool(name = "verify_coupon")
public String verifyCoupon(String couponCode) {
    if (couponService.isValid(couponCode)) {
        Coupon coupon = couponService.get(couponCode);
        return String.format("优惠券有效，折扣：%.0f折", coupon.getDiscount());
    } else {
        return "优惠券无效或已过期";
    }
}
```

## 7. 工具安全

### 7.1 输入验证

```java
public class SecureTool {

    @AgentTool(name = "execute_query")
    public String executeQuery(String sql) {
        // 白名单验证
        if (!sql.toLowerCase().startsWith("select")) {
            return "只允许执行SELECT查询";
        }

        // 防止SQL注入
        if (sql.matches(".*(drop|delete|truncate|alter|create).*")) {
            return "查询包含危险关键字";
        }

        // 执行查询
        return database.executeQuery(sql);
    }
}
```

### 7.2 权限检查

```java
public class ProtectedTool {

    @AgentTool(name = "delete_user")
    public String deleteUser(String userId, String sessionId) {
        // 检查用户权限
        User currentUser = sessionManager.getUser(sessionId);

        if (!currentUser.hasRole("admin")) {
            return "您没有删除用户的权限";
        }

        // 不能删除自己
        if (currentUser.getId().equals(userId)) {
            return "不能删除自己的账号";
        }

        // 执行删除
        userService.delete(userId);
        return "用户已删除";
    }
}
```

### 7.3 资源限制

```java
public class RateLimitedTool {
    private final RateLimiter rateLimiter =
        RateLimiter.create(10.0); // 每秒10次

    @AgentTool(name = "send_notification")
    public String sendNotification(String message) {
        // 限流
        if (!rateLimiter.tryAcquire()) {
            return "发送太频繁，请稍后再试";
        }

        // 发送通知
        notificationService.send(message);
        return "通知已发送";
    }
}
```

## 8. 工具性能优化

### 8.1 批量处理

```java
@AgentTool(name = "query_multiple_orders")
public String queryMultipleOrders(List<String> orderIds) {
    // 批量查询比单个查询效率高
    List<Order> orders = orderService.queryBatch(orderIds);

    return orders.stream()
        .map(this::formatOrder)
        .collect(Collectors.joining("\n\n"));
}
```

### 8.2 懒加载

```java
public class LazyTool {
    private volatile ExpensiveResource resource;

    @AgentTool(name = "process_large_file")
    public String processLargeFile(String filePath) {
        // 懒加载资源
        if (resource == null) {
            synchronized (this) {
                if (resource == null) {
                    resource = new ExpensiveResource();
                }
            }
        }

        return resource.process(filePath);
    }
}
```

## 9. 工具文档

### 9.1 JavaDoc注释

```java
/**
 * 订单查询工具
 *
 * <p>提供订单相关的查询功能，包括：
 * <ul>
 *   <li>根据订单号查询订单详情</li>
 *   <li>查询订单状态</li>
 *   <li>查询订单物流信息</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 * @since 2026-03-18
 */
public class OrderQueryTool {

    /**
     * 查询订单详情
     *
     * @param orderId 订单号，格式：ORD-YYYY-NNN
     * @return 订单详情的格式化字符串
     * @throws IllegalArgumentException 如果订单号格式不正确
     */
    @AgentTool(name = "query_order")
    public String queryOrder(
        @ToolParam(description = "订单号，格式：ORD-YYYY-NNN，如ORD-2024-001")
        String orderId
    ) {
        // 实现
    }
}
```

### 9.2 使用示例

```java
/**
 * 使用示例：
 *
 * <pre>{@code
 * OrderQueryTool tool = new OrderQueryTool();
 *
 * // 查询单个订单
 * String result = tool.queryOrder("ORD-2024-001");
 *
 * // 查询订单状态
 * String status = tool.queryOrderStatus("ORD-2024-001");
 * }</pre>
 */
```

## 10. 工具调试

### 10.1 日志记录

```java
@Slf4j
public class DebuggableTool {

    @AgentTool(name = "complex_operation")
    public String complexOperation(String input) {
        log.debug("开始执行复杂操作，输入: {}", input);

        try {
            // 步骤1
            log.debug("执行步骤1");
            String result1 = step1(input);
            log.debug("步骤1完成: {}", result1);

            // 步骤2
            log.debug("执行步骤2");
            String result2 = step2(result1);
            log.debug("步骤2完成: {}", result2);

            log.info("复杂操作执行成功");
            return result2;

        } catch (Exception e) {
            log.error("复杂操作执行失败", e);
            throw e;
        }
    }
}
```

### 10.2 性能监控

```java
@Slf4j
public class MonitoredTool {

    @AgentTool(name = "monitored_operation")
    public String monitoredOperation(String input) {
        long startTime = System.currentTimeMillis();

        try {
            String result = doOperation(input);
            long duration = System.currentTimeMillis() - startTime;

            log.info("操作完成，耗时: {}ms", duration);

            if (duration > 1000) {
                log.warn("操作耗时过长: {}ms", duration);
            }

            return result;

        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("操作失败，耗时: {}ms", duration, e);
            throw e;
        }
    }
}
```

## 11. 常见问题

### Q1: 工具返回中文乱码怎么办？

**A**: 确保文件编码为UTF-8：

```java
@AgentTool(name = "test")
public String test() {
    return "测试中文";  // 文件保存为UTF-8编码
}
```

### Q2: 如何处理工具中的复杂对象？

**A**: 转换为JSON字符串：

```java
@AgentTool(name = "get_complex_object")
public String getComplexObject() {
    ComplexObject obj = new ComplexObject();
    return JsonUtils.toJson(obj);
}
```

### Q3: 工具可以被多个Agent共享吗？

**A**: 可以，但建议为每个Agent创建独立的工具实例：

```java
// 推荐：每个Agent独立的工具实例
public class MyAgent extends BaseAgent {
    public MyAgent(...) {
        super(...);
        registerTool(new MyTool());  // 新实例
    }
}
```

### Q4: 如何实现工具的版本管理？

**A**: 使用版本号命名：

```java
@AgentTool(name = "get_user_v1")
public String getUserV1(String userId) {
    // 旧版本
}

@AgentTool(name = "get_user_v2")
public String getUserV2(String userId) {
    // 新版本
}
```

---

## 总结

开发高质量的工具需要：
1. 清晰的命名和描述
2. 完善的参数验证
3. 健壮的错误处理
4. 充分的测试覆盖
5. 详细的文档说明

遵循这些指南，您可以开发出易用、可靠、高效的Agent工具。
