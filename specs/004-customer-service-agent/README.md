# 客服Agent SDD文档

## 文档信息
- **文档编号**: SDD-004
- **文档主题**: 智能客服Agent设计与实现
- **版本**: 2.0.0
- **创建日期**: 2026-03-18
- **最后更新**: 2026-03-20

## 1. 概述

### 1.1 背景
智能客服Agent是面向客户服务场景的ReAct Agent实现，能够处理订单查询、产品咨询、售后支持等常见客服场景。

### 1.2 目标
- 提供友好、高效的客户服务体验
- 自动处理常见客服问题
- 减少人工客服工作量
- 提升服务质量
- 支持ReAct模式（推理-行动循环）
- 提供准确的信息查询和计算功能

### 1.3 范围
本文档描述客服Agent的设计和实现，包括：
- Agent功能定义
- 对话流程设计
- 工具集成
- 提示词设计
- 测试场景

## 2. Agent设计

### 2.1 架构设计

```
┌─────────────────────────────────────────┐
│      CustomerServiceAgent               │
│  ┌─────────────────────────────────┐   │
│  │  继承自 BaseAgent               │   │
│  │  (包装agentscope-core的ReActAgent)│   │
│  │                                 │   │
│  │  已注册工具:                     │   │
│  │  - TimeTool                     │   │
│  │  - CalculatorTool               │   │
│  │  - CustomerServiceTool          │   │
│  │                                 │   │
│  │  Memory类型:                     │   │
│  │  InMemoryMemory (短期记忆)       │   │
│  └─────────────────────────────────┘   │
└─────────────────────────────────────────┘
           │
           │ 使用
           │
   ┌───────┴────────┐
   │                │
┌──▼──────────┐  ┌──▼────────────┐
│系统提示词    │  │  工具集       │
│customer-    │  ├──────────────┤
│service-     │  │订单查询       │
│prompt.md    │  │产品信息       │
              │  │物流查询       │
              │  │退换货政策     │
              │  │售后工单       │
              │  └──────────────┘
└─────────────┘  └───────────────┘
```

**核心特性**：
- 基于agentscope-core的ReActAgent
- 使用agentscope-core的InMemoryMemory（短期记忆）
- 显式使用memory接口管理对话历史
- 使用agentscope-core的Toolkit管理工具

### 2.2 核心功能

#### 2.2.1 订单查询
- 根据订单号查询订单详情
- 显示订单状态、金额、预计送达时间
- 支持物流信息查询

#### 2.2.2 产品咨询
- 查询产品信息（价格、库存、描述）
- 推荐类似产品
- 比较产品功能

#### 2.2.3 售后服务
- 退换货政策咨询
- 创建售后工单
- 处理投诉和建议

#### 2.2.4 基础计算
- 订单总额计算
- 折扣计算
- 运费计算

### 2.3 对话流程

```
用户输入
    │
    ▼
┌─────────────┐
│ 意图识别     │
└──────┬──────┘
       │
       ▼
   ┌───┴───┐
   │       │
┌──▼──┐  ┌▼────────┐
│查询 │  │其他     │
│类型 │  │问题     │
└──┬──┘  └┬────────┘
   │       │
   ▼       ▼
┌──────┐ ┌────────┐
│调用  │ │直接    │
│工具  │ │回复    │
└──┬───┘ └────┬───┘
   │          │
   └────┬─────┘
        │
        ▼
┌────────────┐
│ 生成回复    │
└──────┬─────┘
       │
       ▼
┌────────────┐
│ 返回给用户  │
└────────────┘
```

## 3. 工具集成

### 3.1 TimeTool使用场景

**场景1：告知营业时间**
```
用户：你们几点下班？
Agent：[调用get_current_time]
      我们的工作时间是9:00-18:00，现在是下午3点，
      还有什么可以帮您的吗？
```

**场景2：确认订单时效**
```
用户：订单什么时候能到？
Agent：[调用query_order] 订单已发货
      [调用get_current_date] 今天是3月18日
      预计3月20日送达
```

### 3.2 CalculatorTool使用场景

**场景1：计算订单总额**
```
用户：买3个PROD-002多少钱？
Agent：[调用query_product] 单价¥799
      [调用multiply] 799 × 3 = 2397
      总价是¥2,397
```

**场景2：计算折扣价**
```
用户：打8折后多少钱？
Agent：[调用multiply] 原价 × 0.8 = 折后价
      折后价格是¥639.2
```

### 3.3 CustomerServiceTool使用场景

#### 场景1：查询订单
```
用户：帮我查一下订单ORD-2024-001
Agent：[调用query_order("ORD-2024-001")]

【订单信息】
订单号: ORD-2024-001
产品: 无线蓝牙耳机
数量: 1
金额: ¥299.00
状态: 已发货
下单时间: 2024-03-15 10:30
预计送达: 2024-03-18

您的订单已经发货，预计今天送达。
需要我帮您查询物流信息吗？
```

#### 场景2：退换货咨询
```
用户：我想退货
Agent：请问您要退的是什么类型的产品呢？

用户：电子产品
Agent：[调用query_return_policy("电子产品")]

【电子产品退换货政策】
电子产品支持7天无理由退货，15天换货。
需保证产品包装完好，配件齐全。

请问您的订单号是多少？我帮您查询订单信息。
```

#### 场景3：创建售后工单
```
用户：我收到的产品有质量问题
Agent：很抱歉听到这个消息。让我为您创建售后工单。
[调用create_support_ticket]

【售后工单已创建】
工单号: TKT-1234567890
关联订单: ORD-2024-001
问题类型: 质量问题
客服将在24小时内与您联系

请您保持电话畅通，我们的客服会尽快联系您处理。
```

## 4. 提示词设计

### 4.1 系统提示词结构

```
# 角色定义
你是一个专业的智能客服助手...

## 核心职责
1. 理解用户需求
2. 提供准确信息
3. 问题解决
4. 友好沟通

## 可用工具
### 1. 时间工具 (TimeTool)
- get_current_time: ...
- ...

## 对话原则
### 语言风格
- ✅ 使用礼貌用语
- ❌ 避免专业术语

### 问题处理流程
1. 确认理解
2. 使用工具查询
3. 提供答案
4. 后续询问

## 示例对话
（展示典型对话示例）

## 注意事项
（重要提示）
```

### 4.2 提示词最佳实践

#### 实践1：明确角色定位
```markdown
# 角色定义
你是一个专业的智能客服助手，为用户提供友好、高效、专业的客户服务。
```

#### 实践2：列举可用工具
```markdown
## 可用工具
- query_order: 查询订单信息（需要订单号）
- query_product: 查询产品信息（需要产品ID）
...
```

#### 实践3：提供对话示例
```markdown
## 示例对话

**用户**：帮我查一下订单ORD-2024-001
**助手**：[使用query_order工具查询]
        您好，我帮您查询了订单...
```

## 5. 错误处理

### 5.1 常见错误场景

#### 场景1：订单号不存在
```
用户：查订单ORD-999999
Agent：未找到订单ORD-999999，请确认订单号是否正确。
      订单号格式通常为：ORD-YYYY-NNN
      您可以：
      1. 检查订单号是否输入正确
      2. 提供手机号或姓名协助查询
```

#### 场景2：参数缺失
```
用户：我要退货
Agent：好的，为了帮您处理退货，请提供以下信息：
      1. 订单号
      2. 产品类型
      3. 问题描述
```

#### 场景3：工具调用失败
```
Agent：抱歉，查询订单信息时遇到问题，请稍后再试。
      如果问题持续，可以：
      1. 刷新页面重试
      2. 联系人工客服
      3. 稍后再试
```

### 5.2 错误处理策略

```java
try {
    String response = agent.chat(userMessage);
} catch (OrderNotFoundException e) {
    return "未找到订单，请确认订单号是否正确";
} catch (Exception e) {
    log.error("处理请求失败", e);
    return "抱歉，处理您的请求时发生了错误。请稍后再试。";
}
```

## 6. 测试场景

### 6.1 功能测试

#### 测试用例1：订单查询
```bash
# 测试输入
POST /api/agents/chat
{
  "agentType": "customer-service",
  "message": "查订单ORD-2024-001",
  "sessionId": "test-001"
}

# 预期输出
{
  "reply": "【订单信息】\n订单号: ORD-2024-001...",
  "success": true
}
```

#### 测试用例2：价格计算
```bash
# 测试输入
{
  "agentType": "customer-service",
  "message": "买3个PROD-002多少钱？"
}

# 预期输出
{
  "reply": "PROD-002（智能手表）的价格是¥799.00。\n购买3个的总价是：¥2,397.00",
  "success": true
}
```

### 6.2 集成测试

```java
@SpringBootTest
@AutoConfigureMockMvc
class CustomerServiceAgentIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testMultiTurnConversation() throws Exception {
        // 第一轮：查询订单
        ChatRequest request1 = ChatRequest.builder()
            .agentType("customer-service")
            .message("查订单ORD-2024-001")
            .sessionId("test-session")
            .build();

        // 第二轮：基于上下文继续对话
        ChatRequest request2 = ChatRequest.builder()
            .agentType("customer-service")
            .message("帮我查一下物流")
            .sessionId("test-session")  // 使用相同sessionId
            .build();

        // 验证Agent能记住上下文（短期记忆在会话内保留）
    }

    @Test
    void testMemoryUsage() {
        // 验证InMemoryMemory的使用
        CustomerServiceAgent agent = factory.createCustomerServiceAgent("session-001");

        // 第一轮对话
        agent.chat("查询订单12345");

        // 验证memory中有消息
        Memory memory = agent.getMemory();
        assertTrue(memory.getMessages().size() > 0);
        assertTrue(memory instanceof InMemoryMemory);
    }
}
```

## 7. 性能优化

### 7.1 缓存策略
```java
// 缓存产品信息
private final Map<String, ProductInfo> productCache = new ConcurrentHashMap<>();

public String queryProduct(String productId) {
    return productCache.computeIfAbsent(productId, id -> {
        // 从数据库查询
        return database.queryProduct(id);
    });
}
```

### 7.2 批量查询
```java
// 一次性查询多个订单
public List<OrderInfo> queryOrders(List<String> orderIds) {
    return orderIds.stream()
        .map(this::queryOrder)
        .collect(Collectors.toList());
}
```

## 8. 监控和日志

### 8.1 关键指标
- 平均响应时间
- 工具调用成功率
- 用户满意度
- 问题解决率

### 8.2 日志记录
```java
@Slf4j
public class CustomerServiceAgent extends BaseAgent {

    @Override
    public String chat(String userMessage) {
        log.info("客服Agent收到消息: {}", userMessage);

        long startTime = System.currentTimeMillis();
        String response = super.chat(userMessage);
        long duration = System.currentTimeMillis() - startTime;

        log.info("客服Agent回复，耗时: {}ms", duration);
        return response;
    }
}
```

## 9. 未来改进

### 9.1 功能增强
- [ ] 支持语音交互
- [ ] 集成真实订单系统
- [ ] 支持多语言
- [ ] 情感识别和应对

### 9.2 性能优化
- [ ] 实现更智能的缓存
- [ ] 优化工具调用效率
- [ ] 支持并发处理

### 9.3 智能化提升
- [ ] 意图识别优化
- [ ] 自动问题分类
- [ ] 知识库扩展
- [ ] 学习用户偏好

## 10. 参考资料

- 客服服务最佳实践
- ReAct Agent设计模式
- 对话系统设计指南
