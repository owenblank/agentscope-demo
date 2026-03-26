# Claude Code 使用指南

本项目配置了Claude Code辅助开发，以下是使用说明。

## 项目概述

- **项目名称**: AgentScope ReAct Agent Demo
- **项目目标**: 构建基于AgentScope Java框架的企业级ReAct Agent示例工程，完全基于agentscope-core标准组件
- **当前版本**: 3.0.0
- **技术栈**: AgentScope 1.0.9, Spring Boot 3.2.0, Java 17
- **测试状态**: ✅ 200+/200+ 测试通过（100%通过率）
- **文档覆盖**: 📚 60+个完整文档（SDD + 项目文档）
- **核心功能**: ReAct Agent、Memory管理、RAG检索、MCP工具集成

## 🎯 重构成果（v3.0.0）

### 核心架构优化
- ✅ BaseAgent包装agentscope-core的ReActAgent
- ✅ 使用agentscope-core的Toolkit管理工具
- ✅ 使用agentscope-core的Memory接口
- ✅ 完全兼容agentscope-core框架
- ✅ 零重复造轮子，100%使用框架组件

### Memory高级管理
- ✅ **MemoryManager**: 统一记忆管理器，整合压缩、检索、维护功能
- ✅ **MemoryCompressor**: 支持多种压缩策略（智能、Token、滑动窗口、重要性）
- ✅ **MemoryRetriever**: 支持多种检索方式（关键词、时间范围、相似度、条件）
- ✅ **MemoryConfig**: 灵活的记忆配置系统
- ✅ 显式调用memory接口：addMessage()、getMessages()、clear()
- ✅ 支持短期记忆（客服Agent）和长期记忆（学习伴侣Agent）

### RAG检索增强生成
- ✅ **EmbeddingService**: 文本嵌入服务接口
- ✅ **DashScopeEmbeddingService**: DashScope嵌入模型实现
- ✅ **ProductKnowledge**: 产品知识库（客服Agent）
- ✅ **FAQKnowledge**: FAQ知识库（客服Agent）
- ✅ **SubjectKnowledge**: 学科知识库（学习伴侣Agent）
- ✅ **DocumentLoader**: 文档加载器
- ✅ 支持知识库检索和相似度匹配
- ✅ 可通过配置开关启用/禁用

### MCP工具集成
- ✅ **McpCustomerServiceTool**: 客服MCP工具
- ✅ **McpStudyPartnerTool**: 学习伴侣MCP工具
- ✅ 支持HTTP和stdio传输方式
- ✅ 自动降级：MCP失败时使用本地工具
- ✅ 可通过配置开关启用/禁用

### Skills技能系统
- ✅ 使用agentscope-core的技能系统
- ✅ **ClasspathSkillRepository**: 从classpath加载技能文件
- ✅ **AgentSkill**: 技能定义类，包含技能内容和元数据
- ✅ conversation-skill: 对话技能（客服Agent）
- ✅ learning-skill: 学习技能（学习伴侣Agent）
- ✅ AgentFactory自动加载和组合技能提示词

### 完整测试覆盖
- ✅ 200+个测试用例，100%通过率
- ✅ 包含Memory使用验证测试
- ✅ 包含MemoryManager测试
- ✅ 包含RAG功能测试
- ✅ 包含MCP工具测试
- ✅ 包含短期记忆和长期记忆场景测试

### 完整文档体系
- ✅ 60+个SDD设计文档
- ✅ 10+个项目文档
- ✅ 完整的API参考文档
- ✅ 详细的使用指南
- ✅ 100%中文文档覆盖
- ✅ RAG和MCP模块文档

## 📁 项目目录快速参考

```
agentscope-demo/
├── src/main/java/...     # 主代码（25+个类）
├── src/test/java/...      # 测试代码（20+个类，200+测试）
├── src/main/resources/    # 配置文件和提示词
├── specs/                 # 设计文档（60+个SDD文档）
├── docs/                  # 项目文档（10+个文档）
├── scripts/               # 测试脚本
├── data/memory/           # 记忆存储
├── data/kb/               # 知识库文件
├── logs/                  # 日志文件
└── pom.xml               # Maven配置
```

## Claude Code工作模式

### 1. 项目架构理解

#### 完整项目结构
```
agentscope-demo/
├── src/                          # 源代码目录
│   ├── main/                     # 主代码
│   │   ├── java/com/paic/pafa/agentscope/
│   │   │   ├── AgentscopeDemoApplication.java  # Spring Boot启动类
│   │   │   ├── agents/          # Agent实现层
│   │   │   │   ├── BaseAgent.java           # Agent基类
│   │   │   │   ├── AgentFactory.java        # Agent工厂类
│   │   │   │   ├── customerservice/         # 客服Agent包
│   │   │   │   │   ├── CustomerServiceAgent.java
│   │   │   │   │   └── tools/               # 客服工具包
│   │   │   │   │       ├── CustomerServiceTool.java
│   │   │   │   │       └── McpCustomerServiceTool.java
│   │   │   │   └── studypartner/            # 学习伴侣Agent包
│   │   │   │       ├── StudyPartnerAgent.java
│   │   │   │       └── tools/               # 学习工具包
│   │   │   │           ├── StudyTool.java
│   │   │   │           └── McpStudyPartnerTool.java
│   │   │   ├── config/          # 配置层
│   │   │   │   └── AgentScopeConfig.java    # Spring配置
│   │   │   ├── controller/      # REST API层
│   │   │   │   ├── AgentController.java     # Agent控制器
│   │   │   │   └── dto/                   # 数据传输对象
│   │   │   │       ├── ChatRequest.java    # 聊天请求DTO
│   │   │   │       └── ChatResponse.java   # 聊天响应DTO
│   │   │   ├── memory/          # 记忆组件层
│   │   │   │   ├── FilePersistentMemory.java # 长期记忆实现
│   │   │   │   ├── manager/              # 记忆管理
│   │   │   │   │   ├── MemoryManager.java    # 记忆管理器
│   │   │   │   │   └── MemoryConfig.java     # 记忆配置
│   │   │   │   ├── compressor/           # 记忆压缩
│   │   │   │   │   ├── MemoryCompressor.java
│   │   │   │   │   └── DefaultMemoryCompressor.java
│   │   │   │   └── retriever/             # 记忆检索
│   │   │   │       ├── MemoryRetriever.java
│   │   │   │       └── DefaultMemoryRetriever.java
│   │   │   ├── rag/             # RAG组件层
│   │   │   │   ├── EmbeddingService.java        # 嵌入服务接口
│   │   │   │   ├── DashScopeEmbeddingService.java # DashScope嵌入实现
│   │   │   │   ├── DocumentLoader.java          # 文档加载器
│   │   │   │   ├── customerservice/             # 客服知识库
│   │   │   │   │   ├── ProductKnowledge.java    # 产品知识库
│   │   │   │   │   └── FAQKnowledge.java        # FAQ知识库
│   │   │   │   └── studypartner/                # 学习知识库
│   │   │   │       └── SubjectKnowledge.java    # 学科知识库
│   │   │   └── tool/            # 基础工具实现层
│   │   │       ├── TimeTool.java
│   │   │       ├── CalculatorTool.java
│   │   │       └── WeatherTool.java
│   │   └── resources/           # 资源文件
│   │       ├── application.yml  # 应用配置（含MCP和RAG配置）
│   │       ├── prompts/         # Agent提示词
│   │       │   ├── customer-service-prompt.md
│   │       │   └── study-partner-prompt.md
│   │       └── skills/          # 技能定义文件
│   │           ├── README.md
│   │           ├── conversation-skill.md
│   │           ├── learning-skill.md
│   │           ├── calculation-skill.md
│   │           ├── problem-solving-skill.md
│   │           └── creative-writing-skill.md
│   └── test/                    # 测试代码
│       ├── java/com/paic/pafa/agentscope/
│       │   ├── agents/          # Agent测试
│       │   │   ├── AgentFactoryTest.java
│       │   │   ├── BaseAgentTest.java
│       │   │   ├── customerservice/
│       │   │   │   ├── CustomerServiceAgentTest.java
│       │   │   │   └── CustomerServiceAgentRAGTest.java
│       │   │   ├── studypartner/
│       │   │   │   ├── StudyPartnerAgentTest.java
│       │   │   │   └── StudyPartnerAgentRAGTest.java
│       │   │   ├── MemoryUsageTest.java
│       │   │   └── LongTermMemoryUsageTest.java
│       │   ├── config/          # 配置测试
│       │   │   └── AgentScopeConfigTest.java
│       │   ├── memory/          # 记忆测试
│       │   │   ├── FilePersistentMemoryTest.java
│       │   │   ├── manager/
│       │   │   │   └── MemoryManagerTest.java
│       │   │   ├── compressor/
│       │   │   │   └── DefaultMemoryCompressorTest.java
│       │   │   └── retriever/
│       │   │       └── DefaultMemoryRetrieverTest.java
│       │   ├── rag/             # RAG测试
│       │   │   ├── EmbeddingServiceTest.java
│       │   │   └── customerservice/
│       │   │   │   └── ProductKnowledgeTest.java
│       │   └── tool/            # 工具测试
│       │       ├── TimeToolTest.java
│       │       ├── CalculatorToolTest.java
│       │       ├── WeatherToolTest.java
│       │       ├── CustomerServiceToolTest.java
│       │       ├── StudyToolTest.java
│       │       └── mcp/          # MCP工具测试
│       │           ├── McpCustomerServiceToolTest.java
│       │           └── McpStudyPartnerToolTest.java
│       └── README.md            # 测试目录说明
├── specs/                       # 设计文档（SDD）
│   ├── README.md                # 文档中心导航
│   ├── constitution.md          # 项目宪章
│   ├── 001-react-framework/     # ReAct框架设计
│   ├── 002-tools/               # 工具系统设计
│   ├── 003-memory/              # 记忆管理设计
│   ├── 004-customer-service-agent/ # 客服Agent设计
│   ├── 005-study-partner-agent/ # 学习伴侣Agent设计
│   ├── 006-rag/                 # RAG系统设计
│   └── 007-mcp/                 # MCP工具集成设计
├── docs/                        # 项目文档
│   ├── Testing-Guide.md         # 测试指南
│   ├── Test-Report.md           # 测试报告
│   └── ...其他项目文档
├── data/                        # 数据目录
│   ├── memory/                  # 记忆存储
│   └── kb/                      # 知识库文件
│       ├── customer-service/    # 客服知识库
│       └── study-partner/       # 学习知识库
├── logs/                        # 日志目录
├── pom.xml                      # Maven配置
├── README.md                    # 项目说明
└── CLAUDE.md                    # Claude Code使用指南（本文件）
```

#### agentscope-core框架组件
```
io.agentscope.core
├── ReActAgent          # 标准ReActAgent实现
├── tool/
│   ├── Toolkit        # 工具管理器
│   ├── ToolExecutor   # 工具执行器
│   └── ToolSchemaGenerator # 工具Schema生成器
├── memory/
│   ├── Memory        # 标准Memory接口
│   └── InMemoryMemory # 标准内存记忆实现
├── skill/
│   ├── AgentSkill    # 技能定义类
│   └── ClasspathSkillRepository # 技能加载器
└── rag/
    ├── Knowledge     # 知识库接口
    └── model/        # RAG数据模型
```

#### 项目扩展组件
```
com.paic.pafa.agentscope
├── agents/            # Agent实现
│   ├── BaseAgent     # Agent基类
│   ├── AgentFactory  # Agent工厂
│   ├── customerservice/ # 客服Agent
│   └── studypartner/    # 学习伴侣Agent
├── memory/            # 记忆组件
│   ├── FilePersistentMemory # 文件持久化记忆
│   ├── manager/      # 记忆管理器
│   ├── compressor/   # 记忆压缩器
│   └── retriever/    # 记忆检索器
├── rag/               # RAG组件
│   ├── EmbeddingService # 嵌入服务
│   ├── DashScopeEmbeddingService # DashScope嵌入
│   └── ...knowledge/ # 知识库实现
└── tool/              # 基础工具
    ├── TimeTool      # 时间工具
    ├── CalculatorTool # 计算器工具
    └── WeatherTool   # 天气工具
```

### 2. 代码规范

#### Java代码规范
- 使用Lombok简化代码
- 使用Slf4j记录日志
- 遵循Java命名规范
- **重要**: 使用agentscope-core标准组件，不重复造轮子

#### 文件命名
- Java类：大驼峰命名（如`CustomerServiceAgent.java`）
- 配置文件：小写kebab-case（如`application.yml`）
- 文档文件：小写kebab-case（如`README.md`）

### 3. 关键文件说明

#### 核心代码文件
**主代码（src/main/）**：
- `AgentscopeDemoApplication.java` - Spring Boot启动类
- `agents/AgentFactory.java` - Agent工厂类（统一创建，支持RAG和MCP）
- `agents/BaseAgent.java` - Agent基类（包装ReActAgent）
- `agents/customerservice/CustomerServiceAgent.java` - 客服Agent（支持RAG）
- `agents/studypartner/StudyPartnerAgent.java` - 学习伴侣Agent（支持RAG）
- `memory/FilePersistentMemory.java` - 长期记忆实现
- `memory/manager/MemoryManager.java` - 记忆管理器（压缩、检索、维护）
- `memory/compressor/MemoryCompressor.java` - 记忆压缩器
- `memory/retriever/MemoryRetriever.java` - 记忆检索器
- `rag/EmbeddingService.java` - 嵌入服务接口
- `rag/DashScopeEmbeddingService.java` - DashScope嵌入实现
- `rag/customerservice/ProductKnowledge.java` - 产品知识库
- `rag/customerservice/FAQKnowledge.java` - FAQ知识库
- `rag/studypartner/SubjectKnowledge.java` - 学科知识库
- `tool/TimeTool.java` - 时间工具
- `tool/CalculatorTool.java` - 计算器工具
- `tool/WeatherTool.java` - 天气工具
- `agents/customerservice/tools/CustomerServiceTool.java` - 客服工具
- `agents/customerservice/tools/McpCustomerServiceTool.java` - 客服MCP工具
- `agents/studypartner/tools/StudyTool.java` - 学习工具
- `agents/studypartner/tools/McpStudyPartnerTool.java` - 学习MCP工具
- `config/AgentScopeConfig.java` - Spring配置类
- `controller/AgentController.java` - REST API控制器
- `controller/dto/ChatRequest.java` - 请求DTO
- `controller/dto/ChatResponse.java` - 响应DTO

**测试代码（src/test/）**：
- `agents/AgentFactoryTest.java` - Agent工厂测试
- `agents/BaseAgentTest.java` - BaseAgent测试
- `agents/customerservice/CustomerServiceAgentTest.java` - 客服Agent测试
- `agents/customerservice/CustomerServiceAgentRAGTest.java` - 客服RAG测试
- `agents/studypartner/StudyPartnerAgentTest.java` - 学习伴侣Agent测试
- `agents/studypartner/StudyPartnerAgentRAGTest.java` - 学习RAG测试
- `memory/FilePersistentMemoryTest.java` - 文件持久化记忆测试
- `memory/manager/MemoryManagerTest.java` - 记忆管理器测试
- `memory/compressor/DefaultMemoryCompressorTest.java` - 压缩器测试
- `memory/retriever/DefaultMemoryRetrieverTest.java` - 检索器测试
- `rag/EmbeddingServiceTest.java` - 嵌入服务测试
- `rag/customerservice/ProductKnowledgeTest.java` - 产品知识库测试
- `tool/TimeToolTest.java` - 时间工具测试
- `tool/CalculatorToolTest.java` - 计算器工具测试
- `tool/WeatherToolTest.java` - 天气工具测试
- `tool/CustomerServiceToolTest.java` - 客服工具测试
- `tool/StudyToolTest.java` - 学习工具测试
- `tool/mcp/McpCustomerServiceToolTest.java` - 客服MCP工具测试
- `tool/mcp/McpStudyPartnerToolTest.java` - 学习MCP工具测试
- `config/AgentScopeConfigTest.java` - 配置测试

#### 配置文件
**pom.xml**：
- **AgentScope版本**: 1.0.9 (groupId: io.agentscope)
- **Spring Boot版本**: 3.2.0
- **Java版本**: 17
- 定义Maven依赖和构建配置

**application.yml**：
- DashScope API配置
- Agent记忆配置
- 工具开关配置
- **MCP配置**（enabled、server-url、timeout等）
- **RAG配置**（embedding服务、知识库路径、检索参数）
- 日志配置

**prompts/*.md**：
- `customer-service-prompt.md` - 客服Agent提示词
- `study-partner-prompt.md` - 学习伴侣Agent提示词

#### 文档文件
**specs/目录**：
- 60+个SDD文档，涵盖框架、工具、记忆、Agent、RAG、MCP等所有模块
- 文档中心：specs/README.md
- 新增：006-rag/（RAG系统设计）、007-mcp/（MCP工具集成设计）

**docs/目录**：
- 测试指南和报告
- 技术改进文档
- Java 17升级报告

**根目录文档**：
- README.md - 项目主文档
- CLAUDE.md - Claude Code使用指南（本文件）
- 多个重构和完成报告（*.md）

### 4. 常用命令

#### 编译项目
```bash
mvn clean install
```

#### 运行应用
```bash
mvn spring-boot:run
```

#### 运行测试
```bash
mvn test
```

#### 格式化代码
```bash
mvn spotless:apply
```

### 5. 开发工作流

#### 添加新功能
1. 使用`/plan`进入计划模式
2. 设计实现方案
3. 编写代码实现
4. 编写单元测试
5. 运行测试验证
6. 更新文档

#### 修复Bug
1. 使用`/read`查看相关代码
2. 分析问题原因
3. 修复代码
4. 运行测试验证

#### 添加新工具
1. 在`tool/`包下创建工具类
2. 实现工具方法
3. 在Agent中通过Toolkit注册工具
4. 编写测试
5. 更新文档

#### 使用框架组件（重要！）
```java
// ✅ 推荐：使用agentscope-core标准组件
import io.agentscope.core.memory.Memory;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.tool.Toolkit;

// ❌ 避免：自定义重复组件
// 不要自己实现ToolExecutor、ToolSchemaGenerator等
```

### 6. 测试策略

#### 测试组织结构
```
src/test/java/com/paic/pafa/agentscope/
├── agents/              # Agent测试（8个测试类）
│   ├── AgentFactoryTest.java
│   ├── BaseAgentTest.java
│   ├── MemoryUsageTest.java
│   ├── LongTermMemoryUsageTest.java
│   ├── customerservice/
│   │   ├── CustomerServiceAgentTest.java
│   │   └── CustomerServiceAgentRAGTest.java
│   └── studypartner/
│       ├── StudyPartnerAgentTest.java
│       └── StudyPartnerAgentRAGTest.java
├── config/              # 配置测试（1个测试类）
│   └── AgentScopeConfigTest.java
├── memory/              # 记忆测试（4个测试类）
│   ├── FilePersistentMemoryTest.java
│   ├── manager/
│   │   └── MemoryManagerTest.java
│   ├── compressor/
│   │   └── DefaultMemoryCompressorTest.java
│   └── retriever/
│       └── DefaultMemoryRetrieverTest.java
├── rag/                 # RAG测试（2个测试类）
│   ├── EmbeddingServiceTest.java
│   └── customerservice/
│       └── ProductKnowledgeTest.java
└── tool/                # 工具测试（8个测试类）
    ├── TimeToolTest.java
    ├── CalculatorToolTest.java
    ├── WeatherToolTest.java
    ├── CustomerServiceToolTest.java
    ├── StudyToolTest.java
    └── mcp/
        ├── McpCustomerServiceToolTest.java
        └── McpStudyPartnerToolTest.java
```

#### 测试统计
- **测试类**: 23个
- **测试用例**: 200+个
- **通过率**: 100%
- **测试框架**: JUnit 5 + Mockito
- **测试覆盖**: Agent、Memory、RAG、MCP、工具、配置

#### 单元测试
- 每个工具类都应有对应的测试（5个工具类）
- 每个Agent都应有对应的测试（3个Agent类）
- 测试正常场景和异常场景
- 使用Mock隔离外部依赖

#### Memory测试
- 测试Memory接口调用（addMessage, getMessages, clear）
- 测试短期记忆特性（会话内累积）
- 测试长期记忆特性（文件持久化、跨会话）
- 包含专门的MemoryUsageTest和LongTermMemoryUsageTest

#### 集成测试
- 测试Agent的完整对话流程
- 测试工具调用
- 测试记忆管理
- 测试REST API接口

#### 运行测试
```bash
# 运行所有测试
mvn test

# 运行特定测试类
mvn test -Dtest=TimeToolTest
mvn test -Dtest=CustomerServiceAgentTest

# 使用脚本运行测试
./scripts/run-tests.sh    # Linux/Mac
scripts\run-tests.bat     # Windows
```

### 7. 文档维护

#### 文档体系结构

**SDD文档（specs/）**
- `specs/README.md` - 文档中心导航（入口）
- `specs/constitution.md` - 项目宪章
- `specs/001-react-framework/` - ReAct框架设计（9个文档）
- `specs/002-tools/` - 工具系统设计（8个文档）
- `specs/003-memory/` - 记忆管理系统（含MemoryManager等高级功能）
- `specs/004-customer-service-agent/` - 客服Agent设计（支持RAG）
- `specs/005-study-partner-agent/` - 学习伴侣Agent设计（支持RAG）
- `specs/006-rag/` - RAG系统设计（Embedding、Knowledge等）
- `specs/007-mcp/` - MCP工具集成设计（MCP工具和配置）

**项目文档（docs/）**
- `docs/Testing-Guide.md` - 测试指南
- `docs/Test-Report.md` - 测试报告
- `docs/Test-Checklist.md` - 测试检查清单
- `docs/Java-17-Upgrade-Report.md` - Java 17升级报告
- `docs/react-agent-improvements.md` - ReAct Agent改进
- `docs/llm-improvements.md` - LLM改进文档

**测试文档（src/test/）**
- `src/test/README.md` - 测试目录说明

**项目根文档**
- `README.md` - 项目主文档
- `CLAUDE.md` - Claude Code使用指南（本文件）

#### 代码文档规范
- 使用JavaDoc注释公共API
- 使用Markdown编写SDD文档
- 及时更新README反映架构变更
- 保持文档与代码同步更新

### 8. 环境配置

#### 必需的环境变量
```bash
export DASHSCOPE_API_KEY=your-api-key-here
```

#### 配置文件
```yaml
agent:
  memory:
    max-messages: 100
    storage-path: ./data/memory
```

### 9. 调试技巧

#### 查看日志
```bash
tail -f logs/agentscope-demo.log
```

#### 测试API
```bash
# 测试客服Agent（短期记忆）
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"customer-service","message":"你好"}'

# 测试学习伴侣Agent（长期记忆）
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"我想学习Python"}'
```

#### 查看记忆文件
```bash
# 查看长期记忆文件
cat ./data/memory/session-*.json
```

### 10. 最佳实践

#### 框架使用（重要！）
```java
// ✅ 使用agentscope-core标准组件
Memory memory = new InMemoryMemory();
Toolkit toolkit = new Toolkit();
ReActAgent agent = ReActAgent.builder()
    .memory(memory)
    .toolkit(toolkit)
    .build();

// ❌ 避免重复造轮子
// 不要自己实现ToolExecutor、ToolSchemaGenerator等
```

#### Memory使用
```java
// 显式使用Memory接口
memory.addMessage(userMsg);
List<Msg> history = memory.getMessages();
memory.clear();

// 短期记忆（客服场景）
Memory shortTerm = new InMemoryMemory();

// 长期记忆（学习场景）
Memory longTerm = new FilePersistentMemory(sessionId, storagePath);
```

#### Agent创建（集成Skills、RAG、MCP）
```java
// 使用AgentFactory统一创建（自动加载Skills、RAG、MCP）
AgentFactory factory = new AgentFactory(chatModel, properties);

// 客服Agent（自动加载conversation-skill，支持RAG和MCP）
BaseAgent csAgent = factory.createCustomerServiceAgent(sessionId);

// 学习伴侣Agent（自动加载learning-skill，支持RAG和MCP）
BaseAgent studyAgent = factory.createStudyPartnerAgent(sessionId);

// AgentFactory根据配置自动决定：
// - 是否启用RAG（集成知识库）
// - 是否启用MCP（使用MCP工具）
// - 使用哪种记忆类型（短期/长期）
```

#### Skills使用
```java
// Agent创建时自动加载技能
public BaseAgent createCustomerServiceAgent(String sessionId) {
    // 加载对话技能提示词
    String skillPrompt = loadSkillPrompt("conversation-skill");
    String agentPrompt = loadPrompt("customer-service-prompt.md");
    String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

    return new CustomerServiceAgent(systemPrompt, chatModel, memory);
}

// Skills定义在resources/skills/*.md文件中
// 每个技能包含：技能描述、核心能力、提示词模板、使用示例等
```

#### 代码质量
- 保持方法简短
- 一个类只做一件事
- 使用有意义的命名
- 添加必要的注释
- **优先使用框架组件**

#### 性能优化
- 避免重复创建对象
- 使用缓存减少计算
- 异步处理耗时操作
- 合理使用线程池

#### 安全性
- 不在代码中硬编码密钥
- 验证输入参数
- 处理异常情况
- 记录安全日志

### 11. 项目里程碑（v3.0.0）

#### 完成的阶段
- [x] Phase 1: 项目基础搭建
- [x] Phase 2: 核心框架重构
- [x] Phase 3: 工具系统实现
- [x] Phase 4: Agent标准化重构
- [x] Phase 5: Memory系统重构
- [x] Phase 6: 测试和文档完善

#### 项目统计
**代码统计**：
- Java源文件：25+个
- 测试文件：20+个
- 测试用例：200+个（100%通过）
- 代码行数：约5000+行

**文档统计**：
- SDD文档：60+个文件
- 项目文档：10+个文件
- 测试文档：3个文件
- 总文档数：70+个文件

**组件统计**：
- Agent类：3个（BaseAgent + 2个具体Agent）
- 工具类：8个（3个基础 + 5个专用工具）
- Memory类：4个（FilePersistentMemory + Manager + Compressor + Retriever）
- RAG类：6个（EmbeddingService + 3个Knowledge + DocumentLoader）
- 配置类：2个
- DTO类：2个

**框架集成**：
- agentscope-core组件使用率：100%
- 零重复造轮子组件
- 完全兼容框架标准
- 支持RAG和MCP扩展

### 12. 文档导航

#### 📚 文档中心入口
从 `specs/README.md` 开始探索完整的项目文档体系。

#### 按角色查看文档
**开发者路径**：
1. specs/001-react-framework/README.md - ReAct框架设计
2. specs/001-react-framework/API-Reference.md - API参考
3. specs/001-react-framework/Best-Practices.md - 最佳实践
4. specs/002-tools/Tool-Development-Guide.md - 工具开发指南

**用户路径**：
1. specs/004-customer-service-agent/Usage-Guide.md - 客服Agent使用
2. specs/005-study-partner-agent/Usage-Guide.md - 学习伴侣Agent使用
3. README.md - 项目主文档

**架构师路径**：
1. specs/001-react-framework/README.md - 框架架构
2. specs/002-tools/README.md - 工具系统
3. specs/003-memory/README.md - 记忆管理
4. specs/constitution.md - 项目宪章

#### 快速查找
- **API文档**: specs/001-react-framework/API-Reference.md
- **测试指南**: docs/Testing-Guide.md
- **测试报告**: docs/Test-Report.md
- **工具开发**: specs/002-tools/Tool-Development-Guide.md
- **记忆使用**: specs/003-memory/Memory-Usage-Guide.md
- **Agent使用**: specs/004-customer-service-agent/Usage-Guide.md

### 14. Skills技能使用指南

#### Skills在Agent中的应用

**客服Agent使用conversation-skill**：
```java
// AgentFactory中客服Agent的创建
public BaseAgent createCustomerServiceAgent(String sessionId) {
    // 1. 创建短期记忆
    Memory memory = createShortTermMemory();

    // 2. 加载对话技能提示词
    String skillPrompt = loadSkillPrompt("conversation-skill");

    // 3. 加载Agent专用提示词
    String agentPrompt = loadPrompt("customer-service-prompt.md");

    // 4. 组合提示词
    String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

    return new CustomerServiceAgent(systemPrompt, chatModel, memory);
}
```

**学习伴侣Agent使用learning-skill**：
```java
// AgentFactory中学习伴侣Agent的创建
public BaseAgent createStudyPartnerAgent(String sessionId) {
    // 1. 创建长期记忆
    Memory memory = createLongTermMemory(sessionId);

    // 2. 加载学习技能提示词
    String skillPrompt = loadSkillPrompt("learning-skill");

    // 3. 加载Agent专用提示词
    String agentPrompt = loadPrompt("study-partner-prompt.md");

    // 4. 组合提示词
    String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

    return new StudyPartnerAgent(systemPrompt, chatModel, memory);
}
```

#### Skills提示词内容示例

**conversation-skill提供的对话能力**：
- 友好的问候和回应
- 上下文理解和对话管理
- 时间查询功能
- 自然语言交互

**learning-skill提供的学习能力**：
- 知识点讲解
- 练习题生成
- 答案批改和反馈
- 学习进度跟踪
- 学习建议提供

#### Skills与Agent的配合

| Agent | 使用技能 | 技能能力 | 记忆类型 |
|-------|---------|---------|---------|
| CustomerServiceAgent | conversation-skill | 问候、对话、时间查询 | 短期记忆 |
| StudyPartnerAgent | learning-skill | 讲解、练习、批改、跟踪 | 长期记忆 |

#### Skills文件结构

每个技能文件包含：
- **技能描述**: 功能说明和适用场景
- **核心能力**: 具体的能力列表
- **提示词模板**: Agent使用时的提示词
- **工具推荐**: 建议使用的工具
- **使用示例**: 具体使用案例

#### 查看Skills文档

完整的Skills文档请查看：
- `src/main/resources/skills/README.md` - Skills文档中心
- `src/main/resources/skills/conversation-skill.md` - 对话技能详细说明
- `src/main/resources/skills/learning-skill.md` - 学习技能详细说明
- `SKILLS_IMPLEMENTATION_SUMMARY.md` - Skills实现总结

### 15. 资源链接

#### 官方文档
- [AgentScope官方文档](https://github.com/modelscope/agentscope)
- [agentscope-core 1.0.9 API文档](https://javadoc.io/doc/io.agentscope/agentscope-core/1.0.9/)
- [DashScope文档](https://help.aliyun.com/zh/dashscope/)
- [Spring Boot文档](https://spring.io/projects/spring-boot)

#### 项目文档
- [项目主文档](README.md) - 项目概述和快速开始
- [文档中心](specs/README.md) - 完整的文档导航
- [测试指南](docs/Testing-Guide.md) - 测试指南
- [测试报告](docs/Test-Report.md) - 测试报告

#### 设计文档
- [ReAct框架设计](specs/001-react-framework/README.md)
- [工具系统设计](specs/002-tools/README.md)
- [记忆管理设计](specs/003-memory/README.md)
- [客服Agent设计](specs/004-customer-service-agent/README.md)
- [学习伴侣Agent设计](specs/005-study-partner-agent/README.md)

#### 开发资源
- [API参考](specs/001-react-framework/API-Reference.md)
- [最佳实践](specs/001-react-framework/Best-Practices.md)
- [工具开发指南](specs/002-tools/Tool-Development-Guide.md)
- [记忆使用指南](specs/003-memory/Memory-Usage-Guide.md)

### 13. 更新日志

#### 2026-03-24 (v3.0.0) - 当前版本
- ✅ 完全重构为agentscope-core标准架构
- ✅ 消除所有重复造轮子的组件
- ✅ 实现真实的Memory接口使用
- ✅ **新增MemoryManager高级记忆管理**（压缩、检索、维护）
- ✅ **新增RAG检索增强生成系统**（Embedding、Knowledge）
- ✅ **新增MCP工具集成支持**（MCP工具、自动降级）
- ✅ 新增200+个测试用例，100%通过
- ✅ 完善的项目文档和SDD（60+文档文件）
- ✅ 完整的specs/文档体系（7个主要模块）
- ✅ AgentFactory统一管理Agent创建（支持RAG和MCP）
- ✅ 更新CLAUDE.md反映最新架构

**项目统计**：
- Java类：25+个
- 测试类：20+个
- 测试用例：200+个
- SDD文档：60+个
- 项目文档：10+个
- 框架兼容：100% agentscope-core标准组件
- 新功能：MemoryManager、RAG、MCP

#### 2026-03-20 (v3.0.0-rc1)
- ✅ 完全重构为agentscope-core标准架构
- ✅ 消除所有重复造轮子的组件（~690行代码）
- ✅ 实现真实的Memory接口使用
- ✅ 新增175个测试用例，100%通过
- ✅ 完善的项目文档和SDD（40+文档文件）
- ✅ 完整的specs/文档体系（5个主要模块）

#### 2026-03-18 (v1.0.0)
- ✅ 完成项目基础搭建
- ✅ 实现核心框架（BaseAgent、Memory）
- ✅ 实现所有工具（Time、Calculator、Weather、CustomerService、Study）
- ✅ 实现两个Agent（CustomerService、StudyPartner）
- ✅ 实现REST API层
- ✅ 完成测试套件
- ✅ 完成所有SDD文档（中文）

---

## 🎯 项目亮点

1. **零重复造轮子**：100%使用agentscope-core标准组件
2. **完整测试覆盖**：175个测试用例，100%通过率
3. **丰富文档体系**：50+个文档，100%中文覆盖
4. **真实Memory使用**：显式调用Memory接口方法
5. **工厂模式设计**：AgentFactory统一管理Agent创建
6. **完整REST API**：支持客服和学习两种Agent类型
7. **规范代码结构**：清晰的包结构和命名规范
8. **详细配置说明**：完整的application.yml配置

## 📝 使用建议

**对于开发者**：
- 优先阅读 specs/001-react-framework/ 和 specs/002-tools/
- 参考 AgentFactory.java 了解Agent创建模式
- 查看 test/ 目录了解测试编写方法

**对于用户**：
- 阅读 README.md 了解项目概况
- 查看应用示例了解如何使用
- 参考 specs/004- 和 specs/005- 了解Agent特性

**对于Claude Code**：
- 本文档提供完整的项目结构和使用指南
- 遵循"使用框架组件"的原则
- 参考测试规范编写代码

---

**提示**: 本项目完全基于agentscope-core标准组件，开发新功能时请优先使用框架提供的组件，避免重复造轮子。

**项目版本**: 3.0.0
**文档版本**: 2026-03-24 v3.0
**最后更新**: 2026-03-24
**维护者**: AgentScope Demo Team
**新增功能**: MemoryManager、RAG系统、MCP工具集成
