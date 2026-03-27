# AgentScope Demo API使用指南

**文档版本**: v3.0.0
**更新日期**: 2026-03-27
**项目版本**: 3.0.0

## 概述

AgentScope Demo提供完整的REST API，支持客服Agent和学习伴侣Agent。本项目基于AgentScope官方框架（v1.0.9），集成了AutoContextMemory、MCP工具、RAG知识库等高级功能。

**核心特性**:
- ✅ 100%使用agentscope-core官方组件
- ✅ 官方AutoContextMemory模块（自动记忆压缩和上下文卸载）
- ✅ MCP工具集成（支持HTTP客户端和降级机制）
- ✅ RAG知识库（DashScope Embedding + 向量检索）
- ✅ Skills技能系统（ClasspathSkillRepository）

---

## 🏗️ 技术架构

### 框架组件
- **AgentScope Core**: 1.0.9
- **Spring Boot**: 3.2.0
- **Java**: 17
- **Memory管理**:
  - InMemoryMemory（短期记忆）
  - FilePersistentMemory（长期记忆）
  - AutoContextMemory（自动压缩，官方模块）
- **工具系统**:
  - 本地工具（Time, Calculator, Weather等）
  - MCP工具（支持HTTP传输和自动降级）
- **RAG系统**:
  - DashScope Embedding API
  - 产品知识库（ProductKnowledge）
  - FAQ知识库（FAQKnowledge）
  - 学科知识库（SubjectKnowledge）

---

## 🏢 客服Agent API

### 基础信息

- **基础路径**: `/api/customer-service`
- **用途**: 智能客服助手，处理订单查询、产品咨询、售后支持等
- **记忆类型**: 短期记忆（会话内）
- **支持功能**: 订单查询、产品咨询、售后支持、时间查询、计算器

### API端点

#### 1. 客服聊天接口
```http
POST /api/customer-service/chat
Content-Type: application/json

{
  "message": "我想查询我的订单",
  "sessionId": "optional-session-id",
  "clearHistory": false
}
```

**响应示例**:
```json
{
  "reply": "您好！请问您要查询哪个订单？请提供订单号。",
  "sessionId": "generated-or-provided-session-id",
  "statistics": "客服Agent统计:\n- 注册工具数: 3\n- 记忆类型: InMemoryMemory...",
  "timestamp": 1713528000000,
  "success": true
}
```

#### 2. 批量客服问题处理
```http
POST /api/customer-service/batch-chat
Content-Type: application/json

{
  "messages": [
    "营业时间是几点？",
    "怎么退换货？",
    "有什么优惠活动？"
  ],
  "sessionId": "optional-session-id"
}
```

**响应示例**:
```json
{
  "success": true,
  "replies": [
    "我们的营业时间是9:00-18:00...",
    "退换货流程如下...",
    "目前有以下优惠活动..."
  ],
  "sessionId": "session-id",
  "duration": 1250,
  "timestamp": 1713528000000
}
```

#### 3. 清空客服会话历史
```http
DELETE /api/customer-service/history?sessionId=session-id
```

#### 4. 重置客服会话
```http
POST /api/customer-service/reset?sessionId=session-id
```

#### 5. 获取客服会话统计
```http
GET /api/customer-service/statistics?sessionId=session-id
```

#### 6. 搜索客服历史记录
```http
GET /api/customer-service/history/search?sessionId=session-id&keyword=订单
```

#### 7. 获取最近的客服对话
```http
GET /api/customer-service/history/recent?sessionId=session-id&count=10
```

#### 8. 压缩客服记忆
```http
POST /api/customer-service/memory/compress?sessionId=session-id
```

#### 9. 获取客服会话时长
```http
GET /api/customer-service/session-duration?sessionId=session-id
```

#### 10. 客服健康检查
```http
GET /api/customer-service/health
```

---

## 📚 学习伴侣Agent API

### 基础信息

- **基础路径**: `/api/study-partner`
- **用途**: 智能学习伴侣，提供个性化学习体验和教学支持
- **记忆类型**: 长期记忆（跨会话持久化）
- **支持功能**: 知识点讲解、练习题生成、答案批改、学习进度跟踪

### API端点

#### 1. 学习伴侣聊天接口
```http
POST /api/study-partner/chat
Content-Type: application/json

{
  "message": "我想学习Python编程",
  "sessionId": "optional-session-id",
  "clearHistory": false
}
```

**响应示例**:
```json
{
  "reply": "太好了！Python是一门很棒的编程语言。让我们从基础开始学习...",
  "sessionId": "generated-or-provided-session-id",
  "statistics": "📈 学习伴侣统计:\n- 注册工具数: 3\n- 记忆类型: FilePersistentMemory...",
  "timestamp": 1713528000000,
  "success": true
}
```

#### 2. 批量回答学习问题
```http
POST /api/study-partner/batch-answer
Content-Type: application/json

{
  "questions": [
    "什么是函数？",
    "如何定义变量？",
    "循环语句怎么用？"
  ],
  "sessionId": "optional-session-id"
}
```

#### 3. 清空学习会话历史
```http
DELETE /api/study-partner/history?sessionId=session-id
```

#### 4. 重置学习会话（保留长期记忆）
```http
POST /api/study-partner/reset?sessionId=session-id
```

#### 5. 完全重置（包括长期记忆）
```http
POST /api/study-partner/full-reset?sessionId=session-id
```

#### 6. 获取学习进度报告
```http
GET /api/study-partner/progress-report?sessionId=session-id
```

#### 7. 生成学习建议
```http
GET /api/study-partner/study-advice?subject=数学&level=中级
```

#### 8. 创建学生学习档案
```http
POST /api/study-partner/student-profile
Content-Type: application/json

{
  "studentId": "student-001",
  "name": "张三",
  "grade": "高二",
  "interests": ["数学", "物理", "编程"]
}
```

#### 9. 获取学习统计信息
```http
GET /api/study-partner/statistics?sessionId=session-id
```

#### 10. 搜索学习历史
```http
GET /api/study-partner/history/search?sessionId=session-id&keyword=函数
```

#### 11. 获取学习摘要
```http
GET /api/study-partner/learning-summary?sessionId=session-id
```

#### 12. 获取最近的学习记录
```http
GET /api/study-partner/recent-learning?sessionId=session-id&count=10
```

#### 13. 压缩学习记忆
```http
POST /api/study-partner/memory/compress?sessionId=session-id
```

#### 14. 清理过期的学习记录
```http
POST /api/study-partner/memory/cleanup?sessionId=session-id
```

#### 15. 获取鼓励语
```http
GET /api/study-partner/encouragement
```

#### 16. 学习伴侣健康检查
```http
GET /api/study-partner/health
```

---

## 🔧 通用Agent API（向后兼容）

### 基础信息

- **基础路径**: `/api/agents`
- **说明**: 保留的通用API，支持通过agentType参数选择Agent类型

### API端点

#### 1. 通用聊天接口
```http
POST /api/agents/chat
Content-Type: application/json

{
  "agentType": "customer-service",  // 或 "study-partner"
  "message": "用户消息",
  "sessionId": "optional-session-id",
  "clearHistory": false
}
```

#### 2. 清空会话历史
```http
DELETE /api/agents/history?agentType=customer-service&sessionId=session-id
```

#### 3. 获取支持的Agent类型
```http
GET /api/agents/types
```

#### 4. 健康检查
```http
GET /api/agents/health
```

---

## 📋 使用示例

### cURL示例

#### 客服Agent
```bash
# 基础对话
curl -X POST http://localhost:8080/api/customer-service/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "你好，我想查询订单"
  }'

# 批量处理
curl -X POST http://localhost:8080/api/customer-service/batch-chat \
  -H "Content-Type: application/json" \
  -d '{
    "messages": ["营业时间", "退换货政策"],
    "sessionId": "cs-001"
  }'

# 获取统计信息
curl -X GET "http://localhost:8080/api/customer-service/statistics?sessionId=cs-001"
```

#### 学习伴侣Agent
```bash
# 基础对话
curl -X POST http://localhost:8080/api/study-partner/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "我想学习Python"
  }'

# 生成学习建议
curl -X GET "http://localhost:8080/api/study-partner/study-advice?subject=数学&level=初级"

# 获取鼓励语
curl -X GET http://localhost:8080/api/study-partner/encouragement
```

### JavaScript示例

```javascript
// 客服Agent
async function customerServiceChat() {
  const response = await fetch('http://localhost:8080/api/customer-service/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      message: '我想查询订单',
      sessionId: 'cs-001'
    })
  });

  const data = await response.json();
  console.log(data.reply);
}

// 学习伴侣Agent
async function studyPartnerChat() {
  const response = await fetch('http://localhost:8080/api/study-partner/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      message: '我想学习函数的概念',
      sessionId: 'study-001'
    })
  });

  const data = await response.json();
  console.log(data.reply);
}
```

### Python示例

```python
import requests

# 客服Agent
def customer_service_chat():
    url = "http://localhost:8080/api/customer-service/chat"
    payload = {
        "message": "我想查询订单",
        "sessionId": "cs-001"
    }
    response = requests.post(url, json=payload)
    data = response.json()
    print(data["reply"])

# 学习伴侣Agent
def study_partner_chat():
    url = "http://localhost:8080/api/study-partner/chat"
    payload = {
        "message": "我想学习Python",
        "sessionId": "study-001"
    }
    response = requests.post(url, json=payload)
    data = response.json()
    print(data["reply"])
```

---

## 📊 响应格式说明

### 成功响应
```json
{
  "success": true,
  "reply": "Agent的回复内容",
  "sessionId": "会话ID",
  "timestamp": 1713528000000
}
```

### 错误响应
```json
{
  "success": false,
  "reply": "错误信息",
  "timestamp": 1713528000000
}
```

---

## 🔒 错误处理

### HTTP状态码

- `200 OK` - 请求成功
- `400 Bad Request` - 参数错误
- `500 Internal Server Error` - 服务器错误
- `429 Too Many Requests` - 请求过于频繁（如启用速率限制）

### 常见错误

| 错误信息 | 原因 | 解决方案 |
|---------|------|---------|
| 消息内容不能为空 | message参数为空 | 提供有效的消息内容 |
| 会话ID不能为空 | sessionId参数为空 | 提供有效的会话ID |
| 不支持的Agent类型 | agentType参数错误 | 使用customer-service或study-partner |

---

## 🚀 性能建议

### 会话ID管理
- **客服Agent**: 可以每次对话使用新的sessionId，或保持短期会话
- **学习伴侣Agent**: 建议保持固定的sessionId以维持长期记忆

### 批量操作
- 使用批量接口可以提高效率
- 建议批量操作不超过10个请求

### 缓存策略
- 系统会自动缓存Agent实例
- 不需要手动管理Agent生命周期

---

## 📈 监控和健康检查

### 客服Agent健康检查
```bash
curl http://localhost:8080/api/customer-service/health
```

### 学习伴侣Agent健康检查
```bash
curl http://localhost:8080/api/study-partner/health
```

### 通用健康检查
```bash
curl http://localhost:8080/api/agents/health
```

---

## 🆕 新功能特性（v3.0.0）

### 1. AutoContextMemory官方模块集成
- **自动记忆压缩**: 基于token阈值和消息数量自动压缩
- **上下文卸载**: 支持长时间对话的上下文管理
- **事件跟踪**: 记录所有压缩和卸载事件
- **API支持**:
  ```java
  // 显式触发记忆压缩
  agent.compressMemory();

  // 上下文卸载和重载
  agent.offloadContext();
  agent.reloadContext();

  // 获取记忆统计
  String stats = agent.getMemoryStats();
  ```

### 2. MCP工具集成
- **HTTP客户端**: 真实的MCP协议支持
- **自动降级**: MCP失败时自动切换到本地工具
- **健康检查**: 支持MCP服务器健康检查
- **配置支持**:
  ```yaml
  mcp:
    enabled: true
    customer-service:
      server-url: http://localhost:3000/mcp
      timeout: 5000
  ```

### 3. RAG知识库支持
- **DashScope Embedding**: 文本向量化（1536维）
- **向量检索**: 基于相似度的知识检索
- **知识库类型**:
  - ProductKnowledge（产品知识库）
  - FAQKnowledge（常见问题知识库）
  - SubjectKnowledge（学科知识库）
- **检索配置**:
  ```java
  List<Document> results = knowledge.retrieve(query,
      RetrieveConfig.builder()
          .limit(5)
          .scoreThreshold(0.6)
          .build());
  ```

### 4. Skills技能系统
- **ClasspathSkillRepository**: 从classpath加载技能
- **AgentSkill**: 技能定义和元数据
- **技能类型**:
  - conversation-skill（对话技能）
  - learning-skill（学习技能）
  - calculation-skill（计算技能）
  - problem-solving-skill（解题技能）
  - creative-writing-skill（写作技能）

### 5. 独立API路径
- 每个Agent有独立的API路径前缀
- 更清晰的API结构和功能划分

### 6. 增强的功能
- **客服Agent**: 批量处理、历史搜索、会话统计、RAG产品查询
- **学习伴侣Agent**: 学习进度跟踪、学习建议、学生档案管理、RAG学科知识

### 7. 向后兼容
- 保留原有通用API `/api/agents`
- 现有客户端无需修改即可继续使用

---

## 📞 技术支持

如有问题或建议，请参考：
- [项目主文档](../README.md)
- [模型切换指南](Model-Switching-Guide.md)
- [代码优化分析](Code-Optimization-Analysis.md)
- [测试指南](Testing-Guide.md)

---

**API版本**: 3.0.0
**更新日期**: 2026-03-26
**维护团队**: AgentScope Demo Team