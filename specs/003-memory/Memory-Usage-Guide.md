# 记忆管理使用指南

## 1. 快速开始

### 1.1 选择合适的记忆类型

```java
// 场景1：短对话，不需要持久化
Memory memory = new InMemoryMemory(100);
BaseAgent agent = new CustomerServiceAgent(prompt, model, memory);

// 场景2：长对话，需要持久化
Memory memory = new LongTermMemory("user-123", "./data/memory");
BaseAgent agent = new StudyPartnerAgent(prompt, model, memory);
```

### 1.2 基本使用

```java
// 创建记忆
Memory memory = new InMemoryMemory(100);

// 添加消息
Msg msg = new Msg();
msg.setRole("user");
msg.setContent("你好");
memory.add(msg);

// 获取历史
List<Msg> history = memory.getAll();

// 获取最近N条
List<Msg> recent = memory.getRecent(10);

// 清空记忆
memory.clear();
```

## 2. InMemoryMemory详细指南

### 2.1 创建实例

```java
// 默认容量（100条）
Memory memory = new InMemoryMemory();

// 自定义容量
Memory memory = new InMemoryMemory(50);
Memory memory = new InMemoryMemory(200);
```

### 2.2 滑动窗口机制

```java
Memory memory = new InMemoryMemory(5);

// 添加5条消息
for (int i = 1; i <= 5; i++) {
    Msg msg = new Msg();
    msg.setContent("消息" + i);
    memory.add(msg);
}
System.out.println("当前消息数: " + memory.size());  // 5

// 添加第6条消息
Msg msg6 = new Msg();
msg6.setContent("消息6");
memory.add(msg6);
System.out.println("当前消息数: " + memory.size());  // 还是5

// 第一条消息被自动删除
List<Msg> all = memory.getAll();
System.out.println("第一条消息: " + all.get(0).getContent());  // 消息2
```

### 2.3 使用场景

#### 适合使用InMemoryMemory的场景

```java
// 1. 单次咨询
public class OneTimeConsultation {
    public void handleConsultation(String userQuery) {
        Memory memory = new InMemoryMemory(20);
        BaseAgent agent = new CustomerServiceAgent(prompt, model, memory);

        String response = agent.chat(userQuery);
        // 对话结束后，内存自动释放
    }
}

// 2. API接口
@RestController
public class ApiController {
    @PostMapping("/chat")
    public String chat(@RequestBody String message) {
        Memory memory = new InMemoryMemory(50);
        BaseAgent agent = new AgentFactory().createAgent("type", "session");
        return agent.chat(message);
    }
}

// 3. 快速原型开发
public class Prototype {
    public void quickTest() {
        Memory memory = new InMemoryMemory(10);
        // 快速测试，不需要持久化
    }
}
```

### 2.4 性能特点

| 操作 | 时间复杂度 | 说明 |
|------|-----------|------|
| add() | O(1) 平均 | 偶尔O(n)当需要删除旧消息时 |
| getRecent() | O(n) | 需要复制列表 |
| getAll() | O(1) | 返回不可修改的视图 |
| clear() | O(1) | 直接清空 |
| size() | O(1) | 直接返回大小 |

## 3. LongTermMemory详细指南

### 3.1 创建实例

```java
// 创建长期记忆
Memory memory = new LongTermMemory(
    "user-123",           // 会话ID
    "./data/memory"       // 存储路径
);
```

### 3.2 文件存储格式

```json
// ./data/memory/session-user-123.json
[
  {
    "role": "system",
    "content": "你是一个智能客服助手。",
    "name": "System"
  },
  {
    "role": "user",
    "content": "你好",
    "name": "User"
  },
  {
    "role": "assistant",
    "content": "你好！有什么可以帮您的吗？",
    "name": "CustomerServiceAgent"
  }
]
```

### 3.3 会话恢复

```java
// 第一次使用
Memory memory1 = new LongTermMemory("user-123", "./data/memory");
BaseAgent agent1 = new StudyPartnerAgent(prompt, model, memory1);
agent1.chat("什么是机器学习？");

// 用户离开后...

// 第二次使用，自动恢复历史
Memory memory2 = new LongTermMemory("user-123", "./data/memory");
BaseAgent agent2 = new StudyPartnerAgent(prompt, model, memory2);

// Agent记得之前的对话
agent2.chat("继续讲解机器学习");
```

### 3.4 使用场景

#### 适合使用LongTermMemory的场景

```java
// 1. 学习伴侣
public class LearningApplication {
    public void startLearning(String userId) {
        Memory memory = new LongTermMemory(userId, "./data/memory");
        BaseAgent agent = new StudyPartnerAgent(prompt, model, memory);

        // 可以跨越多个会话
        agent.chat("今天想学数学");
        // ...
        // 第二天
        agent.chat("继续昨天的学习");
    }
}

// 2. 个人助理
public class PersonalAssistant {
    public void assist(String userId) {
        Memory memory = new LongTermMemory(userId, "./data/memory");
        BaseAgent agent = new AssistantAgent(prompt, model, memory);

        // 记住用户的偏好和历史
        agent.chat("提醒我下午3点开会");
    }
}

// 3. 客户关系管理
public class CRMSystem {
    public void handleCustomer(String customerId) {
        Memory memory = new LongTermMemory(customerId, "./data/memory");
        BaseAgent agent = new CustomerServiceAgent(prompt, model, memory);

        // 记住客户的历史对话
        agent.chat("我之前咨询的产品有货了吗？");
    }
}
```

### 3.5 线程安全

```java
// LongTermMemory是线程安全的
public class ConcurrentMemoryUsage {
    private final Memory memory =
        new LongTermMemory("shared-session", "./data/memory");

    public void concurrentAccess() {
        // 多个线程可以安全地访问
        ExecutorService executor = Executors.newFixedThreadPool(10);

        for (int i = 0; i < 100; i++) {
            executor.submit(() -> {
                Msg msg = new Msg();
                msg.setContent("消息" + UUID.randomUUID());
                memory.add(msg);  // 线程安全
            });
        }

        executor.shutdown();
    }
}
```

### 3.6 性能特点

| 操作 | 时间复杂度 | 说明 |
|------|-----------|------|
| add() | O(n) | 包括文件写入 |
| getRecent() | O(n) | 需要复制列表 |
| getAll() | O(n) | 需要复制列表 |
| clear() | O(n) | 需要清空文件 |
| 初始化 | O(n) | 需要从文件加载 |

### 3.7 文件I/O优化

```java
// 批量添加后一次性保存
public class OptimizedLongTermMemory extends LongTermMemory {

    private final List<Msg> pendingWrites = new ArrayList<>();
    private static final int BATCH_SIZE = 10;

    @Override
    public void add(Msg message) {
        lock.writeLock().lock();
        try {
            messages.add(message);
            pendingWrites.add(message);

            // 批量保存
            if (pendingWrites.size() >= BATCH_SIZE) {
                saveToFile();
                pendingWrites.clear();
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void flush() {
        lock.writeLock().lock();
        try {
            if (!pendingWrites.isEmpty()) {
                saveToFile();
                pendingWrites.clear();
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
}
```

## 4. 记忆管理最佳实践

### 4.1 容量设置

```java
// 根据对话特点设置容量
public class CapacitySettings {

    // 短对话：20-50条
    Memory shortConversation = new InMemoryMemory(30);

    // 标准对话：50-100条
    Memory standardConversation = new InMemoryMemory(75);

    // 长对话：100-200条
    Memory longConversation = new InMemoryMemory(150);

    // 专业场景：200-500条
    Memory professionalConversation = new InMemoryMemory(300);
}
```

### 4.2 上下文窗口管理

```java
public class ContextWindowManager {

    /**
     * 获取上下文消息（包括系统提示词）
     */
    public List<Msg> getContextMessages(Memory memory, String systemPrompt) {
        List<Msg> context = new ArrayList<>();

        // 1. 添加系统提示词
        Msg systemMsg = new Msg();
        systemMsg.setRole("system");
        systemMsg.setContent(systemPrompt);
        context.add(systemMsg);

        // 2. 添加历史对话（最近50条）
        List<Msg> history = memory.getRecent(50);
        context.addAll(history);

        return context;
    }

    /**
     * 获取带token限制的上下文
     */
    public List<Msg> getContextWithTokenLimit(
        Memory memory,
        String systemPrompt,
        int maxTokens
    ) {
        List<Msg> context = new ArrayList<>();
        int totalTokens = 0;

        // 添加系统提示词
        Msg systemMsg = new Msg();
        systemMsg.setRole("system");
        systemMsg.setContent(systemPrompt);
        context.add(systemMsg);
        totalTokens += estimateTokens(systemPrompt);

        // 从最近的消息开始添加
        List<Msg> history = memory.getAll();
        for (int i = history.size() - 1; i >= 0; i--) {
            Msg msg = history.get(i);
            int msgTokens = estimateTokens(msg.getContent());

            if (totalTokens + msgTokens > maxTokens) {
                break;
            }

            context.add(1, msg);  // 插入到系统提示词后
            totalTokens += msgTokens;
        }

        return context;
    }

    private int estimateTokens(String text) {
        // 简单估算：中文约1.5字符/token，英文约4字符/token
        return (int) (text.length() / 2.5);
    }
}
```

### 4.3 记忆清理策略

```java
public class MemoryCleanupStrategy {

    /**
     * 基于时间的清理
     */
    public void cleanupOldMemories(String storagePath, int daysToKeep) {
        long cutoffTime = System.currentTimeMillis() - (daysToKeep * 86400000L);

        File dir = new File(storagePath);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));

        if (files != null) {
            for (File file : files) {
                if (file.lastModified() < cutoffTime) {
                    file.delete();
                    log.info("删除过期记忆文件: {}", file.getName());
                }
            }
        }
    }

    /**
     * 基于大小的清理
     */
    public void cleanupBySize(String storagePath, long maxSizeBytes) {
        File dir = new File(storagePath);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));

        if (files != null) {
            // 按修改时间排序
            Arrays.sort(files, Comparator.comparingLong(File::lastModified));

            long totalSize = 0;
            for (File file : files) {
                totalSize += file.length();
                if (totalSize > maxSizeBytes) {
                    file.delete();
                    log.info("删除记忆文件以控制大小: {}", file.getName());
                }
            }
        }
    }

    /**
     * 基于访问时间的清理
     */
    public void cleanupByLastAccess(String storagePath, int daysInactive) {
        long cutoffTime = System.currentTimeMillis() - (daysInactive * 86400000L);

        File dir = new File(storagePath);
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));

        if (files != null) {
            for (File file : files) {
                if (file.lastModified() < cutoffTime) {
                    // 归档而不是删除
                    archiveMemory(file);
                    log.info("归档不活跃的记忆文件: {}", file.getName());
                }
            }
        }
    }

    private void archiveMemory(File file) {
        // 移动到归档目录
        File archiveDir = new File(file.getParent(), "archive");
        archiveDir.mkdirs();

        File archivedFile = new File(archiveDir, file.getName());
        file.renameTo(archivedFile);
    }
}
```

## 5. 记忆监控

### 5.1 监控指标

```java
public class MemoryMonitor {

    private final MeterRegistry meterRegistry;

    /**
     * 记录记忆使用情况
     */
    public void recordMemoryUsage(Memory memory, String sessionId) {
        if (memory instanceof InMemoryMemory inMemory) {
            int size = inMemory.size();
            int max = inMemory.getMaxMessages();

            // 记录使用率
            double usage = (double) size / max;
            meterRegistry.gauge("memory.usage.ratio",
                Tags.of("session", sessionId), usage);

            // 记录大小
            meterRegistry.gauge("memory.size",
                Tags.of("session", sessionId), size);
        }
    }

    /**
     * 记录文件大小
     */
    public void recordFileSize(String sessionId, String storagePath) {
        File file = new File(storagePath, "session-" + sessionId + ".json");
        if (file.exists()) {
            long size = file.length();
            meterRegistry.gauge("memory.file.size.bytes",
                Tags.of("session", sessionId), size);
        }
    }
}
```

### 5.2 性能监控

```java
public class MemoryPerformanceMonitor {

    private final Map<String, Long> operationTimings = new ConcurrentHashMap<>();

    /**
     * 监控操作耗时
     */
    public void monitorOperation(String operation, Runnable runnable) {
        long start = System.nanoTime();
        try {
            runnable.run();
        } finally {
            long duration = System.nanoTime() - start;
            operationTimings.merge(operation, duration, (old, val) -> old + val);

            if (duration > 1_000_000) {  // 超过1ms
                log.warn("操作 {} 耗时: {}ms", operation, duration / 1_000_000);
            }
        }
    }

    public Map<String, Long> getOperationTimings() {
        return new HashMap<>(operationTimings);
    }
}
```

## 6. 故障处理

### 6.1 文件损坏恢复

```java
public class MemoryRecovery {

    /**
     * 从损坏的文件中恢复
     */
    public Memory recoverFromCorruptFile(String sessionId, String storagePath) {
        File file = new File(storagePath, "session-" + sessionId + ".json");

        if (!file.exists()) {
            return new LongTermMemory(sessionId, storagePath);
        }

        try {
            // 尝试正常加载
            return new LongTermMemory(sessionId, storagePath);
        } catch (Exception e) {
            log.warn("正常加载失败，尝试恢复: {}", file.getName(), e);

            // 备份损坏的文件
            File backup = new File(file.getParent(), file.getName() + ".corrupt");
            file.renameTo(backup);

            // 尝试恢复部分数据
            return recoverPartialData(file, sessionId, storagePath);
        }
    }

    private Memory recoverPartialData(File file, String sessionId, String storagePath) {
        // 创建新的空记忆
        LongTermMemory memory = new LongTermMemory(sessionId, storagePath);

        try {
            // 尝试读取JSON数组，即使部分损坏
            ObjectMapper mapper = new ObjectMapper();
            try (InputStream in = new FileInputStream(file)) {
                JsonNode root = mapper.readTree(in);
                if (root.isArray()) {
                    for (JsonNode node : root) {
                        try {
                            Msg msg = mapper.treeToValue(node, Msg.class);
                            memory.getMessages().add(msg);
                        } catch (Exception e) {
                            log.warn("跳过损坏的消息", e);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("恢复失败", e);
        }

        log.info("恢复了 {} 条消息", memory.size());
        return memory;
    }
}
```

### 6.2 内存溢出预防

```java
public class MemoryOverflowProtection {

    private final int maxMessages;

    public MemoryOverflowProtection(int maxMessages) {
        this.maxMessages = maxMessages;
    }

    /**
     * 安全地添加消息
     */
    public void safeAdd(Memory memory, Msg message) {
        if (memory.size() >= maxMessages) {
            log.warn("记忆已满，清理旧消息");
            memory.clear();
        }

        memory.add(message);

        // 检查内存使用
        Runtime runtime = Runtime.getRuntime();
        long usedMemory = runtime.totalMemory() - runtime.freeMemory();
        long maxMemory = runtime.maxMemory();

        if (usedMemory > maxMemory * 0.8) {
            log.warn("内存使用超过80%，触发清理");
            System.gc();
        }
    }
}
```

## 7. 实用工具类

### 7.1 记忆分析器

```java
public class MemoryAnalyzer {

    /**
     * 分析记忆内容
     */
    public MemoryAnalysisResult analyze(Memory memory) {
        List<Msg> messages = memory.getAll();

        MemoryAnalysisResult result = new MemoryAnalysisResult();
        result.setTotalMessages(messages.size());

        // 统计各角色消息数
        Map<String, Long> roleCounts = messages.stream()
            .collect(Collectors.groupingBy(Msg::getRole, Collectors.counting()));
        result.setRoleCounts(roleCounts);

        // 计算平均消息长度
        double avgLength = messages.stream()
            .mapToInt(msg -> msg.getContent().length())
            .average()
            .orElse(0);
        result.setAverageMessageLength(avgLength);

        // 估算token数
        int totalTokens = messages.stream()
            .mapToInt(msg -> estimateTokens(msg.getContent()))
            .sum();
        result.setEstimatedTokens(totalTokens);

        return result;
    }

    public static class MemoryAnalysisResult {
        private int totalMessages;
        private Map<String, Long> roleCounts;
        private double averageMessageLength;
        private int estimatedTokens;

        // getters and setters
    }

    private int estimateTokens(String text) {
        return (int) (text.length() / 2.5);
    }
}
```

### 7.2 记忆转换器

```java
public class MemoryConverter {

    /**
     * 将记忆导出为文本
     */
    public String exportToText(Memory memory) {
        StringBuilder sb = new StringBuilder();

        for (Msg msg : memory.getAll()) {
            sb.append(String.format("[%s] %s: %s\n",
                msg.getName(),
                msg.getRole(),
                msg.getContent()
            ));
        }

        return sb.toString();
    }

    /**
     * 将记忆导出为Markdown
     */
    public String exportToMarkdown(Memory memory) {
        StringBuilder sb = new StringBuilder();
        sb.append("# 对话历史\n\n");

        for (Msg msg : memory.getAll()) {
            String role = msg.getRole();
            String marker = switch (role) {
                case "user" -> "👤 **用户**";
                case "assistant" -> "🤖 **助手**";
                case "system" -> "⚙️ **系统**";
                default -> role;
            };

            sb.append(String.format("## %s\n\n%s\n\n", marker, msg.getContent()));
        }

        return sb.toString();
    }

    /**
     * 从文本导入记忆
     */
    public Memory importFromText(String text, Memory memory) {
        String[] lines = text.split("\n");

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;

            Msg msg = parseLineToMessage(line);
            if (msg != null) {
                memory.add(msg);
            }
        }

        return memory;
    }

    private Msg parseLineToMessage(String line) {
        // 简单的解析逻辑
        if (line.startsWith("[用户]")) {
            Msg msg = new Msg();
            msg.setRole("user");
            msg.setName("User");
            msg.setContent(line.substring(4).trim());
            return msg;
        }
        // 其他格式的解析...
        return null;
    }
}
```

## 8. 常见问题

### Q1: 如何选择合适的记忆容量？

**A**: 根据对话特点：
- 短对话（1-5轮）：20-50条
- 标准对话（5-20轮）：50-100条
- 长对话（20-50轮）：100-200条
- 专业场景：200-500条

### Q2: LongTermMemory会影响性能吗？

**A**: 会有一定影响，因为每次add()都会写文件。建议：
- 使用批量保存
- 考虑异步保存
- 监控文件I/O性能

### Q3: 如何迁移记忆数据？

**A**: 可以实现导入导出功能：
```java
// 导出
String json = exportMemoryToJson(memory);

// 导入
Memory newMemory = importMemoryFromJson(json);
```

### Q4: 记忆文件可以共享吗？

**A**: 不建议。每个会话应该有独立的记忆文件。如果需要共享数据，应该使用数据库或其他共享存储。

---

## 总结

有效的记忆管理是构建高质量Agent的关键：
1. 选择合适的记忆类型
2. 设置合理的容量
3. 实现定期清理
4. 监控性能和容量
5. 做好故障恢复
