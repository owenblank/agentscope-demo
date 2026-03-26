# 记忆管理系统技术实施计划

## 文档信息
- **文档编号**: SDD-003-PLAN
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 技术架构

### 1.1 整体架构

```
┌─────────────────────────────────────────┐
│           BaseAgent                     │
│  ┌─────────────────────────────────┐   │
│  │     memory: Memory              │   │
│  └─────────────────────────────────┘   │
└──────────────┬──────────────────────────┘
               │
               │ 实现
               │
       ┌───────┴────────┐
       │ Memory接口      │
       │  ┌───────────┐  │
       │  │ + add()   │  │
       │  │ + getAll()│  │
       │  │ + getRecent()│ │
       │  │ + clear() │  │
       │  │ + size()  │  │
       │  └───────────┘  │
       └───────┬─────────┘
               │
               │ 实现
               │
    ┌──────────┴──────────┐
    │                     │
┌───▼──────────┐   ┌──────▼──────────┐
│ InMemory     │   │ LongTerm        │
│ Memory       │   │ Memory          │
├──────────────┤   ├──────────────────┤
│ ArrayList    │   │ JSON File       │
│ Sliding Win  │   │ ReadWriteLock   │
│ No Thread    │   │ Thread Safety   │
│ Safety       │   │ Persistence     │
└──────────────┘   └──────────────────┘
```

### 1.2 技术选型

#### 存储技术
- **InMemoryMemory**: ArrayList
- **LongTermMemory**: JSON文件 + Jackson

#### 并发技术
- **InMemoryMemory**: 不保证线程安全（单线程使用）
- **LongTermMemory**: ReentrantReadWriteLock

#### 持久化技术
- **序列化**: Jackson ObjectMapper
- **文件操作**: Java NIO

## 2. 实施步骤

### 2.1 Phase 1: Memory接口设计（已完成）

#### 任务1.1: 定义接口
```java
public interface Memory {
    void add(Msg message);
    List<Msg> getAll();
    List<Msg> getRecent(int n);
    void clear();
    int size();
}
```

#### 任务1.2: 添加文档
- JavaDoc注释
- 使用说明
- 实现指南

### 2.2 Phase 2: InMemoryMemory实现（已完成）

#### 任务2.1: 基本实现
```java
public class InMemoryMemory implements Memory {
    private final int maxSize;
    private final List<Msg> messages;

    public InMemoryMemory(int maxSize) {
        this.maxSize = maxSize;
        this.messages = new ArrayList<>();
    }

    @Override
    public void add(Msg message) {
        messages.add(message);
        if (messages.size() > maxSize) {
            messages.remove(0);
        }
    }
}
```

#### 任务2.2: 滑动窗口
- 超过容量自动删除
- 保留最新消息

### 2.3 Phase 3: LongTermMemory实现（已完成）

#### 任务3.1: 文件存储
```java
public class LongTermMemory implements Memory {
    private final String storagePath;
    private final String sessionId;
    private final List<Msg> messages;
    private final ReadWriteLock lock;

    public LongTermMemory(String storagePath, String sessionId) {
        this.storagePath = storagePath;
        this.sessionId = sessionId;
        this.messages = new ArrayList<>();
        this.lock = new ReentrantReadWriteLock();
        loadFromFile();
    }
}
```

#### 任务3.2: 线程安全
- 使用ReadWriteLock
- 读多写少优化
- 公平锁策略

### 2.4 Phase 4: 持久化优化（已完成）

#### 任务4.1: 异步保存
- 减少阻塞时间
- 提高响应速度

#### 任务4.2: 批量操作
- 批量添加消息
- 减少IO次数

## 3. 技术细节

### 3.1 滑动窗口实现

**实现原理**:
```java
public void add(Msg message) {
    messages.add(message);

    // 超过最大容量时移除最旧的消息
    while (messages.size() > maxSize) {
        messages.remove(0);
    }
}
```

**优化方案**:
- 使用LinkedList优化删除
- 使用ArrayDeque提高性能

### 3.2 线程安全实现

**读写锁**:
```java
private final ReadWriteLock lock = new ReentrantReadWriteLock(true);  // 公平锁

// 写操作
public void add(Msg message) {
    lock.writeLock().lock();
    try {
        messages.add(message);
        saveToFile();
    } finally {
        lock.writeLock().unlock();
    }
}

// 读操作
public List<Msg> getRecent(int n) {
    lock.readLock().lock();
    try {
        return new ArrayList<>(messages.subList(0, Math.min(n, messages.size())));
    } finally {
        lock.readLock().unlock();
    }
}
```

### 3.3 文件持久化

**文件结构**:
```java
private void saveToFile() {
    try {
        // 创建存储目录
        Path dir = Paths.get(storagePath);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        // 构建数据
        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", sessionId);
        data.put("messages", messages);
        data.put("lastUpdated", LocalDateTime.now().toString());

        // 写入文件
        Path file = dir.resolve("session-" + sessionId + ".json");
        objectMapper.writerWithDefaultPrettyPrinter()
            .writeValue(file.toFile(), data);

    } catch (IOException e) {
        log.error("保存记忆失败", e);
    }
}
```

## 4. 性能优化

### 4.1 内存优化

#### 对象复用
- 复用Msg对象
- 减少字符串创建

#### 容量预估
- 预分配List容量
- 减少扩容开销

### 4.2 IO优化

#### 异步写入
```java
private final ExecutorService executorService =
    Executors.newSingleThreadExecutor();

public void add(Msg message) {
    lock.writeLock().lock();
    try {
        messages.add(message);

        // 异步保存
        executorService.submit(this::saveToFile);
    } finally {
        lock.writeLock().unlock();
    }
}
```

#### 批量操作
```java
public void addAll(List<Msg> newMessages) {
    lock.writeLock().lock();
    try {
        messages.addAll(newMessages);
        saveToFile();  // 批量保存
    } finally {
        lock.writeLock().unlock();
    }
}
```

### 4.3 并发优化

#### 读写分离
- 读操作不互斥
- 写操作独占访问

#### 锁降级
```java
public List<Msg> getRecentWithUpdate(int n) {
    lock.writeLock().lock();
    try {
        // 写操作
        updateTimestamp();

        // 降级为读锁
        lock.readLock().lock();
    } finally {
        lock.writeLock().unlock();
    }

    try {
        // 读操作
        return new ArrayList<>(messages.subList(0, n));
    } finally {
        lock.readLock().unlock();
    }
}
```

## 5. 测试策略

### 5.1 单元测试

#### InMemoryMemory测试
```java
@Test
void testAddAndGet() {
    Memory memory = new InMemoryMemory(10);
    Msg msg = new Msg();
    msg.setRole("user");
    msg.setContent("测试");

    memory.add(msg);
    assertEquals(1, memory.size());
}
```

#### LongTermMemory测试
```java
@Test
void testPersistence() throws IOException {
    String path = "./test-memory";
    Memory memory = new LongTermMemory(path, "test-001");

    Msg msg = new Msg();
    msg.setRole("user");
    msg.setContent("测试");
    memory.add(msg);

    // 验证文件存在
    Path file = Paths.get(path, "session-test-001.json");
    assertTrue(Files.exists(file));

    // 清理
    Files.deleteIfExists(file);
}
```

### 5.2 并发测试

```java
@Test
void testConcurrentAccess() throws InterruptedException {
    Memory memory = new LongTermMemory("./test", "concurrent");
    int threadCount = 10;
    int operationsPerThread = 100;

    CountDownLatch latch = new CountDownLatch(threadCount);

    for (int i = 0; i < threadCount; i++) {
        new Thread(() -> {
            try {
                for (int j = 0; j < operationsPerThread; j++) {
                    Msg msg = new Msg();
                    msg.setRole("user");
                    msg.setContent("消息" + j);
                    memory.add(msg);
                }
            } finally {
                latch.countDown();
            }
        }).start();
    }

    latch.await();
    assertEquals(threadCount * operationsPerThread, memory.size());
}
```

## 6. 时间计划

| 阶段 | 任务 | 计划时间 | 实际时间 | 状态 |
|------|------|----------|----------|------|
| Phase 1 | 接口设计 | 0.5天 | 0.5天 | ✅ |
| Phase 2 | InMemoryMemory | 1天 | 1天 | ✅ |
| Phase 3 | LongTermMemory | 1.5天 | 1.5天 | ✅ |
| Phase 4 | 持久化优化 | 1天 | 1天 | ✅ |

**总计**: 4天（实际完成）

## 7. 风险评估

### 7.1 技术风险

#### 风险1: 文件损坏
**影响**: 高

**应对**:
- 定期备份
- 数据校验
- 恢复机制

#### 风险2: 并发性能
**影响**: 中

**应对**:
- 读写锁优化
- 异步IO
- 连接池

### 7.2 性能风险

#### 风险1: 内存占用
**影响**: 中

**应对**:
- 滑动窗口
- 定期清理
- 监控告警

#### 风险2: 文件大小
**影响**: 低

**应对**:
- 消息压缩
- 定期归档
- 分片存储

## 8. 参考资料

- [spec.md](./spec.md) - 功能规格
- [README.md](./README.md) - 总体设计
- [Memory-Usage-Guide.md](./Memory-Usage-Guide.md) - 使用指南

---

**本实施计划指导记忆管理系统的技术实现，确保所有开发活动有序进行。**
