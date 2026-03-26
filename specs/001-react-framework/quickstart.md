# ReAct框架快速开始指南

## 文档信息
- **文档编号**: SDD-001-QUICKSTART
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

本指南将帮助您快速上手AgentScope ReAct Agent框架，在30分钟内完成环境搭建、项目运行和基本使用。

## 2. 环境准备

### 2.1 系统要求

**必需软件**:
- Java JDK 17+
- Maven 3.8+
- IDE（IntelliJ IDEA推荐）
- Git（可选）

**推荐配置**:
- 内存: 4GB+
- 磁盘: 2GB可用空间
- 网络: 能访问阿里云服务

### 2.2 安装检查

#### 检查Java版本
```bash
java -version
# 输出示例: java version "17.0.2"
```

#### 检查Maven版本
```bash
mvn -version
# 输出示例: Apache Maven 3.8.6
```

### 2.3 获取API密钥

1. 访问[阿里云DashScope控制台](https://dashscope.console.aliyun.com/)
2. 登录或注册账号
3. 创建API Key
4. 保存API Key（后续配置使用）

## 3. 项目设置

### 3.1 克隆项目

```bash
git clone https://github.com/your-org/agentscope-demo.git
cd agentscope-demo
```

### 3.2 配置环境变量

**Linux/macOS**:
```bash
export DASHSCOPE_API_KEY=your-api-key-here
```

**Windows (PowerShell)**:
```powershell
$env:DASHSCOPE_API_KEY="your-api-key-here"
```

**Windows (CMD)**:
```cmd
set DASHSCOPE_API_KEY=your-api-key-here
```

**推荐**: 在IDE中配置环境变量
- IntelliJ IDEA: Run → Edit Configurations → Environment Variables

### 3.3 验证配置

检查`application.yml`配置文件:

```yaml
agentscope:
  dashscope:
    api-key: ${DASHSCOPE_API_KEY}  # 应该从环境变量读取
    model: qwen-max
  memory:
    type: long-term
    max-messages: 100
```

## 4. 构建和运行

### 4.1 编译项目

```bash
mvn clean install
```

**预期输出**:
```
[INFO] BUILD SUCCESS
[INFO] Total time:  30.5 s
```

### 4.2 运行应用

**方式1: 使用Maven**
```bash
mvn spring-boot:run
```

**方式2: 使用Java**
```bash
java -jar target/agentscope-demo-1.0.0.jar
```

**方式3: 在IDE中运行**
- 找到`AgentScopeDemoApplication.java`
- 右键 → Run 'AgentScopeDemoApplication'

**成功标志**:
```
Started AgentScopeDemoApplication in 5.2 seconds
```

### 4.3 验证运行

访问健康检查端点:
```bash
curl http://localhost:8080/actuator/health
```

预期响应:
```json
{
  "status": "UP"
}
```

## 5. 快速测试

### 5.1 测试客服Agent

#### 使用curl

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "你好，我需要帮助"
  }'
```

#### 使用Postman

1. 创建POST请求: `http://localhost:8080/api/agents/chat`
2. 设置Headers: `Content-Type: application/json`
3. 设置Body:
   ```json
   {
     "agentType": "customer-service",
     "message": "你好，我需要帮助"
   }
   ```
4. 发送请求

#### 预期响应

```json
{
  "success": true,
  "response": "您好！我是智能客服助手，有什么可以帮助您的？",
  "sessionId": "session-abc123",
  "timestamp": "2026-03-19T10:30:00"
}
```

### 5.2 测试学习伴侣

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "请解释一下什么是机器学习"
  }'
```

### 5.3 测试工具调用

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "customer-service",
    "message": "现在几点了？"
  }'
```

这将触发TimeTool的调用。

## 6. 核心概念

### 6.1 ReAct循环

ReAct是"Reasoning + Acting"的缩写，让AI能够：
1. **思考**: 分析问题需要做什么
2. **行动**: 调用相应的工具
3. **观察**: 查看工具执行结果
4. **迭代**: 基于结果继续处理

**示例**:
```
用户: 帮我计算25的平方根

思考: 需要调用计算器工具
行动: sqrt(25)
观察: 结果是5.0
回复: 25的平方根是5.0
```

### 6.2 Agent类型

项目提供两种Agent:

#### CustomerServiceAgent（客服Agent）
**功能**:
- 订单查询
- 产品咨询
- 物流查询
- 售后服务

**可用工具**:
- TimeTool: 时间查询
- CalculatorTool: 计算功能
- CustomerServiceTool: 客服专用工具

#### StudyPartnerAgent（学习伴侣）
**功能**:
- 知识点讲解
- 学习建议
- 练习题生成
- 答案检查

**可用工具**:
- TimeTool: 时间查询
- CalculatorTool: 计算功能
- StudyTool: 学习专用工具

### 6.3 记忆管理

Agent支持两种记忆模式:

#### InMemoryMemory（内存记忆）
- 数据存储在内存中
- 重启后丢失
- 适合临时对话

#### LongTermMemory（持久化记忆）
- 数据保存到JSON文件
- 重启后保留
- 适合长期对话

## 7. 进阶使用

### 7.1 多轮对话

使用sessionId保持多轮对话:

```bash
# 第一轮
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "我想学习Python",
    "sessionId": "my-study-session"
  }'

# 第二轮（继续之前的对话）
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "从哪里开始？",
    "sessionId": "my-study-session"
  }'
```

### 7.2 查看对话历史

```bash
curl http://localhost:8080/api/agents/study-partner/history
```

### 7.3 清空对话历史

```bash
curl -X DELETE http://localhost:8080/api/agents/study-partner/history
```

### 7.4 获取Agent类型

```bash
curl http://localhost:8080/api/agents/types
```

响应:
```json
[
  {
    "type": "customer-service",
    "name": "智能客服",
    "description": "提供客户服务支持"
  },
  {
    "type": "study-partner",
    "name": "学习伴侣",
    "description": "辅助学习和知识讲解"
  }
]
```

## 8. 创建自定义Agent

### 8.1 快速示例

创建一个简单的翻译Agent:

```java
package com.paic.pafa.agentscope.agent;

import com.paic.pafa.agentscope.agent.base.BaseAgent;
import com.paic.pafa.agentscope.memory.Memory;
import io.agentscope.core.LLMModel;
import org.springframework.stereotype.Component;

@Component
public class TranslatorAgent extends BaseAgent {

    public TranslatorAgent(LLMModel llmModel, Memory memory) {
        super(
            "TranslatorAgent",
            "你是一个专业的翻译助手，可以帮助用户翻译各种语言的文本。",
            llmModel,
            memory
        );
        // 可以注册翻译工具
        // registerTool(new TranslationTool());
    }
}
```

### 8.2 注册自定义Agent

在AgentFactory中注册:

```java
public BaseAgent createAgent(String type) {
    switch (type) {
        case "customer-service":
            return new CustomerServiceAgent(...);
        case "study-partner":
            return new StudyPartnerAgent(...);
        case "translator":  // 新增
            return new TranslatorAgent(...);
        default:
            throw new IllegalArgumentException("Unknown type");
    }
}
```

### 8.3 使用自定义Agent

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "translator",
    "message": "请将Hello翻译成中文"
  }'
```

## 9. 常见问题

### 9.1 编译错误

**问题**: Maven编译失败

**解决方案**:
```bash
# 清理并重新编译
mvn clean install -U

# 检查Java版本
java -version  # 必须是17+
```

### 9.2 API密钥问题

**问题**: DashScope API认证失败

**解决方案**:
1. 确认环境变量已设置
2. 检查API Key是否正确
3. 验证网络连接

```bash
# 验证环境变量
echo $DASHSCOPE_API_KEY  # Linux/macOS
echo %DASHSCOPE_API_KEY% # Windows
```

### 9.3 端口占用

**问题**: 端口8080已被占用

**解决方案**:

修改`application.yml`:
```yaml
server:
  port: 8081  # 改为其他端口
```

### 9.4 内存不足

**问题**: 运行时内存溢出

**解决方案**:

增加JVM内存:
```bash
java -Xmx2g -Xms1g -jar target/agentscope-demo-1.0.0.jar
```

或在Maven中配置:
```xml
<plugin>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-maven-plugin</artifactId>
  <configuration>
    <arguments>
      <argument>-Xmx2g</argument>
      <argument>-Xms1g</argument>
    </arguments>
  </configuration>
</plugin>
```

### 9.5 LLM响应慢

**问题**: Agent响应时间过长

**可能原因**:
- 网络延迟
- LLM服务负载高
- 工具调用次数多

**解决方案**:
- 检查网络连接
- 减少工具调用
- 考虑使用缓存

## 10. 下一步

### 10.1 深入学习

1. **阅读详细文档**
   - [README.md](./README.md) - 框架总体设计
   - [API-Reference.md](./API-Reference.md) - API参考
   - [Best-Practices.md](./Best-Practices.md) - 最佳实践

2. **学习工具开发**
   - [Tool-Development-Guide.md](../002-tools/Tool-Development-Guide.md)
   - 创建自定义工具

3. **理解记忆管理**
   - [Memory-Usage-Guide.md](../003-memory/Memory-Usage-Guide.md)
   - 选择合适的记忆策略

### 10.2 实践项目

1. **简单任务**
   - 创建一个天气查询Agent
   - 创建一个待办事项管理Agent

2. **中等任务**
   - 创建一个代码助手Agent
   - 创建一个数据分析Agent

3. **复杂任务**
   - 创建多Agent协作系统
   - 集成外部API和服务

### 10.3 参与社区

- 提交Issue报告问题
- 贡献代码改进功能
- 分享使用经验

## 11. 附录

### 11.1 完整配置示例

```yaml
# application.yml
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

server:
  port: 8080

spring:
  application:
    name: agentscope-demo
```

### 11.2 常用命令

```bash
# 编译
mvn clean install

# 运行
mvn spring-boot:run

# 测试
mvn test

# 打包
mvn package

# 跳过测试打包
mvn package -DskipTests
```

### 11.3 目录结构

```
agentscope-demo/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/paic/pafa/agentscope/
│   │   │       ├── agent/         # Agent实现
│   │   │       ├── config/        # 配置类
│   │   │       ├── controller/    # 控制器
│   │   │       ├── memory/        # 记忆管理
│   │   │       └── tool/          # 工具实现
│   │   └── resources/
│   │       ├── application.yml    # 配置文件
│   │       └── prompts/           # 提示词文件
│   └── test/                      # 测试代码
├── specs/                         # 文档
├── pom.xml                        # Maven配置
└── README.md                      # 项目说明
```

## 12. 获取帮助

- **文档**: 查看[specs/README.md](../README.md)
- **示例**: 查看[项目README](../../README.md)
- **问题**: 提交[GitHub Issue](https://github.com/your-org/agentscope-demo/issues)

---

**恭喜！您已经完成了ReAct框架的快速开始。现在可以开始构建自己的AI Agent了！**
