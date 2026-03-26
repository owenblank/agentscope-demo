# 智能客服Agent数据模型

## 文档信息
- **文档编号**: SDD-004-DATA
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

本文档详细描述智能客服Agent中使用的数据模型，包括订单、产品、物流、售后等业务实体的数据结构。

## 2. 核心数据模型

### 2.1 Order（订单）

#### 描述
表示用户的订单信息

#### 数据结构
```java
public class Order {
    private String id;                      // 订单号
    private String productName;             // 产品名称
    private double amount;                  // 订单金额
    private String status;                  // 订单状态
    private LocalDateTime createTime;        // 创建时间
    private LocalDateTime updateTime;        // 更新时间
    private String userId;                  // 用户ID
    private String shippingAddress;         // 收货地址
    private String contactPhone;            // 联系电话

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | String | 订单唯一标识 | ORD-2024-001 |
| productName | String | 产品名称 | 无线蓝牙耳机 |
| amount | double | 订单金额（元） | 299.00 |
| status | String | 订单状态 | 待付款/已付款/已发货/已完成 |
| createTime | LocalDateTime | 订单创建时间 | 2026-03-19T10:30:00 |
| updateTime | LocalDateTime | 订单更新时间 | 2026-03-20T14:20:00 |
| userId | String | 用户ID | user-123 |
| shippingAddress | String | 收货地址 | 北京市朝阳区... |
| contactPhone | String | 联系电话 | 138****1234 |

#### 订单状态枚举

```java
public enum OrderStatus {
    PENDING_PAYMENT("待付款"),
    PAID("已付款"),
    SHIPPED("已发货"),
    DELIVERED("已送达"),
    COMPLETED("已完成"),
    REFUNDED("已退款"),
    CANCELLED("已取消");

    private final String description;
}
```

#### JSON格式

```json
{
  "id": "ORD-2024-001",
  "productName": "无线蓝牙耳机",
  "amount": 299.00,
  "status": "已发货",
  "createTime": "2026-03-19T10:30:00",
  "updateTime": "2026-03-20T14:20:00",
  "userId": "user-123",
  "shippingAddress": "北京市朝阳区XXX",
  "contactPhone": "138****1234"
}
```

### 2.2 Product（产品）

#### 描述
表示产品信息

#### 数据结构
```java
public class Product {
    private String id;                      // 产品ID
    private String name;                    // 产品名称
    private String category;                // 产品类别
    private double price;                   // 产品价格
    private String description;             // 产品描述
    private String brand;                   // 品牌
    private String model;                   // 型号
    private int stock;                      // 库存数量
    private List<String> images;            // 产品图片
    private List<String> features;          // 产品特性
    private LocalDateTime createTime;        // 上架时间

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | String | 产品唯一标识 | PROD-001 |
| name | String | 产品名称 | 无线蓝牙耳机 |
| category | String | 产品类别 | 电子产品 |
| price | double | 产品价格（元） | 299.00 |
| description | String | 产品描述 | 蓝牙5.0，续航8小时 |
| brand | String | 品牌 | XX品牌 |
| model | String | 型号 | XH-001 |
| stock | int | 库存数量 | 1000 |
| images | List<String> | 产品图片URL列表 | ["url1", "url2"] |
| features | List<String> | 产品特性列表 | ["降噪", "防水"] |

#### 产品类别

```java
public enum ProductCategory {
    ELECTRONICS("电子产品"),
    CLOTHING("服装"),
    FOOD("食品"),
    BOOKS("图书"),
    HOME("家居");

    private final String description;
}
```

#### JSON格式

```json
{
  "id": "PROD-001",
  "name": "无线蓝牙耳机",
  "category": "电子产品",
  "price": 299.00,
  "description": "蓝牙5.0，续航8小时，降噪功能",
  "brand": "XX品牌",
  "model": "XH-001",
  "stock": 1000,
  "images": ["https://example.com/image1.jpg"],
  "features": ["降噪", "防水", "长续航"],
  "createTime": "2026-01-01T00:00:00"
}
```

### 2.3 Logistics（物流）

#### 描述
表示物流信息

#### 数据结构
```java
public class Logistics {
    private String orderId;                 // 订单号
    private String carrier;                 // 承运商
    private String trackingNumber;          // 运单号
    private String currentStatus;           // 当前状态
    private LocalDateTime estimatedDelivery; // 预计送达时间
    private List<LogisticsEvent> history;   // 物流历史
    private LocalDateTime lastUpdateTime;   // 最后更新时间

    // Getter和Setter方法
}

public class LogisticsEvent {
    private LocalDateTime time;             // 事件时间
    private String status;                  // 状态描述
    private String location;                // 事件位置
    private String description;             // 详细描述

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| orderId | String | 订单号 | ORD-2024-001 |
| carrier | String | 承运商 | 顺丰速运 |
| trackingNumber | String | 运单号 | SF1234567890 |
| currentStatus | String | 当前状态 | 派送中 |
| estimatedDelivery | LocalDateTime | 预计送达时间 | 2026-03-22T18:00:00 |
| history | List<LogisticsEvent> | 物流历史 | 事件列表 |
| lastUpdateTime | LocalDateTime | 最后更新时间 | 2026-03-20T09:30:00 |

#### 物流事件

```java
public class LogisticsEvent {
    private LocalDateTime time;     // 事件时间
    private String status;          // 状态（已揽收、运输中、派送中、已签收）
    private String location;        // 事件位置
    private String description;     // 详细描述
}
```

#### JSON格式

```json
{
  "orderId": "ORD-2024-001",
  "carrier": "顺丰速运",
  "trackingNumber": "SF1234567890",
  "currentStatus": "派送中",
  "estimatedDelivery": "2026-03-22T18:00:00",
  "history": [
    {
      "time": "2026-03-19T10:00:00",
      "status": "已揽收",
      "location": "深圳市",
      "description": "快件已揽收"
    },
    {
      "time": "2026-03-20T08:00:00",
      "status": "运输中",
      "location": "北京市转运中心",
      "description": "快件到达北京转运中心"
    },
    {
      "time": "2026-03-20T09:30:00",
      "status": "派送中",
      "location": "北京市朝阳区",
      "description": "快递员正在派送"
    }
  ],
  "lastUpdateTime": "2026-03-20T09:30:00"
}
```

### 2.4 SupportTicket（售后工单）

#### 描述
表示售后服务工单

#### 数据结构
```java
public class SupportTicket {
    private String id;                      // 工单号
    private String orderId;                 // 订单号
    private String issueType;               // 问题类型
    private String description;             // 问题描述
    private String status;                  // 工单状态
    private String priority;                // 优先级
    private LocalDateTime createTime;        // 创建时间
    private LocalDateTime updateTime;        // 更新时间
    private LocalDateTime resolveTime;       // 解决时间
    private String handler;                 // 处理人
    private String resolution;              // 解决方案
    private List<String> attachments;        // 附件列表
    private String userId;                  // 用户ID

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | String | 工单唯一标识 | TKT-1001 |
| orderId | String | 关联订单号 | ORD-2024-001 |
| issueType | String | 问题类型 | 质量问题/物流问题/退货申请 |
| description | String | 问题描述 | 产品无法充电 |
| status | String | 工单状态 | 待处理/处理中/已解决/已关闭 |
| priority | String | 优先级 | 低/中/高/紧急 |
| createTime | LocalDateTime | 创建时间 | 2026-03-19T15:00:00 |
| updateTime | LocalDateTime | 更新时间 | 2026-03-20T10:00:00 |
| resolveTime | LocalDateTime | 解决时间 | 2026-03-20T10:00:00 |
| handler | String | 处理人 | 客服001 |
| resolution | String | 解决方案 | 更换新机 |
| attachments | List<String> | 附件URL列表 | ["url1", "url2"] |
| userId | String | 用户ID | user-123 |

#### 工单状态枚举

```java
public enum TicketStatus {
    PENDING("待处理"),
    PROCESSING("处理中"),
    RESOLVED("已解决"),
    CLOSED("已关闭"),
    REOPENED("已重新打开");

    private final String description;
}
```

#### 问题类型

```java
public enum IssueType {
    PRODUCT_QUALITY("质量问题"),
    LOGISTICS_ISSUE("物流问题"),
    RETURN_REQUEST("退货申请"),
    EXCHANGE_REQUEST("换货申请"),
    REFUND_REQUEST("退款申请"),
    PAYMENT_ISSUE("支付问题"),
    OTHER("其他问题");

    private final String description;
}
```

#### JSON格式

```json
{
  "id": "TKT-1001",
  "orderId": "ORD-2024-001",
  "issueType": "质量问题",
  "description": "产品无法充电",
  "status": "已解决",
  "priority": "中",
  "createTime": "2026-03-19T15:00:00",
  "updateTime": "2026-03-20T10:00:00",
  "resolveTime": "2026-03-20T10:00:00",
  "handler": "客服001",
  "resolution": "更换新机",
  "attachments": ["https://example.com/photo.jpg"],
  "userId": "user-123"
}
```

### 2.5 ReturnPolicy（退换货政策）

#### 描述
表示退换货政策

#### 数据结构
```java
public class ReturnPolicy {
    private String productType;             // 产品类型
    private int returnDays;                // 退货天数
    private int exchangeDays;              // 换货天数
    private String returnCondition;        // 退货条件
    private String exchangeCondition;      // 换货条件
    private String specialNote;            // 特殊说明
    private LocalDateTime createTime;        // 创建时间
    private LocalDateTime updateTime;        // 更新时间

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| productType | String | 产品类型 | 电子产品 |
| returnDays | int | 退货天数 | 7 |
| exchangeDays | int | 换货天数 | 15 |
| returnCondition | String | 退货条件 | 未拆封 |
| exchangeCondition | String | 换货条件 | 质量问题 |
| specialNote | String | 特殊说明 | 一年质保 |

#### JSON格式

```json
{
  "productType": "电子产品",
  "returnDays": 7,
  "exchangeDays": 15,
  "returnCondition": "未拆封，不影响二次销售",
  "exchangeCondition": "质量问题，非人为损坏",
  "specialNote": "一年质保，质量问题包换",
  "createTime": "2026-01-01T00:00:00",
  "updateTime": "2026-01-01T00:00:00"
}
```

## 3. 数据关系

### 3.1 ER图

```
┌──────────────┐
│    User      │
│ ──────────── │
│ - userId     │
│ - name       │
│ - email      │
└──────┬───────┘
       │ 1
       │ 下单
       │ N
┌──────▼────────┐
│    Order      │
│ ───────────── │
│ - orderId     │
│ - userId      │
│ - productId   │
│ - amount      │
│ - status      │
└──────┬────────┘
       │ N
       │ 关联
       │ 1
┌──────▼────────┐     ┌─────────────┐
│    Product    │     │  Logistics   │
│ ───────────── │     │ ─────────── │
│ - productId   │     │ - orderId    │
│ - name        │     │ - carrier    │
│ - price       │     │ - status     │
│ - category    │     └─────────────┘
└───────────────┘
       │ N
       │ 关联
       │ 1
┌──────▼────────┐
│ SupportTicket │
│ ───────────── │
│ - ticketId    │
│ - orderId     │
│ - issueType   │
│ - status      │
└───────────────┘
```

### 3.2 关系说明

#### User ↔ Order
- **关系**: 1对N
- **说明**: 一个用户可以有多个订单
- **外键**: Order.userId → User.userId

#### Order ↔ Product
- **关系**: N对1
- **说明**: 多个订单可以对应同一个产品
- **外键**: Order.productId → Product.productId

#### Order ↔ Logistics
- **关系**: 1对1
- **说明**: 一个订单对应一条物流信息
- **外键**: Logistics.orderId → Order.orderId

#### Order ↔ SupportTicket
- **关系**: 1对N
- **说明**: 一个订单可以创建多个售后工单
- **外键**: SupportTicket.orderId → Order.orderId

## 4. 数据验证

### 4.1 Order验证

```java
public class OrderValidator {
    public static void validate(Order order) {
        // 订单号验证
        if (order.getId() == null || !order.getId().matches("^ORD-\\d{4}-\\d{3}$")) {
            throw new IllegalArgumentException("订单号格式不正确");
        }

        // 金额验证
        if (order.getAmount() <= 0) {
            throw new IllegalArgumentException("订单金额必须大于0");
        }

        // 状态验证
        if (order.getStatus() == null) {
            throw new IllegalArgumentException("订单状态不能为空");
        }
    }
}
```

### 4.2 SupportTicket验证

```java
public class TicketValidator {
    public static void validate(SupportTicket ticket) {
        // 工单号验证
        if (ticket.getId() == null || !ticket.getId().matches("^TKT-\\d+$")) {
            throw new IllegalArgumentException("工单号格式不正确");
        }

        // 订单号验证
        if (ticket.getOrderId() != null && !ticket.getOrderId().matches("^ORD-\\d{4}-\\d{3}$")) {
            throw new IllegalArgumentException("订单号格式不正确");
        }

        // 问题类型验证
        if (ticket.getIssueType() == null) {
            throw new IllegalArgumentException("问题类型不能为空");
        }

        // 问题描述验证
        if (ticket.getDescription() == null || ticket.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("问题描述不能为空");
        }
    }
}
```

## 5. 数据存储

### 5.1 内存存储

**实现方式**:
```java
public class CustomerServiceTool {
    private final Map<String, Order> orderDatabase = new HashMap<>();
    private final Map<String, Product> productDatabase = new HashMap<>();
    private final Map<String, Logistics> logisticsDatabase = new HashMap<>();
    private final Map<String, SupportTicket> ticketDatabase = new HashMap<>();

    @PostConstruct
    public void initData() {
        // 初始化模拟数据
        loadOrders();
        loadProducts();
        loadLogistics();
    }
}
```

### 5.2 持久化存储（未来扩展）

**Redis方案**:
```java
@Repository
public class OrderRepository {
    @Autowired
    private RedisTemplate<String, Order> redisTemplate;

    public Order findById(String orderId) {
        return redisTemplate.opsForValue().get("order:" + orderId);
    }

    public void save(Order order) {
        redisTemplate.opsForValue().set(
            "order:" + order.getId(),
            order,
            Duration.ofDays(7)
        );
    }
}
```

**数据库方案**:
```java
@Repository
public interface OrderJpaRepository extends JpaRepository<Order, String> {
    List<Order> findByUserId(String userId);
    List<Order> findByStatus(String status);
}
```

## 6. API数据模型

### 6.1 请求模型

#### ChatRequest
```java
public class ChatRequest {
    @NotNull
    private String agentType;      // 固定值: "customer-service"

    @NotNull
    @Size(min = 1, max = 1000)
    private String message;        // 用户消息

    private String sessionId;      // 会话ID（可选）

    // Getter和Setter
}
```

### 6.2 响应模型

#### ChatResponse
```java
public class ChatResponse {
    private boolean success;       // 成功标志
    private String response;       // Agent回复
    private String sessionId;      // 会话ID
    private String timestamp;      // 时间戳
    private Map<String, Object> metadata; // 元数据

    // Getter和Setter
}
```

## 7. 数据流转

### 7.1 订单查询流程

```
用户输入
  ↓
Agent理解意图
  ↓
调用queryOrder工具
  ├─ 提取订单号
  ├─ 查询订单数据库
  └─ 格式化返回结果
  ↓
Agent生成回复
  ↓
返回给用户
```

### 7.2 工单创建流程

```
用户请求创建工单
  ↓
Agent收集必要信息
  ├─ 订单号
  ├─ 问题类型
  └─ 问题描述
  ↓
调用createSupportTicket工具
  ├─ 验证参数
  ├─ 生成工单号
  ├─ 保存工单信息
  └─ 初始化状态
  ↓
返回工单信息
  ↓
Agent确认并告知后续流程
```

## 8. 参考资料

- [spec.md](./spec.md) - 功能规格
- [plan.md](./plan.md) - 实施计划
- [tasks.md](./tasks.md) - 任务拆解
- [README.md](./README.md) - 总体设计

---

**本文档详细描述了智能客服Agent的所有数据模型，是开发和维护的重要参考资料。**
