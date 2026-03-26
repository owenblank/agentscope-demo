# ReAct框架技术实施计划

## 文档信息
- **文档编号**: SDD-001-PLAN
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 技术架构

### 1.1 整体架构

```
┌─────────────────────────────────────────────────────────┐
│                    REST API层                            │
│  ┌──────────────────────────────────────────────────┐  │
│  │  AgentController                                  │  │
│  │  - /api/agents/chat                               │  │
│  │  - /api/agents/types                              │  │
│  │  - /api/agents/{type}/history                     │  │
│  └──────────────────────────────────────────────────┘  │
└────────────────────┬────────────────────────────────────┘
                     │
                     ▼
┌─────────────────────────────────────────────────────────┐
│                    业务逻辑层                            │
│  ┌──────────────────────────────────────────────────┐  │
│  │  AgentFactory                                     │  │
│  │  - createAgent(type)                              │  │
│  │  - getAgent(type)                                 │  │
│  │  - getSupportedTypes()                            │  │
│  └──────────────────────────────────────────────────┘  │
│                          │                              │
│  ┌───────────────┐  ┌──────┴─────────┐                │
│  │ BaseAgent     │  │ Specific Agents │                │
│  │ - chat()      │  │ - Customer     │                │
│  │ - register()  │  │   ServiceAgent │                │
│  │ - memory      │  │ - StudyPartner │                │
│  │ - tools       │  │   Agent        │                │
│  └───────┬───────┘  └────────────────┘                │
└──────────┼──────────────────────────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────────────────────┐
│                    核心服务层                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ ToolSchema   │  │ToolExecutor  │  │   Memory     │  │
│  │ Generator    │  │              │  │   Interface  │  │
│  │              │  │              │  │              │  │
│  │- generate()  │  │- execute()   │  │- add()       │  │
│  │- toAgent()   │  │- executeBatch│  │- getAll()    │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────┘
           │
           ▼
┌─────────────────────────────────────────────────────────┐
│                    基础设施层                            │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ LLM Model    │  │ Configuration│  │ Logging      │  │
│  │ Integration  │  │ Management   │  │              │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────┘
```

### 1.2 技术栈

#### 后端技术
- **Java**: 17+
- **Spring Boot**: 3.2.0
- **AgentScope**: 1.0.9
- **Maven**: 3.8+
- **Lombok**: 最新稳定版

#### 数据存储
- **内存**: InMemoryMemory（滑动窗口）
- **文件**: LongTermMemory（JSON持久化）

#### LLM服务
- **DashScope**: 阿里云通义千问

## 2. 实施步骤

### 2.1 Phase 1: 项目基础搭建（已完成）

#### 1.1 项目初始化
- ✅ 创建Maven项目结构
- ✅ 配置pom.xml依赖
- ✅ 创建Application.java入口
- ✅ 配置application.yml

#### 1.2 基础配置
- ✅ 配置AgentScope自动配置
- ✅ 配置DashScope API密钥
- ✅ 配置日志系统

### 2.2 Phase 2: 核心框架实现（已完成）

#### 2.1 Memory接口和实现
**任务**: 实现记忆管理接口和多种实现

**技术方案**:
1. 定义Memory接口
   ```java
   public interface Memory {
       void add(Msg message);
       List<Msg> getAll();
       List<Msg> getRecent(int n);
       void clear();
       int size();
   }
   ```

2. 实现InMemoryMemory
   - 使用ArrayList存储
   - 实现滑动窗口限制
   - 线程不实现（单线程使用）

3. 实现LongTermMemory
   - 使用JSON文件持久化
   - 使用ReentrantReadWriteLock保证线程安全
   - 支持自动加载和保存

**验收标准**:
- ✅ 接口定义完整
- ✅ 两种实现可正常工作
- ✅ 单元测试通过

#### 2.2 BaseAgent包装器
**任务**: 实现Agent基类，封装AgentScope复杂性

**技术方案**:
1. 定义抽象基类
   ```java
   public abstract class BaseAgent {
       protected final String name;
       protected final String systemPrompt;
       protected final LLMModel llmModel;
       protected final Memory memory;
       protected final List<Object> tools;

       public String chat(String userMessage);
       protected void registerTool(Object tool);
   }
   ```

2. 实现ReAct循环
   - generateResponse(): 生成响应
   - reactLoop(): ReAct推理循环
   - callLLM(): 调用LLM
   - parseToolCalls(): 解析工具调用

**验收标准**:
- ✅ BaseAgent提供完整生命周期
- ✅ ReAct循环正确实现
- ✅ 工具调用正常工作

#### 2.3 工具系统实现
**任务**: 实现工具Schema生成和执行

**技术方案**:
1. ToolSchemaGenerator
   - 扫描工具类的公共方法
   - 生成工具Schema
   - 转换为AgentScope格式

2. ToolExecutor
   - 执行单个工具
   - 批量执行工具
   - 处理参数类型转换

**验收标准**:
- ✅ Schema生成正确
- ✅ 工具执行成功
- ✅ 错误处理完善

### 2.3 Phase 3: REST API实现（已完成）

#### 3.1 Controller层
**任务**: 实现REST API控制器

**技术方案**:
1. AgentController
   ```java
   @RestController
   @RequestMapping("/api/agents")
   public class AgentController {
       @PostMapping("/chat")
       public ResponseEntity<ChatResponse> chat(
           @RequestBody ChatRequest request
       );

       @GetMapping("/types")
       public List<AgentInfo> getTypes();

       @GetMapping("/{type}/history")
       public List<Msg> getHistory(@PathVariable String type);

       @DeleteMapping("/{type}/history")
       public void clearHistory(@PathVariable String type);
   }
   ```

2. 请求/响应模型
   - ChatRequest/ChatResponse
   - AgentInfo
   - 统一响应格式

**验收标准**:
- ✅ 所有API可访问
- ✅ 返回格式统一
- ✅ 错误处理完善

#### 3.2 AgentFactory实现
**任务**: 实现Agent工厂和管理

**技术方案**:
1. AgentFactory
   ```java
   @Component
   public class AgentFactory {
       private final Map<String, BaseAgent> agents = new ConcurrentHashMap<>();

       public BaseAgent createAgent(String type);
       public BaseAgent getAgent(String type);
       public List<String> getSupportedTypes();
   }
   ```

2. 支持的Agent类型
   - customer-service
   - study-partner

**验收标准**:
- ✅ 工厂模式正确实现
- ✅ Agent单例管理
- ✅ 类型查询正常

### 2.4 Phase 4: 工具实现（已完成）

#### 4.1 基础工具
- ✅ TimeTool - 时间相关工具
- ✅ CalculatorTool - 计算器工具
- ✅ WeatherTool - 天气查询工具

#### 4.2 领域工具
- ✅ CustomerServiceTool - 客服工具
- ✅ StudyTool - 学习工具

### 2.5 Phase 5: 具体Agent实现（已完成）

#### 5.1 CustomerServiceAgent
**任务**: 实现智能客服Agent

**技术方案**:
- 继承BaseAgent
- 注册客服相关工具
- 配置客服系统提示词

**验收标准**:
- ✅ 可以处理客服问题
- ✅ 工具调用正常
- ✅ 对话流畅

#### 5.2 StudyPartnerAgent
**任务**: 实现学习伴侣Agent

**技术方案**:
- 继承BaseAgent
- 注册学习相关工具
- 配置学习伴侣系统提示词

**验收标准**:
- ✅ 可以辅助学习
- ✅ 知识查询准确
- ✅ 教学方式合理

### 2.6 Phase 6: 测试和文档（已完成）

#### 6.1 单元测试
**覆盖范围**:
- Memory实现测试
- 工具功能测试
- Agent行为测试
- API接口测试

#### 6.2 文档编写
- ✅ SDD文档
- ✅ API参考文档
- ✅ 使用指南
- ✅ 最佳实践

## 3. 技术选型

### 3.1 为什么选择AgentScope？

#### 优势
- ✅ 官方Java SDK，稳定可靠
- ✅ 支持DashScope集成
- ✅ 提供完整的工具调用机制
- ✅ 活跃的社区支持
- ✅ 详尽的文档

#### 替代方案
1. **LangChain4j**
   - 优势: 功能丰富，社区活跃
   - 劣势: 学习曲线陡峭

2. **Spring AI**
   - 优势: Spring生态集成好
   - 劣势: 相对较新，文档不足

**决策**: 选择AgentScope，因为官方支持且文档完善

### 3.2 为什么选择Spring Boot？

#### 优势
- ✅ 成熟的Java企业级框架
- ✅ 自动配置简化开发
- ✅ 丰富的生态系统
- ✅ 便于REST API开发

### 3.3 为什么选择JSON文件持久化？

#### 优势
- ✅ 简单易实现
- ✅ 可读性好
- ✅ 跨平台兼容
- ✅ 便于调试

#### 替代方案
1. **数据库存储**
   - 优势: 性能好，可扩展
   - 劣势: 增加复杂度

2. **Redis缓存**
   - 优势: 高性能
   - 劣势: 需要额外部署

**决策**: 选择JSON文件，适合Demo项目

## 4. 依赖关系

### 4.1 模块依赖图

```
┌──────────────────┐
│  Controller      │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│  AgentFactory    │
└────────┬─────────┘
         │
         ▼
┌──────────────────┐
│  BaseAgent       │
└────────┬─────────┘
         │
    ┌────┴────┐
    ▼         ▼
┌────────┐ ┌────────┐
│ Memory │ │ Tools  │
└────────┘ └────────┘
```

### 4.2 实施顺序

1. **基础设施**: Memory接口 → Memory实现
2. **核心框架**: BaseAgent → 工具系统
3. **业务层**: AgentFactory → 具体Agent
4. **API层**: Controller → API模型

### 4.3 关键路径

```
Memory → BaseAgent → AgentFactory → Controller → 完整功能
```

## 5. 风险评估

### 5.1 技术风险

#### 风险1: AgentScope兼容性
**描述**: AgentScope版本更新可能带来不兼容变更

**影响**: 中等

**应对措施**:
- 锁定版本号（1.0.9）
- 关注官方更新公告
- 定期测试新版本

#### 风险2: LLM API稳定性
**描述**: DashScope API可能出现不稳定情况

**影响**: 高

**应对措施**:
- 实现重试机制
- 提供降级方案
- 记录详细日志

### 5.2 性能风险

#### 风险1: 并发性能
**描述**: 高并发情况下性能可能不足

**影响**: 中等

**应对措施**:
- 使用线程池管理
- 实现请求限流
- 优化内存使用

#### 风险2: 内存占用
**描述**: 长时间运行可能内存泄漏

**影响**: 中等

**应对措施**:
- 定期内存分析
- 及时清理资源
- 实现滑动窗口

### 5.3 安全风险

#### 风险1: API密钥泄露
**描述**: API密钥可能被意外提交到代码仓库

**影响**: 高

**应对措施**:
- 使用环境变量
- .gitignore排除配置文件
- 代码审查检查

## 6. 时间计划

### 6.1 已完成阶段

| 阶段 | 任务 | 计划时间 | 实际时间 | 状态 |
|------|------|----------|----------|------|
| Phase 1 | 项目基础搭建 | 1天 | 1天 | ✅ |
| Phase 2 | 核心框架实现 | 3天 | 3天 | ✅ |
| Phase 3 | REST API实现 | 2天 | 2天 | ✅ |
| Phase 4 | 工具实现 | 2天 | 2天 | ✅ |
| Phase 5 | Agent实现 | 2天 | 2天 | ✅ |
| Phase 6 | 测试和文档 | 3天 | 3天 | ✅ |

**总计**: 13天（实际完成）

### 6.2 未来计划

| 阶段 | 任务 | 预计时间 | 优先级 |
|------|------|----------|--------|
| Phase 7 | 流式响应支持 | 2天 | 中 |
| Phase 8 | 性能优化 | 3天 | 中 |
| Phase 9 | 多模态支持 | 5天 | 低 |
| Phase 10 | 生产部署 | 2天 | 低 |

## 7. 技术债务

### 7.1 当前技术债务

1. **异常处理**: 部分异常处理不够细致
   - 影响: 低
   - 计划: Phase 8改进

2. **日志记录**: 日志级别和内容需要优化
   - 影响: 低
   - 计划: Phase 8改进

3. **测试覆盖**: 部分边界情况测试不足
   - 影响: 中
   - 计划: 持续改进

### 7.2 债务偿还计划

- **短期**（1-2周）: 补充边界测试
- **中期**（1-2月）: 完善异常处理
- **长期**（3-6月）: 性能优化

## 8. 质量保证

### 8.1 代码审查流程
1. 开发者提交PR
2. 自动化测试运行
3. 代码审查
4. 反馈和修改
5. 合并到主分支

### 8.2 测试策略
- **单元测试**: 每个类都有测试
- **集成测试**: 测试组件协作
- **端到端测试**: 测试完整流程

### 8.3 文档标准
- **代码文档**: 所有公共API有JavaDoc
- **设计文档**: SDD文档完整
- **用户文档**: 使用指南清晰

## 9. 参考资料

### 9.1 技术文档
- [spec.md](./spec.md) - 功能规格
- [README.md](./README.md) - 总体设计
- [API-Reference.md](./API-Reference.md) - API参考

### 9.2 外部资源
- [AgentScope文档](https://github.com/modelscope/agentscope)
- [Spring Boot文档](https://spring.io/projects/spring-boot)
- [ReAct论文](https://arxiv.org/abs/2210.03629)

---

**本实施计划指导ReAct框架的技术实现，所有开发活动都应遵循此计划进行。**
