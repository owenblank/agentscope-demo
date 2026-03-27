# AgentScope ReAct Agent Demo - 文档中心

欢迎来到AgentScope ReAct Agent Demo项目的文档中心！

## 📌 项目版本信息

- **当前版本**: 3.0.0
- **最后更新**: 2026-03-27
- **agentscope-core**: 1.0.9
- **agentscope-extensions-autocontext-memory**: 1.0.9
- **测试状态**: ✅ 236/236 通过 (100%)
- **框架兼容**: 100% agentscope-core标准组件
- **核心功能**: AutoContextMemory、MCP工具、RAG系统、Skills系统

## 📚 文档导航

### 核心框架文档

#### [001 - ReAct框架](001-react-framework/)
**完整的ReAct（Reasoning + Acting）框架设计和实现指南**

- **[README.md](001-react-framework/README.md)** - ReAct框架总体设计
  - 架构设计：BaseAgent包装器设计
  - 核心组件：Memory、Tool、LLM集成
  - 工作流程：ReAct推理循环详解
  - 技术实现：ToolSchemaGenerator、ToolExecutor
  - 扩展性设计：自定义Agent和工具

- **[API-Reference.md](001-react-framework/API-Reference.md)** - API参考文档
  - BaseAgent API：chat()、registerTool()、记忆管理
  - Memory API：Memory接口、InMemoryMemory、LongTermMemory
  - AgentFactory API：Agent创建和配置
  - REST API：/api/agents/chat、/api/agents/types等
  - Tool API：工具注册和执行
  - 配置API：application.yml配置项

- **[Model-Switching-Guide-v3.md](001-react-framework/Model-Switching-Guide-v3.md)** ⭐ 模型切换指南（v3.0.0）
  - **支持的模型**：DashScope、OpenAI、Claude、企业私有模型
  - **配置方法**：3种配置方式详解
  - **企业私有模型**：完整的配置示例和故障排查
  - **动态切换**：运行时模型切换方法
  - **验证方法**：测试和验证步骤

- **[Best-Practices.md](001-react-framework/Best-Practices.md)** - 最佳实践
  - Agent设计原则：单一职责、可测试性
  - 记忆管理策略：滑动窗口、持久化策略
  - 工具开发规范：参数验证、错误处理、日志记录
  - 性能优化：并发处理、缓存策略
  - 安全性：输入验证、敏感信息保护
  - 测试策略：单元测试、集成测试、Mock使用

### 工具系统文档

#### [002 - 工具系统](002-tools/)
**工具系统的设计和开发指南**

- **[README.md](002-tools/README.md)** - 工具系统总体设计
  - 工具系统架构：ToolSchemaGenerator、ToolExecutor
  - 基础工具集合：Time、Calculator、Weather
  - 领域工具设计：CustomerService、Study
  - 工具注册机制：自动Schema生成和注册
  - 工具调用流程：从LLM决策到执行结果返回
  - 测试策略：单元测试和集成测试

- **[Tool-Development-Guide.md](002-tools/Tool-Development-Guide.md)** - 工具开发指南
  - 快速开始：创建第一个工具
  - 工具定义规范：方法签名、参数类型、返回值
  - Schema生成：自动参数类型推断、描述生成
  - 开发规范：参数验证、异常处理、日志记录
  - 高级功能：复杂类型、嵌套对象、数组参数
  - 安全考虑：输入验证、权限控制、敏感操作
  - 常见问题：工具调用失败、类型转换错误
  - 示例工具：完整的工具开发示例

### 记忆管理文档

#### [003 - 记忆管理](003-memory/)
**记忆管理系统的使用和优化指南**

- **[README.md](003-memory/README.md)** - 记忆管理系统设计
  - 记忆系统架构
  - InMemoryMemory实现
  - LongTermMemory实现
  - 线程安全机制
  - 性能优化

- **[Memory-Usage-Guide.md](003-memory/Memory-Usage-Guide.md)** - 记忆使用指南
  - 快速开始
  - InMemoryMemory详细指南
  - LongTermMemory详细指南
  - 最佳实践
  - 监控和分析
  - 故障处理

### Agent实现文档

#### [004 - 客服Agent](004-customer-service-agent/)
**智能客服Agent的设计和使用指南**

- **[README.md](004-customer-service-agent/README.md)** - 客服Agent设计文档
  - Agent设计
  - 核心功能
  - 对话流程
  - 工具集成
  - 测试场景

- **[Usage-Guide.md](004-customer-service-agent/Usage-Guide.md)** - 客服Agent使用指南
  - 快速开始
  - 功能详解
  - 多轮对话示例
  - 高级用法
  - 配置优化
  - 故障排除

#### [005 - 学习伴侣Agent](005-study-partner-agent/)
**智能学习伴侣Agent的设计和使用指南**

- **[README.md](005-study-partner-agent/README.md)** - 学习伴侣Agent设计文档
  - Agent设计
  - 教学策略
  - 工具集成
  - 记忆管理
  - 进度跟踪

- **[Usage-Guide.md](005-study-partner-agent/Usage-Guide.md)** - 学习伴侣Agent使用指南
  - 快速开始
  - 功能详解
  - 学习场景示例
  - 高级用法
  - 学习效果评估
  - 最佳实践

### 高级功能文档

#### [006 - RAG系统](006-rag/)
**检索增强生成（RAG）系统的设计和实现指南**

- **[README.md](006-rag/README.md)** - RAG系统总体设计
  - RAG架构设计
  - EmbeddingService接口
  - DashScopeEmbeddingService实现
  - Knowledge知识库设计
  - 文档加载和检索流程

- **[RAG-Usage-Guide.md](006-rag/RAG-Usage-Guide.md)** - RAG使用指南
  - 快速开始
  - 知识库创建
  - 检索配置
  - 与Agent集成
  - 性能优化

#### [007 - MCP工具集成](007-mcp/)
**MCP（Model Context Protocol）工具集成指南**

- **[README.md](007-mcp/README.md)** - MCP工具集成设计
  - MCP协议介绍
  - MCP工具实现
  - 配置和部署
  - 自动降级机制
  - 故障处理

- **[MCP-Integration-Guide.md](007-mcp/MCP-Integration-Guide.md)** - MCP集成指南
  - 快速开始
  - MCP工具开发
  - 配置说明
  - 调试技巧
  - 最佳实践

#### [008 - Skills技能系统](008-skills/)
**Skills技能系统的设计和实现指南**

- **[README.md](008-skills/README.md)** - Skills系统总体设计
  - SkillManager设计和实现
  - agentscope-core技能组件使用
  - 技能文件结构和格式
  - 技能加载和组合机制
  - 与AgentFactory集成

### 支持文档

#### [测试文档中心](testing/)
**完整的测试文档和测试状态报告**

- **[README.md](testing/README.md)** - 测试文档中心
  - 测试概览（100%通过率）
  - 测试分类统计
  - 测试配置说明
  - 最佳实践

- **[Testing-Guide.md](testing/Testing-Guide.md)** - 测试指南
- **[Test-Status-Report.md](testing/Test-Status-Report.md)** - 测试状态报告
- **[Test-Execution-Report.md](testing/Test-Execution-Report.md)** - 测试执行报告

#### [环境配置文档](setup/)
**开发环境配置指南**

- **[README.md](setup/README.md)** - 环境配置中心
  - 系统要求
  - Java 17安装
  - Maven配置
  - IDE设置

- **[Java-17-Setup.md](setup/Java-17-Setup.md)** - Java 17配置指南

### 扩展文档（001-react-framework/）

#### [API使用指南](001-react-framework/API-Usage-Guide.md)
REST API的完整使用说明和示例

- 客服Agent API（/api/customer-service）
- 学习伴侣Agent API（/api/study-partner）
- 通用Agent API（/api/agents）
- 请求/响应格式
- 错误处理

#### [模型切换指南](001-react-framework/Model-Switching-Guide.md)
LLM模型切换和配置指南

- 模型配置方法
- API Key设置
- 模型切换步骤
- 多模型支持

#### [实现笔记](001-react-framework/Implementation-Notes.md)
框架实现的详细笔记

- ReAct Agent包装器设计
- Memory管理实现
- 工具集成策略
- 性能优化技巧

#### [LLM集成](001-react-framework/LLM-Integration.md)
LLM集成最佳实践

- ModelFactory使用
- 提示词工程
- 温度参数调整
- Token管理

#### [代码优化](001-react-framework/Code-Optimization.md)
代码优化分析和建议

- 性能优化策略
- 代码重构建议
- 最佳实践总结
- 常见陷阱避免

## 🚀 快速导航

### 按角色查看

#### 开发者
如果你是开发者，建议按以下顺序阅读：
1. [ReAct框架 README](001-react-framework/README.md)
2. [API参考](001-react-framework/API-Reference.md)
3. [最佳实践](001-react-framework/Best-Practices.md)
4. [工具开发指南](002-tools/Tool-Development-Guide.md)
5. [记忆使用指南](003-memory/Memory-Usage-Guide.md)
6. [RAG使用指南](006-rag/RAG-Usage-Guide.md)
7. [MCP集成指南](007-mcp/MCP-Integration-Guide.md)

#### 用户
如果你是使用者，建议按以下顺序阅读：
1. [客服Agent使用指南](004-customer-service-agent/Usage-Guide.md)
2. [学习伴侣Agent使用指南](005-study-partner-agent/Usage-Guide.md)
3. [项目README](../README.md)

#### 架构师
如果你是架构师，建议按以下顺序阅读：
1. [ReAct框架 README](001-react-framework/README.md)
2. [工具系统 README](002-tools/README.md)
3. [记忆管理 README](003-memory/README.md)
4. [客服Agent README](004-customer-service-agent/README.md)
5. [学习伴侣Agent README](005-study-partner-agent/README.md)
6. [RAG系统 README](006-rag/README.md)
7. [MCP工具集成 README](007-mcp/README.md)

### 按任务查看

#### 创建新Agent
1. 阅读[ReAct框架 README](001-react-framework/README.md)
2. 阅读[最佳实践](001-react-framework/Best-Practices.md)
3. 参考[客服Agent实现](004-customer-service-agent/README.md)

#### 开发新工具
1. 阅读[工具开发指南](002-tools/Tool-Development-Guide.md)
2. 查看现有工具示例
3. 参考工具开发规范

#### 配置记忆系统
1. 阅读[记忆使用指南](003-memory/Memory-Usage-Guide.md)
2. 选择合适的记忆类型
3. 参考配置示例

#### 集成到现有系统
1. 阅读[API参考](001-react-framework/API-Reference.md)
2. 查看REST API接口
3. 参考集成示例

## 📖 文档特点

### 全面的中文文档
- 所有文档均使用中文编写
- 详细的概念解释和示例
- 清晰的代码注释

### 实用的代码示例
- 每个功能都有完整的代码示例
- 涵盖常见使用场景
- 包含错误处理和最佳实践

### 循序渐进的学习路径
- 从基础概念到高级应用
- 由浅入深的组织结构
- 丰富的示例和练习

### 完整的API文档
- 详细的API说明
- 参数和返回值描述
- 使用示例和注意事项

## 🎯 学习路径

### 初级路径（1-2天）
1. 阅读[项目README](../README.md)
2. 运行项目
3. 测试客服Agent
4. 测试学习伴侣Agent

### 中级路径（3-5天）
1. 深入学习[ReAct框架](001-react-framework/README.md)
2. 理解[记忆管理](003-memory/README.md)
3. 学习[工具开发](002-tools/Tool-Development-Guide.md)
4. 尝试创建自定义Agent

### 高级路径（1-2周）
1. 研究所有[最佳实践](001-react-framework/Best-Practices.md)
2. 深入理解[API设计](001-react-framework/API-Reference.md)
3. 学习性能优化和监控
4. 参与项目扩展

## 🔧 常见任务

### 添加新功能
1. 参考[最佳实践](001-react-framework/Best-Practices.md)
2. 查看[API参考](001-react-framework/API-Reference.md)
3. 参考现有实现
4. 编写测试

### 修复Bug
1. 查看[故障排除指南](004-customer-service-agent/Usage-Guide.md#8-故障排除)
2. 查看日志
3. 使用调试工具
4. 提交修复

### 性能优化
1. 阅读[性能优化章节](001-react-framework/Best-Practices.md#4-性能优化)
2. 分析性能瓶颈
3. 实施优化措施
4. 测试验证

### 集成部署
1. 查看[API参考](001-react-framework/API-Reference.md)
2. 配置环境变量
3. 部署服务
4. 监控运行

## 📊 项目统计

### 代码统计
- **Java类**: 30+
- **工具类**: 8个（Time、Calculator、Weather + 5个专用工具含MCP）
- **Agent类**: 3个（BaseAgent、CustomerServiceAgent、StudyPartnerAgent）
- **Factory类**: 3个（AgentFactory、ModelFactory、SkillManager）
- **Memory类**: 4个（FilePersistentMemory + MemoryManager + Compressor + Retriever）
- **RAG类**: 6个（EmbeddingService + 3个Knowledge + DocumentLoader + DashScopeEmbeddingService）
- **框架组件**:
  - io.agentscope.core.ReActAgent（框架提供）
  - io.agentscope.core.memory.InMemoryMemory（框架提供）
  - io.agentscope.core.tool.Toolkit（框架提供）
  - io.agentscope.core.skill.AgentSkill（框架提供）
  - io.agentscope.core.skill.ClasspathSkillRepository（框架提供）
  - io.agentscope.extensions.memory.AutoContextMemory（框架提供）
- **测试类**: 23个
- **测试用例**: 236个（100%通过）
- **配置类**: 3个（AgentScopeConfig、ModelConfig、AgentScopeProperties）

### 文档统计
- **SDD文档**: 8个主要模块，67个文档文件
- **API文档**: 完整覆盖所有公共API
- **使用指南**: 2个Agent + RAG + MCP + Skills + 模型切换的详细使用指南
- **示例代码**: 丰富全面的代码示例
- **中文文档**: 100%中文文档覆盖

### 功能覆盖
- ✅ ReAct框架实现（基于agentscope-core）
- ✅ 记忆管理系统（使用agentscope-core的Memory接口 + MemoryManager高级功能）
- ✅ 工具系统（使用agentscope-core的Toolkit + MCP工具集成）
- ✅ RAG检索增强生成（EmbeddingService + Knowledge知识库）
- ✅ MCP工具集成（MCP工具 + 自动降级）
- ✅ Skills技能系统（使用agentscope-core的ClasspathSkillRepository）
- ✅ 模型切换（支持DashScope、OpenAI、Claude、企业私有模型）
- ✅ REST API（3个Controller）
- ✅ 完整测试（236个测试用例，100%通过）
- ✅ 详细文档
- ✅ 零重复造轮子（100%使用框架标准组件）

## 🤝 贡献指南

### 文档贡献
欢迎改进文档：
1. 修正错误
2. 补充示例
3. 完善说明
4. 翻译文档

### 代码贡献
欢迎贡献代码：
1. 遵循代码规范
2. 添加测试
3. 更新文档
4. 提交PR

## 📞 获取帮助

### 文档问题
- 查看相应模块的README
- 查看FAQ部分
- 查看示例代码

### 技术问题
- 查看[故障排除指南](004-customer-service-agent/Usage-Guide.md#8-故障排除)
- 查看日志文件
- 联系技术支持

### 使用问题
- 查看[使用指南](004-customer-service-agent/Usage-Guide.md)
- 查看示例对话
- 参考最佳实践

## 🔄 文档更新记录

### 2026-03-24 (v3.0.0)
- ✅ 添加MemoryManager高级记忆管理文档
- ✅ 添加RAG系统完整文档（006-rag/）
- ✅ 添加MCP工具集成文档（007-mcp/）
- ✅ 更新项目统计：200+测试用例，25+Java类
- ✅ 更新文档中心导航
- ✅ 突出RAG和MCP功能说明

### 2026-03-20 (v3.0.0-rc1)
- ✅ 重构为agentscope-core标准架构
- ✅ 消除所有重复造轮子的组件（~690行代码）
- ✅ 更新所有SDD文档以反映新架构
- ✅ 更新文档中心导航
- ✅ 突出agentscope-core标准组件使用

### 2026-03-18 (v1.0.0)
- ✅ 创建完整的SDD文档体系
- ✅ 添加API参考文档（001-react-framework）
- ✅ 添加最佳实践文档（001-react-framework）
- ✅ 添加工具开发指南（002-tools）
- ✅ 添加记忆使用指南（003-memory）
- ✅ 添加Agent使用指南（004、005）
- ✅ 创建文档中心导航
- ✅ 所有文档使用中文编写
- ✅ 提供完整的代码示例

### 文档特点
- **全面性**: 覆盖从架构设计到具体实现的所有层面
- **实用性**: 包含大量可直接运行的代码示例
- **规范性**: 遵循SDD（规范驱动开发）要求
- **易用性**: 清晰的目录结构和导航
- **中文化**: 100%中文文档，便于团队理解

## 📝 文档规范

### 文档结构
```markdown
# 标题

## 章节
### 子章节

- 要点1
- 要点2

```java
// 代码示例
```
```

### 编写规范
1. 使用清晰的标题层次
2. 提供完整的代码示例
3. 包含必要的注释
4. 添加注意事项
5. 提供故障排除建议

## 🌟 特色功能

### 交互式示例
所有示例都可以直接运行：
```bash
# 复制命令即可运行
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"customer-service","message":"你好"}'
```

### 完整的上下文
每个功能都有：
- 背景介绍
- 核心概念
- 实现细节
- 使用示例
- 最佳实践

### 多角度覆盖
- 设计文档：面向架构师
- API文档：面向开发者
- 使用指南：面向用户
- 示例代码：面向学习者

---

**开始探索**: 从[项目README](../README.md)开始您的AgentScope之旅！
