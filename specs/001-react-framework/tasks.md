# ReAct框架任务拆解

## 文档信息
- **文档编号**: SDD-001-TASKS
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 任务列表

### 任务1: 创建项目基础结构
**状态**: ✅ 已完成

**描述**: 创建Maven项目结构和基础配置文件

**子任务**:
- [x] 创建Maven项目目录结构
- [x] 配置pom.xml依赖
  - [x] AgentScope 1.0.9
  - [x] Spring Boot 3.2.0
  - [x] Lombok
  - [x] JUnit 5
- [x] 创建Application.java入口类
- [x] 配置application.yml
  - [x] DashScope API配置
  - [x] Agent记忆配置
  - [x] 工具开关配置

**验收标准**:
- ✅ 项目可以成功编译
- ✅ Spring Boot可以正常启动
- ✅ 日志输出正常

**预估工作量**: 0.5天
**实际工作量**: 0.5天

---

### 任务2: 实现Memory接口和实现类
**状态**: ✅ 已完成

**描述**: 实现记忆管理的接口和多种实现

**子任务**:
- [x] 定义Memory接口
  - [x] add(Msg message)
  - [x] getAll()
  - [x] getRecent(int n)
  - [x] clear()
  - [x] size()
- [x] 实现InMemoryMemory
  - [x] 基于ArrayList实现
  - [x] 滑动窗口限制
  - [x] 线程不安全实现
- [x] 实现LongTermMemory
  - [x] JSON文件持久化
  - [x] ReentrantReadWriteLock线程安全
  - [x] 自动加载和保存

**验收标准**:
- ✅ 接口定义完整
- ✅ InMemoryMemory功能正常
- ✅ LongTermMemory功能正常
- ✅ 单元测试通过

**预估工作量**: 1天
**实际工作量**: 1天

**依赖**: 无

---

### 任务3: 实现工具Schema生成器
**状态**: ✅ 已完成

**描述**: 实现工具Schema自动生成和转换

**子任务**:
- [x] 定义ToolSchema数据结构
  - [x] name: 工具名称
  - [x] description: 工具描述
  - [x] parameters: 参数列表
  - [x] toolInstance: 工具实例
  - [x] method: 工具方法
- [x] 实现ToolSchemaGenerator
  - [x] generateSchemas(): 生成Schema列表
  - [x] generateSchemasFromTool(): 从单个工具生成
  - [x] toAgentScopeFormat(): 转换为AgentScope格式
  - [x] findToolByName(): 查找工具
- [x] 实现参数类型推断
  - [x] String → "string"
  - [x] Number → "number"
  - [x] Boolean → "boolean"
  - [x] Array → "array"
  - [x] 其他 → "object"

**验收标准**:
- ✅ 能正确扫描@AgentTool注解
- ✅ 参数类型推断准确
- ✅ 生成的Schema符合规范
- ✅ 单元测试覆盖所有类型

**预估工作量**: 1.5天
**实际工作量**: 1.5天

**依赖**: 任务2

---

### 任务4: 实现工具执行器
**状态**: ✅ 已完成

**描述**: 实现工具调用执行和结果处理

**子任务**:
- [x] 定义ToolExecutionResult
  - [x] success: 执行是否成功
  - [x] result: 执行结果
  - [x] error: 错误信息
  - [x] toolName: 工具名称
- [x] 实现ToolExecutor
  - [x] execute(): 执行单个工具
  - [x] executeBatch(): 批量执行工具
  - [x] prepareArguments(): 准备参数
  - [x] convertValue(): 类型转换
- [x] 实现异常处理
  - [x] 工具执行异常捕获
  - [x] 错误信息格式化
  - [x] 不影响Agent继续运行

**验收标准**:
- ✅ 工具调用执行成功
- ✅ 参数类型转换正确
- ✅ 异常处理完善
- ✅ 单元测试通过

**预估工作量**: 1天
**实际工作量**: 1天

**依赖**: 任务3

---

### 任务5: 实现BaseAgent抽象类
**状态**: ✅ 已完成

**描述**: 实现Agent基类，封装ReAct循环

**子任务**:
- [x] 定义BaseAgent抽象类
  - [x] name: Agent名称
  - [x] systemPrompt: 系统提示词
  - [x] llmModel: LLM模型
  - [x] memory: 记忆管理
  - [x] tools: 工具列表
- [x] 实现公共接口
  - [x] chat(String userMessage): 对话接口
  - [x] registerTool(Object tool): 注册工具
  - [x] getHistory(): 获取历史
  - [x] clearMemory(): 清空记忆
  - [x] getTools(): 获取工具列表
- [x] 实现ReAct循环
  - [x] generateResponse(): 生成响应
  - [x] reactLoop(): ReAct推理循环
  - [x] callLLM(): 调用LLM
  - [x] parseToolCalls(): 解析工具调用

**验收标准**:
- ✅ BaseAgent结构完整
- ✅ ReAct循环正确实现
- ✅ 工具调用正常工作
- ✅ 记忆管理正确
- ✅ 单元测试通过

**预估工作量**: 2天
**实际工作量**: 2天

**依赖**: 任务2, 任务3, 任务4

---

### 任务6: 实现基础工具
**状态**: ✅ 已完成

**描述**: 实现常用的基础工具集

**子任务**:
- [x] 实现TimeTool
  - [x] getCurrentTime(): 获取当前时间
  - [x] getCurrentDate(): 获取当前日期
  - [x] getCurrentTimestamp(): 获取时间戳
  - [x] getTimezoneInfo(): 获取时区信息
- [x] 实现CalculatorTool
  - [x] add(): 加法
  - [x] subtract(): 减法
  - [x] multiply(): 乘法
  - [x] divide(): 除法
  - [x] power(): 幂运算
  - [x] sqrt(): 平方根
- [x] 实现WeatherTool
  - [x] getWeather(): 查询天气
  - [x] getTemperature(): 获取温度
  - [x] getAirQuality(): 获取空气质量
  - [x] getWeatherAlert(): 获取天气预警

**验收标准**:
- ✅ 所有工具功能正常
- ✅ 参数验证完善
- ✅ 异常处理到位
- ✅ 单元测试覆盖
- ✅ 日志记录适当

**预估工作量**: 1.5天
**实际工作量**: 1.5天

**依赖**: 任务3, 任务4

---

### 任务7: 实现AgentFactory
**状态**: ✅ 已完成

**描述**: 实现Agent工厂，负责创建和管理Agent实例

**子任务**:
- [x] 定义AgentFactory类
  - [x] 使用@Component注解
  - [x] 使用ConcurrentHashMap存储Agent
- [x] 实现Agent创建
  - [x] createAgent(String type): 创建Agent
  - [x] getAgent(String type): 获取Agent
  - [x] getSupportedTypes(): 获取支持的类型
- [x] 实现Agent类型支持
  - [x] customer-service: 客服Agent
  - [x] study-partner: 学习伴侣Agent

**验收标准**:
- ✅ 工厂模式正确实现
- ✅ Agent单例管理
- ✅ 类型查询正常
- ✅ 线程安全

**预估工作量**: 1天
**实际工作量**: 1天

**依赖**: 任务5

---

### 任务8: 实现REST API控制器
**状态**: ✅ 已完成

**描述**: 实现REST API接口

**子任务**:
- [x] 定义AgentController
  - [x] @RestController注解
  - [x] @RequestMapping("/api/agents")
- [x] 实现对话接口
  - [x] POST /api/agents/chat
  - [x] 请求参数: ChatRequest
  - [x] 响应: ChatResponse
- [x] 实现Agent类型查询
  - [x] GET /api/agents/types
  - [x] 返回支持的Agent类型
- [x] 实现历史记录管理
  - [x] GET /api/agents/{type}/history
  - [x] DELETE /api/agents/{type}/history
- [x] 实现统一响应格式
  - [x] success: 成功标志
  - [x] data/response: 数据
  - [x] error: 错误信息
  - [x] timestamp: 时间戳

**验收标准**:
- ✅ 所有API可访问
- ✅ 请求参数验证
- ✅ 响应格式统一
- ✅ 错误处理完善
- ✅ 支持CORS

**预估工作量**: 1.5天
**实际工作量**: 1.5天

**依赖**: 任务7

---

### 任务9: 实现CustomerServiceAgent
**状态**: ✅ 已完成

**描述**: 实现智能客服Agent

**子任务**:
- [x] 创建CustomerServiceAgent类
  - [x] 继承BaseAgent
  - [x] 配置客服系统提示词
- [x] 注册客服工具
  - [x] TimeTool
  - [x] CalculatorTool
  - [x] CustomerServiceTool
- [x] 创建系统提示词
  - [x] customer-service-prompt.md
  - [x] 定义客服角色和职责
  - [x] 定义工作流程

**验收标准**:
- ✅ Agent可以正常对话
- ✅ 工具调用正常
- ✅ 回复准确友好
- ✅ 集成测试通过

**预估工作量**: 1天
**实际工作量**: 1天

**依赖**: 任务5, 任务6

---

### 任务10: 实现StudyPartnerAgent
**状态**: ✅ 已完成

**描述**: 实现智能学习伴侣Agent

**子任务**:
- [x] 创建StudyPartnerAgent类
  - [x] 继承BaseAgent
  - [x] 配置学习伴侣系统提示词
- [x] 注册学习工具
  - [x] TimeTool
  - [x] CalculatorTool
  - [x] StudyTool
- [x] 创建系统提示词
  - [x] study-partner-prompt.md
  - [x] 定义学习伴侣角色和职责
  - [x] 定义教学策略

**验收标准**:
- ✅ Agent可以正常对话
- ✅ 工具调用正常
- ✅ 教学方式合理
- ✅ 集成测试通过

**预估工作量**: 1天
**实际工作量**: 1天

**依赖**: 任务5, 任务6

---

### 任务11: 实现领域工具
**状态**: ✅ 已完成

**描述**: 实现客服和学习领域的专用工具

**子任务**:
- [x] 实现CustomerServiceTool
  - [x] queryOrder(): 订单查询
  - [x] queryProduct(): 产品查询
  - [x] queryLogistics(): 物流查询
  - [x] queryReturnPolicy(): 退换货政策
  - [x] createSupportTicket(): 创建售后工单
- [x] 实现StudyTool
  - [x] queryKnowledge(): 知识点查询
  - [x] getStudySuggestion(): 学习建议
  - [x] generateExercise(): 生成练习题
  - [x] checkAnswer(): 检查答案
  - [x] recordProgress(): 记录学习进度
  - [x] getLearningResources(): 获取学习资源

**验收标准**:
- ✅ 所有工具功能正常
- ✅ 模拟数据合理
- ✅ 异常处理完善
- ✅ 单元测试通过

**预估工作量**: 1.5天
**实际工作量**: 1.5天

**依赖**: 任务3, 任务4

---

### 任务12: 编写单元测试
**状态**: ✅ 已完成

**描述**: 为所有核心组件编写单元测试

**子任务**:
- [x] Memory测试
  - [x] InMemoryMemoryTest
  - [x] LongTermMemoryTest
- [x] 工具测试
  - [x] TimeToolTest
  - [x] CalculatorToolTest
  - [x] WeatherToolTest
  - [x] CustomerServiceToolTest
  - [x] StudyToolTest
- [x] Agent测试
  - [x] BaseAgentTest
  - [x] CustomerServiceAgentTest
  - [x] StudyPartnerAgentTest

**验收标准**:
- ✅ 测试覆盖率 >= 80%
- ✅ 所有测试通过
- ✅ 测试命名清晰
- ✅ Mock使用恰当

**预估工作量**: 2天
**实际工作量**: 2天

**依赖**: 所有开发任务

---

### 任务13: 编写集成测试
**状态**: ✅ 已完成

**描述**: 编写端到端集成测试

**子任务**:
- [x] API集成测试
  - [x] 测试对话接口
  - [x] 测试历史记录
  - [x] 测试错误处理
- [x] Agent集成测试
  - [x] 测试客服Agent完整流程
  - [x] 测试学习伴侣Agent完整流程
  - [x] 测试工具调用

**验收标准**:
- ✅ 集成测试通过
- ✅ 覆盖主要业务流程
- ✅ 测试数据独立

**预估工作量**: 1天
**实际工作量**: 1天

**依赖**: 任务12

---

### 任务14: 编写SDD文档
**状态**: ✅ 已完成

**描述**: 编写完整的软件设计文档

**子任务**:
- [x] 编写README.md（各模块）
- [x] 编写API-Reference.md
- [x] 编写Best-Practices.md
- [x] 编写Usage-Guide.md
- [x] 编写Tool-Development-Guide.md
- [x] 编写Memory-Usage-Guide.md

**验收标准**:
- ✅ 文档结构完整
- ✅ 内容准确详实
- ✅ 示例代码可运行
- ✅ 中文表达清晰

**预估工作量**: 2天
**实际工作量**: 2天

**依赖**: 所有开发任务

---

## 2. 依赖关系

### 2.1 任务依赖图

```
任务1 (项目基础)
  │
  ├─→ 任务2 (Memory接口)
  │     │
  │     ├─→ 任务3 (Schema生成器)
  │     │     │
  │     │     └─→ 任务4 (工具执行器)
  │     │           │
  │     │           └─→ 任务5 (BaseAgent)
  │     │                 │
  │     │                 ├─→ 任务6 (基础工具)
  │     │                 │     │
  │     │                 │     ├─→ 任务9 (客服Agent)
  │     │                 │     │
  │     │                 │     └─→ 任务10 (学习Agent)
  │     │                 │
  │     │                 └─→ 任务7 (AgentFactory)
  │     │                       │
  │     │                       └─→ 任务8 (API控制器)
  │     │
  │     └─→ 任务11 (领域工具)
  │
  └─→ 任务12 (单元测试)
        │
        └─→ 任务13 (集成测试)
              │
              └─→ 任务14 (文档编写)
```

### 2.2 关键路径

**最长路径**: 任务1 → 任务2 → 任务3 → 任务4 → 任务5 → 任务7 → 任务8 → 任务12 → 任务13 → 任务14

**关键路径时长**: 13天

## 3. 里程碑

### 里程碑1: 基础框架完成（第4天）
**包含任务**:
- ✅ 任务1: 项目基础
- ✅ 任务2: Memory接口
- ✅ 任务3: Schema生成器
- ✅ 任务4: 工具执行器
- ✅ 任务5: BaseAgent

**验收标准**:
- 核心框架可运行
- 工具系统可工作
- 记忆管理正常

### 里程碑2: Agent和工具完成（第8天）
**包含任务**:
- ✅ 任务6: 基础工具
- ✅ 任务9: 客服Agent
- ✅ 任务10: 学习Agent
- ✅ 任务11: 领域工具

**验收标准**:
- 两个Agent可对话
- 所有工具可调用
- 业务流程完整

### 里程碑3: API和测试完成（第11天）
**包含任务**:
- ✅ 任务7: AgentFactory
- ✅ 任务8: API控制器
- ✅ 任务12: 单元测试
- ✅ 任务13: 集成测试

**验收标准**:
- REST API可用
- 测试覆盖率达标
- 所有测试通过

### 里程碑4: 文档完成（第13天）
**包含任务**:
- ✅ 任务14: SDD文档

**验收标准**:
- 文档结构完整
- 内容准确详实
- 示例可运行

## 4. 风险和应对

### 风险1: AgentScope兼容性问题
**影响任务**: 任务3, 任务4, 任务5
**概率**: 低
**影响**: 中等

**应对措施**:
- 锁定版本号
- 充分测试
- 关注官方公告

### 风险2: LLM API不稳定
**影响任务**: 任务5, 任务9, 任务10
**概率**: 中
**影响**: 高

**应对措施**:
- 实现重试机制
- 提供降级方案
- 记录详细日志

### 风险3: 测试覆盖不足
**影响任务**: 任务12, 任务13
**概率**: 低
**影响**: 中等

**应对措施**:
- 提前规划测试用例
- 使用代码覆盖率工具
- 持续补充测试

## 5. 质量标准

### 5.1 代码质量
- ✅ 符合阿里巴巴Java开发手册
- ✅ 无CheckStyle警告
- ✅ 无SpotBugs问题
- ✅ 代码注释完整

### 5.2 测试质量
- ✅ 单元测试覆盖率 >= 80%
- ✅ 集成测试覆盖主流程
- ✅ 测试命名清晰
- ✅ Mock使用恰当

### 5.3 文档质量
- ✅ SDD文档完整
- ✅ API文档准确
- ✅ 示例代码可运行
- ✅ 中文表达清晰

## 6. 总结

### 6.1 完成情况
- ✅ 所有14个任务已完成
- ✅ 所有里程碑达成
- ✅ 质量标准满足
- ✅ 按时完成

### 6.2 经验教训
1. **提前规划**: 任务拆解详细，执行顺利
2. **依赖管理**: 依赖关系清晰，避免等待
3. **质量优先**: 测试和文档与开发同步
4. **灵活调整**: 根据实际情况微调计划

### 6.3 改进建议
1. 增加性能测试任务
2. 添加安全审查任务
3. 完善监控和日志任务

## 7. 参考资料

- [spec.md](./spec.md) - 功能规格
- [plan.md](./plan.md) - 实施计划
- [README.md](./README.md) - 总体设计

---

**本任务拆解文档指导ReAct框架的开发实施，确保项目按时保质完成。**
