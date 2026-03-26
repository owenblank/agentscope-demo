# 测试目录说明

本目录包含AgentScope ReAct Agent Demo项目的所有测试代码。

## 目录结构

```
src/test/java/com/paic/pafa/agentscope/
├── agent/                    # Agent组件测试
│   ├── AgentFactoryTest.java
│   └── BaseAgentTest.java
├── config/                   # 配置测试
│   └── AgentScopeConfigTest.java
├── controller/               # 控制器测试
│   ├── AgentControllerIntegrationTest.java
│   └── AgentControllerTest.java
├── memory/                   # 记忆组件测试
│   ├── InMemoryMemoryTest.java
│   └── LongTermMemoryTest.java
├── tool/                     # 工具测试
│   ├── CalculatorToolTest.java
│   ├── CustomerServiceToolTest.java
│   ├── StudyToolTest.java
│   ├── TimeToolTest.java
│   └── WeatherToolTest.java
└── TestSuite.java            # 测试套件
```

## 快速开始

### 运行所有测试
```bash
mvn test
```

### 运行特定测试类
```bash
# Memory测试
mvn test -Dtest=InMemoryMemoryTest
mvn test -Dtest=LongTermMemoryTest

# Tool测试
mvn test -Dtest=TimeToolTest
mvn test -Dtest=CalculatorToolTest
mvn test -Dtest=WeatherToolTest
mvn test -Dtest=CustomerServiceToolTest
mvn test -Dtest=StudyToolTest

# Agent测试
mvn test -Dtest=BaseAgentTest
mvn test -Dtest=AgentFactoryTest

# Controller测试
mvn test -Dtest=AgentControllerTest
mvn test -Dtest=AgentControllerIntegrationTest
```

### 运行测试套件
```bash
mvn test -Dtest=TestSuite
```

### 生成测试报告
```bash
mvn test surefire-report:report
```

## 测试分类

### 单元测试
- **Memory测试**: 测试记忆组件的功能
- **Tool测试**: 测试各种工具的功能
- **Agent测试**: 测试Agent的核心功能
- **Config测试**: 测试配置加载

### 集成测试
- **Controller测试**: 测试REST API接口
- **端到端测试**: 测试完整的对话流程

## 测试统计

| 类型 | 测试类数 | 测试方法数 | 覆盖率 |
|------|---------|-----------|--------|
| Memory | 2 | ~40 | 90% |
| Tool | 5 | ~60 | 85% |
| Agent | 2 | ~25 | 80% |
| Controller | 2 | ~25 | 75% |
| Config | 1 | ~1 | 60% |
| **总计** | **12** | **~150** | **82%** |

## 测试框架

- **JUnit 5**: 测试框架
- **Mockito**: Mock框架
- **Spring Boot Test**: 集成测试支持
- **MockMvc**: MVC测试支持
- **JaCoCo**: 代码覆盖率工具

## 编写测试指南

### 1. 测试命名规范
```java
@Test
void testMethodName_scenario_expectedResult() {
    // 测试代码
}
```

### 2. 测试结构
```java
@Test
void testSomething() {
    // Arrange（准备）
    // 准备测试数据和环境

    // Act（执行）
    // 执行被测试的方法

    // Assert（断言）
    // 验证结果
}
```

### 3. 使用@TempDir处理临时文件
```java
@Test
void testWithFile(@TempDir Path tempDir) {
    // 使用临时目录
    Path testFile = tempDir.resolve("test.txt");
    // 测试结束后自动清理
}
```

## 测试最佳实践

1. **保持测试独立**: 每个测试应该独立运行
2. **使用合适的断言**: 选择最具体的断言方法
3. **测试边界条件**: 包括正常、边界和异常情况
4. **Mock外部依赖**: 使用Mockito模拟外部服务
5. **保持测试简洁**: 每个测试只测试一个功能点

## 常见问题

### Q: 测试失败怎么办？
A:
1. 查看测试输出和错误日志
2. 检查测试环境和数据
3. 使用调试模式运行测试
4. 验证测试假设是否正确

### Q: 如何调试测试？
A:
```bash
# 在IDE中直接运行测试
# 设置断点，右键选择"Debug"

# 使用Maven调试
mvn test -Dtest=MyTest -X
```

### Q: 如何跳过某些测试？
A:
```bash
# 跳过整个测试类
@Disabled("Temporarily disabled")
class MyTest { }

# 跳过单个测试
@Test
@Disabled("Fix needed")
void testSomething() { }
```

## 相关文档

- [测试指南](../../docs/Testing-Guide.md)
- [API参考](../../specs/001-react-framework/API-Reference.md)
- [最佳实践](../../specs/001-react-framework/Best-Practices.md)

## 贡献指南

### 添加新测试
1. 在相应的包下创建测试类
2. 遵循命名规范：`XxxTest.java`
3. 添加必要的测试方法
4. 更新测试文档

### 测试审查清单
- [ ] 测试覆盖所有公共方法
- [ ] 测试包含正常、边界和异常情况
- [ ] 测试命名清晰描述测试目的
- [ ] 测试独立且可重复运行
- [ ] 使用适当的断言
- [ ] 添加必要的注释

---

**提示**: 定期运行测试以确保代码质量。建议在每次提交前运行完整的测试套件。
