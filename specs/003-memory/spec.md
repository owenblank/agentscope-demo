# 记忆管理系统功能规格

## 文档信息
- **文档编号**: SDD-003-SPEC
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已实现

## 1. 概述

### 1.1 背景
记忆管理是ReAct Agent的核心组成部分，使Agent能够记住对话历史，保持上下文连贯性，实现多轮对话。

### 1.2 目标
提供灵活、高效、可靠的记忆管理系统，包括：
- 统一的记忆接口（Memory）
- 多种存储实现（内存、持久化）
- 灵活的记忆管理策略
- 线程安全保证
- 高效的存取性能

### 1.3 范围
本规格说明涵盖：
- Memory接口定义
- InMemoryMemory实现
- LongTermMemory实现
- 记忆生命周期管理
- 线程安全机制
- 消息保留策略

## 2. 功能需求

### 2.1 核心功能

#### FR-1: Memory接口
**描述**: 定义记忆管理的统一接口

**需求细节**:
- add(Msg message): 添加消息
- getAll(): 获取所有消息
- getRecent(int n): 获取最近N条消息
- clear(): 清空记忆
- size(): 获取消息数量

**验收标准**:
- ✅ 接口定义完整
- ✅ 方法签名清晰
- ✅ 有JavaDoc文档
- ✅ 易于实现和扩展

#### FR-2: InMemoryMemory实现
**描述**: 基于内存的记忆实现

**需求细节**:
- 使用ArrayList存储消息
- 实现滑动窗口限制
- 不保证线程安全
- 适合短期对话

**验收标准**:
- ✅ 基于ArrayList实现
- ✅ 滑动窗口正确工作
- ✅ 性能表现优秀
- ✅ 单元测试通过

#### FR-3: LongTermMemory实现
**描述**: 持久化记忆实现

**需求细节**:
- JSON文件持久化
- 使用ReadWriteLock保证线程安全
- 自动加载和保存
- 支持会话隔离

**验收标准**:
- ✅ JSON文件正确读写
- ✅ 线程安全保证
- ✅ 自动加载保存
- ✅ 单元测试通过

#### FR-4: 消息管理
**描述**: 高效的消息存取管理

**需求细节**:
- 支持消息追加
- 支持批量获取
- 支持清空操作
- 支持数量查询

**验收标准**:
- ✅ 所有操作正常
- ✅ 性能满足要求
- ✅ 边界条件处理

### 2.2 扩展功能

#### EF-1: 记忆压缩
**描述**: 自动压缩长对话历史

**需求细节**:
- 自动总结旧消息
- 保留关键信息
- 减少Token使用

#### EF-2: 记忆检索
**描述**: 基于相关性的记忆检索

**需求细节**:
- 语义相似度匹配
- 关键词检索
- 时间范围过滤

### 2.3 约束条件

#### 性能约束
- 添加消息 < 10ms
- 获取消息 < 50ms
- 清空消息 < 100ms
- 文件读写 < 500ms

#### 容量约束
- InMemoryMemory: 默认最大100条消息
- LongTermMemory: 无硬性限制
- 单条消息 < 10KB

## 3. 非功能需求

### 3.1 可靠性要求
- 数据不丢失
- 异常恢复
- 文件损坏修复

### 3.2 性能要求
- 快速存取
- 低内存占用
- 高并发支持

### 3.3 可扩展性要求
- 易于实现新存储
- 支持多种存储策略
- 支持自定义序列化

## 4. 数据模型

### 4.1 Msg对象

**描述**: AgentScope框架的消息对象

**数据结构**:
```java
public class Msg {
    private String role;        // 消息角色
    private String content;     // 消息内容
    private String name;        // 消息名称（可选）

    // Getter和Setter
}
```

**角色类型**:
- system: 系统消息
- user: 用户消息
- assistant: 助手消息
- function: 函数消息

### 4.2 记忆存储格式

#### 内存格式
```java
List<Msg> messages = new ArrayList<>();
```

#### 文件格式
```json
{
  "sessionId": "session-123",
  "messages": [
    {
      "role": "user",
      "content": "你好"
    },
    {
      "role": "assistant",
      "content": "您好！有什么可以帮助您的？"
    }
  ],
  "lastUpdated": "2026-03-19T10:30:00"
}
```

## 5. 接口定义

### 5.1 Memory接口

```java
public interface Memory {
    /**
     * 添加消息到记忆
     * @param message 消息对象
     */
    void add(Msg message);

    /**
     * 获取所有消息
     * @return 消息列表
     */
    List<Msg> getAll();

    /**
     * 获取最近N条消息
     * @param n 消息数量
     * @return 消息列表
     */
    List<Msg> getRecent(int n);

    /**
     * 清空记忆
     */
    void clear();

    /**
     * 获取消息总数
     * @return 消息数量
     */
    int size();
}
```

### 5.2 实现要求

#### InMemoryMemory
- 使用ArrayList存储
- 实现滑动窗口
- 不保证线程安全

#### LongTermMemory
- JSON文件存储
- ReadWriteLock保证线程安全
- 自动加载和保存

## 6. 设计规范

### 6.1 滑动窗口

**描述**: 限制记忆最大容量

**实现**:
```java
public void add(Msg message) {
    messages.add(message);

    // 超过最大容量时移除最旧的消息
    if (messages.size() > maxSize) {
        messages.remove(0);
    }
}
```

### 6.2 线程安全

**描述**: 保证并发访问安全

**实现**:
```java
private final ReadWriteLock lock = new ReentrantReadWriteLock();

public void add(Msg message) {
    lock.writeLock().lock();
    try {
        messages.add(message);
        saveToFile();
    } finally {
        lock.writeLock().unlock();
    }
}

public List<Msg> getRecent(int n) {
    lock.readLock().lock();
    try {
        return new ArrayList<>(messages.subList(0, n));
    } finally {
        lock.readLock().unlock();
    }
}
```

### 6.3 持久化策略

**自动保存**:
- 每次添加消息后保存
- 使用异步IO提高性能

**文件命名**:
```
memory/session-{sessionId}.json
```

## 7. 消息保留设计

### 7.1 保留策略

#### 时间窗口
- 保留最近N小时的消息
- 定期清理过期消息

#### 数量窗口
- 保留最近N条消息
- 自动滚动删除

#### 重要性权重
- 系统消息永久保留
- 用户消息优先保留
- 工具调用可丢弃

### 7.2 清理机制

#### 自动清理
```java
@Scheduled(cron = "0 0 * * * ?")  // 每小时执行
public void cleanupOldMessages() {
    // 清理24小时前的消息
    LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
    messages.removeIf(msg -> msg.getTimestamp().isBefore(cutoff));
}
```

#### 手动清理
```java
public void clear() {
    messages.clear();
    saveToFile();
}
```

## 8. 验收标准

### 8.1 功能验收
- [x] Memory接口定义完整
- [x] InMemoryMemory功能正常
- [x] LongTermMemory功能正常
- [x] 所有测试通过

### 8.2 性能验收
- [x] 添加消息 < 10ms
- [x] 获取消息 < 50ms
- [x] 文件操作 < 500ms
- [x] 并发性能良好

### 8.3 文档验收
- [x] 接口文档完整
- [x] 使用指南清晰
- [x] 示例代码可运行

## 9. 使用场景

### 9.1 短期对话
**场景**: 临时咨询、简单问答

**推荐**: InMemoryMemory

**配置**:
```java
Memory memory = new InMemoryMemory(50);  // 保留最近50条
```

### 9.2 长期记忆
**场景**: 客户服务、学习伴侣

**推荐**: LongTermMemory

**配置**:
```java
Memory memory = new LongTermMemory("./data/memory", "session-123");
```

### 9.3 高并发场景
**场景**: 多用户同时访问

**推荐**: LongTermMemory（线程安全）

**注意事项**:
- 确保sessionId唯一
- 监控文件锁竞争
- 考虑使用Redis

## 10. 参考资料

- [README.md](./README.md) - 记忆管理总体设计
- [Memory-Usage-Guide.md](./Memory-Usage-Guide.md) - 记忆使用指南
- [message-retention-design.md](./message-retention-design.md) - 消息保留设计

---

**本规格说明是记忆管理系统的源头文档，所有设计和实现都应基于此文档展开。**
