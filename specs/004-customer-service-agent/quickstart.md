# 智能客服Agent快速开始指南

## 文档信息
- **文档编号**: SDD-004-QUICKSTART
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

本指南将帮助您快速上手智能客服Agent，在10分钟内完成从配置到使用的全过程。

## 2. 前置条件

### 2.1 环境要求
- Java 17+
- Maven 3.8+
- DashScope API密钥

### 2.2 获取API密钥
访问[阿里云DashScope控制台](https://dashscope.console.aliyun.com/)创建API密钥

## 3. 快速配置

### 3.1 设置环境变量

**Linux/macOS**:
```bash
export DASHSCOPE_API_KEY=your-api-key-here
```

**Windows**:
```cmd
set DASHSCOPE_API_KEY=your-api-key-here
```

### 3.2 配置文件

确保`application.yml`包含以下配置：

```yaml
agentscope:
  dashscope:
    api-key: ${DASHSCOPE_API_KEY}
    model: qwen-max

  memory:
    type: long-term
    max-messages: 100
    storage-path: ./data/memory/customer-service
```

## 4. 启动应用

```bash
mvn spring-boot:run
```

成功启动后会看到：
```
Started AgentScopeDemoApplication in 5.2 seconds
```

## 5. 测试客服Agent

### 5.1 方式1: 使用curl

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "你好，我需要帮助"
  }'
```

**预期响应**:
```json
{
  "success": true,
  "response": "您好！我是智能客服助手，很高兴为您服务。请问有什么可以帮助您的？",
  "sessionId": "customer-session-001",
  "timestamp": "2026-03-19T10:30:00"
}
```

### 5.2 方式2: 使用Postman

1. **创建请求**
   - 方法: POST
   - URL: http://localhost:8080/api/agents/chat
   - Headers: Content-Type: application/json

2. **设置Body**
   ```json
   {
     "agentType": "customer-service",
     "message": "帮我查一下订单ORD-2024-001"
   }
   ```

3. **发送请求**查看响应

## 6. 常用对话示例

### 6.1 订单查询

**用户**: "帮我查一下订单ORD-2024-001"

**Agent回复**:
```
您好！我来帮您查询订单ORD-2024-001。

找到订单信息：
订单号：ORD-2024-001
产品：无线蓝牙耳机
金额：299.00元
状态：已发货
下单时间：2026-03-19 10:30

还需要其他帮助吗？
```

### 6.2 产品咨询

**用户**: "你们的耳机怎么样？"

**Agent回复**:
```
您好！我们的无线蓝牙耳机有以下特点：

1. 音质出色：采用蓝牙5.0，连接稳定
2. 续航持久：单次充电可使用8小时
3. 佩戴舒适：人体工学设计
4. 价格实惠：现价299元

您想了解哪方面的详细信息呢？
```

### 6.3 物流查询

**用户**: "我的订单物流到哪了？"

**Agent回复**:
```
您好！请问您的订单号是多少？

（用户提供订单号后）

为您查询订单ORD-2024-001的物流信息：

承运商：顺丰速运
运单号：SF1234567890
当前状态：派送中
物流轨迹：已揽收 → 运输中 → 派送中

预计今天可以送达，请保持电话畅通。
```

### 6.4 退货咨询

**用户**: "我想退货"

**Agent回复**:
```
您好！关于退货，我们的政策是：

电子产品退换货政策：
1. 7天无理由退货（未拆封）
2. 15天质量问题换货
3. 一年质保

请问您是因为什么原因想要退货呢？我可以帮您处理。
```

## 7. API接口说明

### 7.1 对话接口

**请求**:
```http
POST /api/agents/chat
Content-Type: application/json

{
  "agentType": "customer-service",
  "message": "用户消息",
  "sessionId": "可选的会话ID"
}
```

**响应**:
```json
{
  "success": true,
  "response": "Agent回复内容",
  "sessionId": "会话ID",
  "timestamp": "时间戳"
}
```

### 7.2 查询历史

**请求**:
```http
GET /api/agents/customer-service/history?sessionId=customer-001
```

**响应**:
```json
[
  {
    "role": "user",
    "content": "你好"
  },
  {
    "role": "assistant",
    "content": "您好！有什么可以帮助您的？"
  }
]
```

### 7.3 清空历史

**请求**:
```http
DELETE /api/agents/customer-service/history?sessionId=customer-001
```

## 8. 会话管理

### 8.1 多轮对话

使用sessionId保持多轮对话：

```bash
# 第一轮
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "帮我查订单",
    "sessionId": "my-session"
  }'

# 第二轮（继续之前的对话）
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "订单ORD-2024-001",
    "sessionId": "my-session"
  }'
```

### 8.2 查看对话历史

```bash
curl http://localhost:8080/api/agents/customer-service/history?sessionId=my-session
```

### 8.3 清空对话历史

```bash
curl -X DELETE http://localhost:8080/api/agents/customer-service/history?sessionId=my-session
```

## 9. 模拟数据说明

### 9.1 预置订单

项目预置了以下测试订单：

| 订单号 | 产品 | 金额 | 状态 |
|--------|------|------|------|
| ORD-2024-001 | 无线蓝牙耳机 | 299.00元 | 已发货 |
| ORD-2024-002 | 智能手表 | 599.00元 | 已付款 |
| ORD-2024-003 | 移动电源 | 99.00元 | 已完成 |

### 9.2 预置产品

| 产品ID | 名称 | 类别 | 价格 |
|--------|------|------|------|
| PROD-001 | 无线蓝牙耳机 | 电子产品 | 299.00元 |
| PROD-002 | 智能手表 | 电子产品 | 599.00元 |
| PROD-003 | 移动电源 | 电子产品 | 99.00元 |

### 9.3 预置物流

- **顺丰速运**: SF1234567890（订单ORD-2024-001）
- **中通快递**: ZT9876543210（订单ORD-2024-002）
- **圆通速递**: YT1122334455（订单ORD-2024-003）

## 10. 常见问题

### Q1: Agent响应慢怎么办？

**A**:
- 检查网络连接
- 确认API密钥正确
- 查看日志文件定位问题

### Q2: 找不到订单？

**A**:
- 确认订单号格式：ORD-2024-001
- 使用预置的测试订单
- 检查是否输入正确

### Q3: 工具调用失败？

**A**:
- 查看日志中的错误信息
- 确认工具已正确注册
- 检查工具参数是否正确

### Q4: 如何添加新订单？

**A**:
在CustomerServiceTool中添加：
```java
@PostConstruct
public void initData() {
    Order newOrder = new Order();
    newOrder.setId("ORD-2024-004");
    // ... 设置其他字段
    orderDatabase.put(newOrder.getId(), newOrder);
}
```

### Q5: 如何修改系统提示词？

**A**:
编辑文件：`src/main/resources/prompts/customer-service-prompt.md`

## 11. 进阶使用

### 11.1 自定义欢迎语

在系统提示词中添加：
```markdown
当用户第一次打招呼时，请说：
"您好！欢迎来到XX商城，我是您的专属客服。我可以帮您："
1. 查询订单
2. 产品咨询
3. 物流跟踪
4. 售后服务

请问有什么可以帮助您的？
```

### 11.2 添加业务规则

在系统提示词中定义：
```markdown
业务规则：
1. 订单金额大于500元免运费
2. VIP客户享受9折优惠
3. 电子产品7天无理由退货
4. 服装类支持15天换货
```

### 11.3 自定义工具

创建新工具方法：
```java
@AgentTool(name = "check_vip_status")
public String checkVipStatus(
    @ToolParam(description = "用户ID")
    String userId
) {
    // 查询VIP状态
    boolean isVip = vipService.isVip(userId);
    return isVip ? "是VIP客户" : "不是VIP客户";
}
```

然后在Agent中注册：
```java
registerTool(new VipTool());
```

## 12. 下一步

### 12.1 深入学习
- 阅读[README.md](./README.md) - 客服Agent设计
- 阅读[spec.md](./spec.md) - 功能规格
- 阅读[data-model.md](./data-model.md) - 数据模型

### 12.2 实践项目
1. 添加真实数据库连接
2. 实现订单创建功能
3. 集成真实物流API
4. 添加情感分析功能

### 12.3 性能优化
1. 实现响应缓存
2. 优化数据库查询
3. 添加并发处理
4. 实现异步工具调用

## 13. 参考资料

- [项目README](../../README.md) - 项目总体说明
- [CLAUDE.md](../../CLAUDE.md) - Claude Code使用指南
- [001-react-framework](../001-react-framework/) - ReAct框架文档

---

**恭喜！您已经掌握了智能客服Agent的基础使用，现在可以开始构建自己的客服系统了！**
