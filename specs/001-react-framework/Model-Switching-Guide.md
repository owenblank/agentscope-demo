# Agent模型切换功能使用指南

## 概述

AgentScope Demo现在支持灵活的LLM模型切换，允许您在不同场景使用不同的语言模型，无需修改代码。

## 支持的模型提供商

- **DashScope**: 阿里云通义千问系列模型（默认）
- **OpenAI**: GPT系列模型（待实现）
- **Claude**: Anthropic系列模型（待实现）
- **自定义模型**: 支持企业私部署模型

## 快速开始

### 1. 配置文件设置

编辑 `application.yml` 文件：

```yaml
llm:
  # 默认使用的模型提供商
  default-provider: dashscope

  # 各个提供商的配置
  providers:
    # DashScope配置（阿里云通义千问）
    dashscope:
      enabled: true
      api-key: ${DASHSCOPE_API_KEY}
      model: qwen-max
      temperature: 0.7
      max-tokens: 2000
      type: dashscope
```

### 2. 使用默认模型

系统会自动使用配置文件中指定的默认提供商：

```java
@Autowired
private AgentFactory agentFactory;

// 创建Agent时自动使用配置的模型
BaseAgent agent = agentFactory.createCustomerServiceAgent(sessionId);
```

### 3. 切换模型提供商

修改配置文件中的 `default-provider` 字段：

```yaml
llm:
  default-provider: openai  # 从dashscope切换到openai
```

## 详细配置说明

### DashScope配置

```yaml
llm:
  providers:
    dashscope:
      enabled: true
      api-key: ${DASHSCOPE_API_KEY}
      model: qwen-max  # 可选: qwen-max, qwen-plus, qwen-turbo
      temperature: 0.7
      max-tokens: 2000
```

### OpenAI配置（示例）

```yaml
llm:
  providers:
    openai:
      enabled: false
      api-key: ${OPENAI_API_KEY}
      model: gpt-4
      temperature: 0.7
      max-tokens: 2000
      base-url: https://api.openai.com/v1
      type: openai
```

### Claude配置（示例）

```yaml
llm:
  providers:
    claude:
      enabled: false
      api-key: ${CLAUDE_API_KEY}
      model: claude-3-sonnet-20240229
      temperature: 0.7
      max-tokens: 2000
      type: claude
```

## 企业私部署模型集成

### 方式一：使用OpenAI兼容接口

如果您的企业模型兼容OpenAI API格式：

```yaml
llm:
  providers:
    enterprise:
      enabled: true
      api-key: ${ENTERPRISE_API_KEY}
      model: custom-model-v1
      temperature: 0.7
      max-tokens: 2000
      base-url: https://internal-llm.company.com/v1
      type: openai-compatible
```

### 方式二：自定义模型实现

1. **创建自定义Model类**：

```java
package com.company.agentscope;

import io.agentscope.core.model.Model;
import reactor.core.publisher.Flux;

public class EnterpriseChatModel implements Model {
    private final String baseUrl;
    private final String apiKey;
    private final String modelName;

    public EnterpriseChatModel(String baseUrl, String apiKey, String modelName) {
        this.baseUrl = baseUrl;
        this.apiKey = apiKey;
        this.modelName = modelName;
    }

    @Override
    public String getModelName() {
        return modelName;
    }

    @Override
    public Flux stream(List<Msg> messages,
                      List<ToolSchema> toolSchemas,
                      GenerateOptions options) {
        // 实现您的企业模型调用逻辑
        // ...
    }
}
```

2. **注册自定义模型**：

```java
@Component
public class ModelConfigurator {

    @Autowired
    private ModelFactory modelFactory;

    @PostConstruct
    public void registerCustomModels() {
        modelFactory.registerModelProvider("enterprise",
            (config) -> {
                return new EnterpriseChatModel(
                    config.getBaseUrl(),
                    config.getApiKey(),
                    config.getModel()
                );
            });
    }
}
```

3. **使用自定义模型**：

```yaml
llm:
  default-provider: enterprise
  providers:
    enterprise:
      enabled: true
      api-key: ${ENTERPRISE_API_KEY}
      model: custom-model-v1
      base-url: https://internal-llm.company.com/v1
```

## 运行时模型切换

### 获取模型工厂信息

```java
@Autowired
private ModelFactory modelFactory;

// 获取配置信息
String configInfo = modelFactory.getConfigInfo();
System.out.println(configInfo);

// 获取统计信息
String stats = modelFactory.getStatistics();
System.out.println(stats);
```

### 动态模型切换（高级用法）

```java
// 清除缓存强制重新创建模型
modelFactory.clearCache();

// 创建新的模型实例
Model newModel = modelFactory.createModel("openai");
```

## 配置验证

### 检查配置是否有效

```java
@Autowired
private ModelConfig modelConfig;

// 检查提供商是否启用
boolean isEnabled = modelConfig.isProviderEnabled("dashscope");

// 获取提供商配置
ProviderConfig config = modelConfig.getProviderConfig("dashscope");

// 验证配置
boolean isValid = config.isValid();
```

## 常见问题

### Q: 如何切换不同的模型？

A: 修改 `application.yml` 中的 `default-provider` 字段，然后重启应用。

### Q: 支持同时使用多个模型吗？

A: 当前版本使用单一默认模型。如需多模型支持，可以通过创建多个AgentFactory实例实现。

### Q: 如何添加新的模型提供商？

A: 通过 `ModelFactory.registerModelProvider()` 方法注册自定义模型提供商。

### Q: 配置修改后需要重启应用吗？

A: 是的，配置修改后需要重启应用才能生效。

### Q: 如何验证模型切换是否成功？

A: 查看应用启动日志，或使用 `modelFactory.getConfigInfo()` 查看当前配置。

## 技术架构

```
┌─────────────────────────────────────────────────────────────┐
│                    应用配置层                                  │
│  application.yml: llm.default-provider, llm.providers.*      │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                   配置属性层                                   │
│  ModelConfig: 统一的模型配置属性                               │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                   模型工厂层                                   │
│  ModelFactory: 负责创建不同类型的Model实例                      │
│  - createModel()              // 使用默认provider              │
│  - createModel(String provider) // 使用指定provider           │
│  - registerCustomModel()      // 注册自定义模型                │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                   Agent使用层                                  │
│  AgentFactory: 使用Model接口，而非具体的DashScopeChatModel     │
│  CustomerServiceAgent: 使用Model接口                         │
│  StudyPartnerAgent: 使用Model接口                            │
└─────────────────────────────────────────────────────────────┘
```

## 迁移指南

### 从旧版本迁移

如果您使用的是之前的硬编码DashScope版本：

1. **更新配置文件**：在 `application.yml` 中添加新的 `llm` 配置节
2. **保持向后兼容**：旧的 `dashscope` 配置仍然有效
3. **验证功能**：运行测试确保所有功能正常

### 无需代码修改

- AgentFactory自动使用新的模型系统
- 现有的Agent类无需修改
- 所有200+测试用例继续通过

## 性能考虑

- **模型缓存**：ModelFactory自动缓存模型实例，避免重复创建
- **配置验证**：启动时验证配置，快速失败
- **向后兼容**：保持与现有系统的完全兼容性

## 安全建议

1. **API密钥管理**：使用环境变量存储敏感信息
2. **配置验证**：定期检查配置有效性
3. **访问控制**：限制模型配置的修改权限

## 参考资源

- [AgentScope官方文档](https://github.com/modelscope/agentscope)
- [DashScope文档](https://help.aliyun.com/zh/dashscope/)
- [项目主文档](../README.md)
- [CLAUDE使用指南](../CLAUDE.md)

---

**版本**: 3.0.0
**更新日期**: 2026-03-26
**维护团队**: AgentScope Demo Team