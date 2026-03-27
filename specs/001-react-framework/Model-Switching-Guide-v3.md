# 模型切换完整指南

**文档版本**: v3.0.0
**更新日期**: 2026-03-27
**项目版本**: 3.0.0

---

## 📋 概述

AgentScope Demo现在支持**多种LLM模型的自由切换**，包括：
- ✅ DashScope（阿里云通义千问）
- ✅ OpenAI（GPT系列）
- ✅ Claude（Anthropic系列）
- ✅ **企业私有模型**（所有OpenAI兼容的API）

---

## 🎯 支持的模型类型

### 1. DashScope（阿里云通义千问）
- **模型列表**: qwen-max, qwen-plus, qwen-turbo
- **API Key**: 通过环境变量 `DASHSCOPE_API_KEY` 配置
- **官方文档**: https://help.aliyun.com/zh/dashscope/

### 2. OpenAI
- **模型列表**: gpt-4, gpt-4-turbo, gpt-3.5-turbo
- **API Key**: 通过环境变量 `OPENAI_API_KEY` 配置
- **官方文档**: https://platform.openai.com/docs/

### 3. Claude（Anthropic）
- **模型列表**: claude-3-sonnet-20240229, claude-3-haiku-20240307
- **API Key**: 通过环境变量 `CLAUDE_API_KEY` 配置
- **官方文档**: https://docs.anthropic.com/

### 4. 企业私有模型 ⭐
- **要求**: 提供OpenAI兼容的API接口
- **支持范围**:
  - 企业自部署的LLM服务
  - 第三方LLM服务（如果提供OpenAI兼容API）
  - 私有化部署的开源模型（Llama, Qwen等）

---

## 🔧 配置方法

### 方法1: 修改默认模型（推荐）

在 `application.yml` 中修改 `default-provider`:

```yaml
llm:
  # 切换到OpenAI
  default-provider: openai

  # 或切换到企业私有模型
  # default-provider: enterprise

  providers:
    # ... 各provider配置
```

### 方法2: 配置企业私有模型

在 `application.yml` 中添加企业模型配置：

```yaml
llm:
  default-provider: enterprise  # 使用企业模型作为默认

  providers:
    enterprise:
      enabled: true
      api-key: ${ENTERPRISE_API_KEY:}  # 在环境变量中设置
      model: enterprise-model-v1  # 企业模型的名称
      base-url: https://your-llm.company.com/v1  # 企业API endpoint
      type: openai-compatible  # 必须设置为openai-compatible
```

**环境变量设置**:
```bash
# Linux/Mac
export ENTERPRISE_API_KEY=your-enterprise-api-key

# Windows PowerShell
$env:ENTERPRISE_API_KEY="your-enterprise-api-key"

# Windows CMD
set ENTERPRISE_API_KEY=your-enterprise-api-key
```

### 方法3: 配置多个provider并动态切换

```yaml
llm:
  default-provider: dashscope  # 默认使用DashScope

  providers:
    dashscope:
      enabled: true
      api-key: ${DASHSCOPE_API_KEY}
      model: qwen-max
      type: dashscope

    openai:
      enabled: true  # 启用OpenAI
      api-key: ${OPENAI_API_KEY}
      model: gpt-4
      base-url: https://api.openai.com/v1
      type: openai

    enterprise:
      enabled: true  # 启用企业模型
      api-key: ${ENTERPRISE_API_KEY}
      model: custom-model-v1
      base-url: https://internal-llm.company.com/v1
      type: openai-compatible
```

---

## 💻 使用方式

### 通过API切换模型

#### 1. 使用AgentFactory创建特定模型的Agent

```java
// 创建使用企业模型的Agent
ModelFactory modelFactory = new ModelFactory(modelConfig);

// 方法1: 使用工厂默认模型
BaseAgent agent = agentFactory.createCustomerServiceAgent(sessionId);

// 方法2: 动态切换到企业模型
Model enterpriseModel = modelFactory.createModel("enterprise");
// 然后使用这个model创建Agent
```

#### 2. 通过REST API切换模型

在 `application.yml` 中修改 `default-provider` 后重启应用，所有Agent将使用新模型。

---

## 🏢 企业私有模型配置示例

### 示例1: 使用本地部署的Llama模型

假设您有一个本地部署的Llama 2服务，提供OpenAI兼容的API：

```yaml
llm:
  default-provider: enterprise

  providers:
    enterprise:
      enabled: true
      api-key: dummy-key  # 本地模型可能不需要真实的key
      model: llama-2-13b-chat
      base-url: http://localhost:8000/v1
      type: openai-compatible
```

### 示例2: 使用企业内部的Qwen私服

假设企业内部部署了Qwen模型：

```yaml
llm:
  default-provider: qwen-enterprise

  providers:
    qwen-enterprise:
      enabled: true
      api-key: ${QWEN_ENTERPRISE_KEY}
      model: qwen-72b-chat
      base-url: https://llm.internal.company.com/v1
      type: openai-compatible
```

### 示例3: 使用第三方LLM服务

假设使用某个第三方LLM服务（如火山引擎、百度文心等），如果提供OpenAI兼容接口：

```yaml
llm:
  default-provider: third-party

  providers:
    third-party:
      enabled: true
      api-key: ${THIRD_PARTY_API_KEY}
      model: third-party-model
      base-url: https://api.third-party.com/v1
      type: openai-compatible
```

---

## ✅ 验证模型切换

### 1. 检查ModelFactory日志

启动应用后，查看日志确认模型加载：

```bash
# 日志输出示例
ModelFactory初始化完成，默认提供商: enterprise
模型实例创建成功: enterprise (模型: enterprise-model-v1, 类型: OpenAIChatModel)
```

### 2. 运行测试验证

```bash
mvn test -Dtest=ModelFactoryTest
```

所有测试应该通过（16/16）。

### 3. 通过API验证

启动应用后，调用客服或学习伴侣Agent：

```bash
curl -X POST http://localhost:8080/api/customer-service/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "你好"}'
```

检查Agent回复，确认使用了正确的模型。

---

## 🎨 高级用法

### 运行时动态注册自定义模型

如果您的企业私有模型有特殊的配置需求，可以通过代码注册：

```java
@Configuration
public class ModelConfiguration {

    @Bean
    public ModelFactory modelFactory(ModelConfig modelConfig) {
        ModelFactory factory = new ModelFactory(modelConfig);

        // 注册自定义模型提供商
        factory.registerModelProvider("custom-llm",
            (config) -> {
                // 创建自定义模型实例
                return OpenAIChatModel.builder()
                    .apiKey(config.getApiKey())
                    .modelName(config.getModel())
                    .baseUrl(config.getBaseUrl())
                    .build();
            }
        );

        return factory;
    }
}
```

### 多个模型并存

您可以同时配置多个provider，根据不同场景使用：

```yaml
llm:
  # 客服Agent使用企业模型
  # 学习伴侣Agent使用DashScope

  providers:
    dashscope:
      enabled: true
      # ...配置
    enterprise:
      enabled: true
      # ...配置
```

然后在AgentFactory中根据Agent类型选择不同的模型。

---

## 🔍 故障排查

### 问题1: "提供商未配置"

**错误信息**: `提供商 'enterprise' 未配置`

**解决方法**:
1. 检查 `application.yml` 中是否配置了 `llm.providers.enterprise`
2. 确认配置了 `api-key`, `model`, `base-url`, `type` 字段
3. 确保 `enabled: true`

### 问题2: "提供商未启用"

**错误信息**: `提供商 'enterprise' 未启用`

**解决方法**: 在 `application.yml` 中设置：
```yaml
llm:
  providers:
    enterprise:
      enabled: true  # 必须设置为true
```

### 问题3: "提供商配置无效"

**错误信息**: `提供商 'enterprise' 配置无效`

**解决方法**: 检查必填字段：
- ✅ `api-key`: 不能为空
- ✅ `model`: 不能为空
- ✅ `type`: 必须是 `openai-compatible` (企业模型)

### 问题4: API连接失败

**错误信息**: 无法连接到企业私有模型的API

**解决方法**:
1. 检查 `base-url` 是否正确
2. 确认API服务是否运行中
3. 验证 `api-key` 是否有效
4. 检查网络连接和防火墙设置

### 问题5: 不支持的模型类型

**错误信息**: `不支持的提供商: xxx`

**解决方法**:
1. 确保 `type` 字段设置为 `openai-compatible`
2. 或者在代码中通过 `registerModelProvider` 注册

---

## 📊 配置对比

| Provider | type字段 | base-url要求 | 支持状态 |
|----------|----------|--------------|---------|
| **DashScope** | dashscope | 不需要（使用默认） | ✅ 完全支持 |
| **OpenAI** | openai | 可选（默认官方） | ✅ 完全支持 |
| **Claude** | claude | 可选（默认官方） | ✅ 完全支持 |
| **企业私有** | openai-compatible | **必须** | ✅ 完全支持 |

---

## 🎉 成功案例

### 案例1: 从DashScope切换到企业模型

```yaml
# 修改前
llm:
  default-provider: dashscope

# 修改后
llm:
  default-provider: enterprise

  providers:
    enterprise:
      enabled: true
      api-key: sk-enterprise-xxx
      model: qwen-72b-chat
      base-url: https://llm.company.com/v1
      type: openai-compatible
```

**结果**: ✅ 应用重启后，所有Agent自动使用企业模型

### 案例2: 同时配置多个模型

```yaml
llm:
  default-provider: dashscope  # 默认使用DashScope

  providers:
    dashscope:
      enabled: true
      # ...配置
    openai:
      enabled: true
      # ...配置
    enterprise:
      enabled: true
      # ...配置
```

**结果**: ✅ 可以通过ModelFactory.createModel("enterprise")动态切换

---

## 🔗 相关文档

- [Model-Switching-Guide](../specs/001-react-framework/Model-Switching-Guide.md) - 原始模型切换指南
- [API使用指南](../specs/001-react-framework/API-Usage-Guide.md) - REST API使用说明
- [测试指南](../specs/testing/Testing-Guide.md) - 测试执行指南

---

## ✅ 功能验证清单

- [x] 支持DashScope模型
- [x] 支持OpenAI模型
- [x] 支持Claude模型
- [x] **支持企业私有模型（OpenAI兼容）**
- [x] 通过配置文件切换模型
- [x] 通过API动态切换模型
- [x] ModelFactory测试全部通过（16/16）
- [x] 完整的配置示例和文档

---

**模型切换功能已完全支持！现在可以自由切换到任何OpenAI兼容的企业私有模型！** 🎉

---

**维护者**: AgentScope Demo Team
**最后更新**: 2026-03-27
**项目版本**: 3.0.0
