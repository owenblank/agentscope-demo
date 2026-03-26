# MCP集成指南

## 快速开始

### 1. 启用MCP功能

在`application.yml`中配置：

```yaml
agent:
  mcp:
    enabled: true  # 启用MCP功能
    customer-service:
      server-url: http://localhost:3000/mcp
      transport-type: http
      timeout: 5000
```

### 2. 创建MCP工具

```java
// 创建客服MCP工具
McpCustomerServiceTool mcpTool = new McpCustomerServiceTool(
    "http://localhost:3000/mcp",  // MCP服务器URL
    true,                          // 启用
    5000                           // 超时时间5秒
);

// 检查服务可用性
if (mcpTool.isAvailable()) {
    String result = mcpTool.execute("{\"action\": \"query_order\", \"order_id\": \"12345\"}");
    System.out.println(result);
}
```

### 3. 集成到Agent

```java
// AgentFactory自动处理MCP工具集成
AgentFactory factory = new AgentFactory(chatModel, properties);

// 如果MCP启用，自动使用MCP工具
// 如果MCP不可用，自动降级到本地工具
BaseAgent agent = factory.createCustomerServiceAgent(sessionId);
```

## 功能详解

### 1. MCP工具接口

**McpTool接口**：

```java
public interface McpTool {
    // 执行工具调用
    String execute(String params);

    // 检查服务可用性
    boolean isAvailable();

    // 获取工具名称
    String getToolName();

    // 获取超时时间
    long getTimeout();
}
```

### 2. HTTP传输方式

**配置HTTP MCP工具**：

```yaml
agent:
  mcp:
    customer-service:
      server-url: http://localhost:3000/mcp
      transport-type: http
      timeout: 5000
```

**HTTP实现**：

```java
public class HttpMcpClient {

    private final RestTemplate restTemplate;
    private final String serverUrl;

    public String execute(McpRequest request) {
        // 发送HTTP POST请求到MCP服务器
        McpResponse response = restTemplate.postForObject(
            serverUrl,
            request,
            McpResponse.class
        );

        return response.getResult();
    }
}
```

### 3. stdio传输方式

**配置stdio MCP工具**：

```yaml
agent:
  mcp:
    customer-service:
      server-url: /usr/local/bin/mcp-tool
      transport-type: stdio
      timeout: 5000
```

**stdio实现**：

```java
public class StdioMcpClient {

    private final ProcessBuilder processBuilder;

    public String execute(McpRequest request) {
        try {
            // 启动子进程
            Process process = processBuilder.start();

            // 写入请求到stdin
            try (OutputStream stdin = process.getOutputStream()) {
                stdin.write(request.toJson().getBytes());
            }

            // 从stdout读取响应
            try (InputStream stdout = process.getInputStream()) {
                return new String(stdout.readAllBytes());
            }

        } catch (IOException e) {
            throw new McpExecutionException("stdio调用失败", e);
        }
    }
}
```

## MCP工具开发

### 1. 创建MCP服务器

**Python MCP服务器示例**：

```python
from mcp_server import Server, Tool

# 创建MCP服务器
server = Server("customer-service-mcp")

@server.tool()
def query_order(order_id: str) -> str:
    """查询订单信息"""
    # 实现订单查询逻辑
    order = get_order_from_db(order_id)
    return f"订单{order_id}：{order['status']}"

@server.tool()
def check_inventory(product_id: str) -> str:
    """检查库存信息"""
    inventory = get_inventory(product_id)
    return f"产品{product_id}库存：{inventory['quantity']}"

if __name__ == "__main__":
    # 启动HTTP服务器
    server.run_http(port=3000)
```

**Node.js MCP服务器示例**：

```javascript
const { Server } = require('@modelcontextprotocol/sdk/server');

// 创建MCP服务器
const server = new Server('customer-service-mcp', '1.0.0');

// 注册工具
server.registerTool({
    name: 'query_order',
    description: '查询订单信息',
    inputSchema: {
        type: 'object',
        properties: {
            order_id: { type: 'string', description: '订单ID' }
        },
        required: ['order_id']
    }
}, async (params) => {
    // 实现订单查询逻辑
    const order = await getOrderFromDB(params.order_id);
    return `订单${params.order_id}：${order.status}`;
});

// 启动服务器
server.start(3000);
```

### 2. 定义工具Schema

**MCP工具Schema格式**：

```json
{
  "name": "query_order",
  "description": "查询订单信息",
  "inputSchema": {
    "type": "object",
    "properties": {
      "order_id": {
        "type": "string",
        "description": "订单ID"
      },
      "include_details": {
        "type": "boolean",
        "description": "是否包含详细信息",
        "default": false
      }
    },
    "required": ["order_id"]
  }
}
```

### 3. 错误处理

**错误响应格式**：

```json
{
  "error": {
    "code": "INVALID_PARAMS",
    "message": "订单ID格式不正确"
  }
}
```

**Java客户端错误处理**：

```java
try {
    String result = mcpTool.execute(params);
} catch (McpServiceUnavailableException e) {
    log.error("MCP服务不可用: {}", e.getMessage());
    // 触发降级机制
} catch (McpExecutionException e) {
    log.error("MCP执行失败: {}", e.getMessage());
    // 返回错误信息或降级
}
```

## 配置说明

### 1. 基础配置

```yaml
agent:
  mcp:
    # 全局开关
    enabled: true

    # 客服MCP配置
    customer-service:
      # MCP服务器地址
      server-url: http://localhost:3000/mcp

      # 传输方式：http 或 stdio
      transport-type: http

      # 超时时间（毫秒）
      timeout: 5000

      # 重试次数
      retry-count: 3

      # 重试间隔（毫秒）
      retry-interval: 1000

    # 学习伴侣MCP配置
    study-partner:
      server-url: http://localhost:3001/mcp
      transport-type: http
      timeout: 5000
      retry-count: 3
      retry-interval: 1000
```

### 2. 高级配置

**连接池配置**：

```yaml
agent:
  mcp:
    # 连接池配置
    connection-pool:
      max-connections: 10
      max-per-route: 5
      connection-timeout: 5000
      connection-request-timeout: 3000
```

**熔断配置**：

```yaml
agent:
  mcp:
    # 熔断器配置
    circuit-breaker:
      enabled: true
      failure-threshold: 5
      recovery-timeout: 60000
      half-open-max-calls: 3
```

## 调试技巧

### 1. 启用详细日志

```yaml
logging:
  level:
    com.paic.pafa.agentscope.tool.mcp: DEBUG
```

### 2. 健康检查

```java
// 手动健康检查
McpCustomerServiceTool tool = ...;
boolean healthy = tool.isAvailable();
log.info("MCP服务健康状态: {}", healthy);

// 定期健康检查
@Scheduled(fixedRate = 60000)  // 每分钟检查一次
public void healthCheck() {
    for (McpTool tool : mcpTools) {
        if (!tool.isAvailable()) {
            log.warn("MCP工具不可用: {}", tool.getToolName());
        }
    }
}
```

### 3. 测试MCP服务

**使用curl测试**：

```bash
# 测试MCP服务
curl -X POST http://localhost:3000/mcp \
  -H "Content-Type: application/json" \
  -d '{
    "tool": "query_order",
    "params": {
      "order_id": "12345"
    }
  }'

# 健康检查
curl http://localhost:3000/mcp/health
```

**使用Postman测试**：

1. 创建新的POST请求
2. URL: `http://localhost:3000/mcp`
3. Headers: `Content-Type: application/json`
4. Body:
```json
{
  "tool": "query_order",
  "params": {
    "order_id": "12345"
  }
}
```

## 最佳实践

### 1. 服务部署

**Docker部署MCP服务**：

```dockerfile
# Dockerfile
FROM python:3.9-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install -r requirements.txt

COPY mcp_server.py .
EXPOSE 3000

CMD ["python", "mcp_server.py"]
```

**docker-compose.yml**：

```yaml
version: '3.8'
services:
  mcp-server:
    build: .
    ports:
      - "3000:3000"
    environment:
      - LOG_LEVEL=INFO
    healthcheck:
      test: ["CMD", "curl", "http://localhost:3000/health"]
      interval: 30s
      timeout: 10s
      retries: 3
```

### 2. 监控告警

**关键指标**：

- 可用性：MCP服务在线状态
- 响应时间：MCP调用延迟
- 错误率：MCP调用失败率
- 降级率：降级到本地工具的比例

**Prometheus监控**：

```java
@Component
public class McpMetrics {

    private final Counter mcpCalls;
    private final Counter mcpFailures;
    private final Timer mcpDuration;

    public McpMetrics(MeterRegistry registry) {
        this.mcpCalls = Counter.builder("mcp.calls.total")
            .tag("tool", "customer-service")
            .register(registry);

        this.mcpFailures = Counter.builder("mcp.failures.total")
            .tag("tool", "customer-service")
            .register(registry);

        this.mcpDuration = Timer.builder("mcp.duration")
            .tag("tool", "customer-service")
            .register(registry);
    }

    public void recordCall(String toolName, long duration, boolean success) {
        mcpCalls.increment();
        if (!success) {
            mcpFailures.increment();
        }
        mcpDuration.record(duration, TimeUnit.MILLISECONDS);
    }
}
```

### 3. 错误恢复

**重试机制**：

```java
public class McpToolWithRetry implements McpTool {

    private final McpTool delegate;
    private final int maxRetries;
    private final long retryInterval;

    @Override
    public String execute(String params) {
        int attempts = 0;
        Exception lastException = null;

        while (attempts < maxRetries) {
            try {
                return delegate.execute(params);
            } catch (Exception e) {
                lastException = e;
                attempts++;

                if (attempts < maxRetries) {
                    log.warn("MCP调用失败，{}ms后重试 ({}次)",
                             retryInterval, attempts);
                    try {
                        Thread.sleep(retryInterval);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        throw new McpExecutionException(
            "MCP调用失败，已重试" + maxRetries + "次",
            lastException
        );
    }
}
```

**熔断机制**：

```java
public class McpCircuitBreaker {

    private final int failureThreshold;
    private final long recoveryTimeout;
    private State state = State.CLOSED;
    private int failureCount = 0;
    private long lastFailureTime = 0;

    public String execute(Supplier<String> operation) {
        if (state == State.OPEN) {
            if (System.currentTimeMillis() - lastFailureTime > recoveryTimeout) {
                state = State.HALF_OPEN;
                log.info("熔断器进入半开状态");
            } else {
                throw new McpServiceUnavailableException(
                    "熔断器打开，服务暂时不可用"
                );
            }
        }

        try {
            String result = operation.get();

            if (state == State.HALF_OPEN) {
                state = State.CLOSED;
                failureCount = 0;
                log.info("熔断器恢复到关闭状态");
            }

            return result;

        } catch (Exception e) {
            failureCount++;
            lastFailureTime = System.currentTimeMillis();

            if (failureCount >= failureThreshold) {
                state = State.OPEN;
                log.error("熔断器打开，失败次数: {}", failureCount);
            }

            throw e;
        }
    }

    enum State {
        CLOSED,    // 正常状态
        OPEN,      // 熔断打开
        HALF_OPEN  // 半开状态
    }
}
```

## 故障排除

### 常见问题

| 问题 | 原因 | 解决方案 |
|------|------|----------|
| MCP服务不可达 | 网络问题或服务未启动 | 检查服务状态和网络连接 |
| 超时错误 | MCP服务响应慢 | 增加超时时间或优化服务性能 |
| 格式错误 | 参数格式不匹配 | 验证参数格式，查看MCP文档 |
| 认证失败 | API密钥错误 | 检查认证配置 |
| 降级频繁 | MCP服务不稳定 | 修复MCP服务或优化降级策略 |

### 调试步骤

1. **检查配置**：
   - 确认`enabled: true`
   - 验证`server-url`正确
   - 检查超时设置

2. **测试网络**：
   ```bash
   # 测试MCP服务可达性
   curl http://localhost:3000/mcp/health

   # 测试端口开放
   telnet localhost 3000
   ```

3. **查看日志**：
   ```bash
   # 查看应用日志
   tail -f logs/agentscope-demo.log | grep MCP

   # 查看MCP服务日志
   tail -f /var/log/mcp-server.log
   ```

4. **监控指标**：
   - 检查MCP调用成功率
   - 查看响应时间分布
   - 分析降级触发原因

---

**文档版本**: 1.0.0
**最后更新**: 2026-03-24
