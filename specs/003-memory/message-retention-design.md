# 消息保留设计

## 文档信息
- **文档编号**: SDD-003-RETENTION
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

### 1.1 背景
随着对话的进行，记忆中的消息会不断累积，需要设计合理的消息保留策略，平衡上下文完整性和资源使用效率。

### 1.2 目标
- 控制记忆容量
- 保留关键信息
- 优化Token使用
- 提升响应速度

### 1.3 范围
- 消息保留策略
- 消息清理机制
- 消息压缩方案
- 存储优化策略

## 2. 保留策略

### 2.1 数量窗口策略

**描述**: 限制保留消息的最大数量

**实现**:
```java
public class InMemoryMemory implements Memory {
    private final int maxSize;

    @Override
    public void add(Msg message) {
        messages.add(message);

        // 超过最大容量时移除最旧的消息
        if (messages.size() > maxSize) {
            messages.remove(0);
        }
    }
}
```

**配置**:
```yaml
agentscope:
  memory:
    max-messages: 100  # 保留最近100条消息
```

**适用场景**:
- 对话长度不可预测
- 需要控制Token使用
- 短期对话场景

### 2.2 时间窗口策略

**描述**: 保留特定时间范围内的消息

**实现**:
```java
public class TimeBasedMemory implements Memory {
    private final Duration retentionPeriod;

    @Override
    public void add(Msg message) {
        messages.add(message);
        cleanupOldMessages();
    }

    private void cleanupOldMessages() {
        LocalDateTime cutoff = LocalDateTime.now().minus(retentionPeriod);
        messages.removeIf(msg ->
            msg.getTimestamp().isBefore(cutoff)
        );
    }
}
```

**配置**:
```yaml
agentscope:
  memory:
    retention-period: 24h  # 保留24小时内的消息
```

**适用场景**:
- 需要时效性
- 长期运行场景
- 自动清理需求

### 2.3 混合策略

**描述**: 结合数量和时间窗口

**实现**:
```java
public class HybridMemory implements Memory {
    private final int maxSize;
    private final Duration retentionPeriod;

    @Override
    public void add(Msg message) {
        messages.add(message);

        // 同时应用数量和时间限制
        if (messages.size() > maxSize) {
            cleanupByCount();
        }

        cleanupByTime();
    }
}
```

**配置**:
```yaml
agentscope:
  memory:
    max-messages: 100
    retention-period: 24h
```

**适用场景**:
- 需要双重保障
- 生产环境推荐
- 灵活保留策略

### 2.4 重要性权重策略

**描述**: 根据消息重要性决定保留

**实现**:
```java
public class WeightedMemory implements Memory {
    @Override
    public void add(Msg message) {
        int weight = calculateWeight(message);
        message.setWeight(weight);

        messages.add(message);

        // 当容量不足时，优先删除低权重消息
        if (messages.size() > maxSize) {
            messages.sort(Comparator.comparingInt(Msg::getWeight));
            while (messages.size() > maxSize) {
                messages.remove(0);
            }
        }
    }

    private int calculateWeight(Msg message) {
        // 系统消息权重最高
        if ("system".equals(message.getRole())) {
            return 100;
        }

        // 用户消息权重次之
        if ("user".equals(message.getRole())) {
            return 50;
        }

        // 工具调用消息权重较低
        if ("function".equals(message.getRole())) {
            return 10;
        }

        return 30;  // assistant消息默认权重
    }
}
```

**权重规则**:
- 系统消息: 100（永久保留）
- 用户消息: 50（优先保留）
- 助手消息: 30（正常保留）
- 工具消息: 10（可丢弃）

**适用场景**:
- 需要智能保留
- 有限存储空间
- 关键信息保护

## 3. 清理机制

### 3.1 自动清理

#### 定时清理
```java
@Component
public class MemoryCleanupScheduler {

    @Scheduled(cron = "0 0 * * * ?")  // 每小时执行
    public void cleanupOldMemories() {
        // 清理24小时前的消息
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);

        for (Memory memory : activeMemories) {
            if (memory instanceof TimeBasedMemory) {
                ((TimeBasedMemory) memory).cleanup(cutoff);
            }
        }
    }
}
```

#### 触发清理
```java
@Override
public void add(Msg message) {
    messages.add(message);

    // 添加消息时触发清理
    if (shouldCleanup()) {
        cleanup();
    }
}

private boolean shouldCleanup() {
    // 超过容量的80%时触发清理
    return messages.size() > maxSize * 0.8;
}
```

### 3.2 手动清理

#### API接口
```java
// 清空所有消息
memory.clear();

// 清理特定时间段
memory.cleanupBefore(LocalDateTime cutoff);

// 清理特定数量
memory.removeOldest(n);
```

#### 管理接口
```java
@RestController
@RequestMapping("/api/memory")
public class MemoryController {

    @DeleteMapping("/{sessionId}")
    public void clearMemory(@PathVariable String sessionId) {
        Memory memory = memoryManager.getMemory(sessionId);
        memory.clear();
    }

    @PostMapping("/{sessionId}/cleanup")
    public void cleanupMemory(
        @PathVariable String sessionId,
        @RequestParam int keepCount
    ) {
        Memory memory = memoryManager.getMemory(sessionId);
        memory.retainRecent(keepCount);
    }
}
```

## 4. 压缩策略

### 4.1 消息摘要

**描述**: 将多条消息合并为摘要

**实现**:
```java
public class MessageCompressor {

    public List<Msg> compress(List<Msg> messages) {
        if (messages.size() <= THRESHOLD) {
            return messages;
        }

        List<Msg> compressed = new ArrayList<>();

        // 保留最近的N条消息
        int recentCount = Math.min(20, messages.size());
        compressed.addAll(messages.subList(
            messages.size() - recentCount,
            messages.size()
        ));

        // 旧消息生成摘要
        if (messages.size() > recentCount) {
            List<Msg> oldMessages = messages.subList(
                0,
                messages.size() - recentCount
            );

            Msg summary = generateSummary(oldMessages);
            compressed.add(0, summary);
        }

        return compressed;
    }

    private Msg generateSummary(List<Msg> messages) {
        // 提取关键信息
        StringBuilder summary = new StringBuilder();
        summary.append("以下是之前对话的摘要：\n");

        // 统计用户意图
        Map<String, Long> intents = messages.stream()
            .filter(msg -> "user".equals(msg.getRole()))
            .map(Msg::getContent)
            .collect(Collectors.groupingBy(
                content -> extractIntent(content),
                Collectors.counting()
            ));

        summary.append("主要讨论了：");
        intents.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .limit(5)
            .forEach(entry ->
                summary.append(entry.getKey()).append("(").append(entry.getValue()).append("次)、")
            );

        Msg summaryMsg = new Msg();
        summaryMsg.setRole("system");
        summaryMsg.setContent(summary.toString());
        return summaryMsg;
    }
}
```

### 4.2 Token优化

**描述**: 减少Token使用

**策略**:
1. **删除工具调用**: 工具调用和结果可以删除
2. **合并重复内容**: 相似内容合并
3. **缩短长消息**: 截断过长的消息

**实现**:
```java
public class TokenOptimizer {

    public List<Msg> optimize(List<Msg> messages) {
        List<Msg> optimized = new ArrayList<>();

        for (Msg message : messages) {
            // 跳过工具调用消息
            if ("function".equals(message.getRole())) {
                continue;
            }

            // 截断过长消息
            if (message.getContent().length() > 500) {
                Msg truncated = new Msg();
                truncated.setRole(message.getRole());
                truncated.setContent(
                    message.getContent().substring(0, 500) + "..."
                );
                optimized.add(truncated);
            } else {
                optimized.add(message);
            }
        }

        return optimized;
    }
}
```

## 5. 存储优化

### 5.1 分片存储

**描述**: 将长对话分片存储

**实现**:
```java
public class ShardedMemory implements Memory {
    private final int shardSize;
    private final List<List<Msg>> shards;

    @Override
    public void add(Msg message) {
        if (shards.isEmpty() ||
            shards.get(shards.size() - 1).size() >= shardSize) {
            shards.add(new ArrayList<>());
        }

        shards.get(shards.size() - 1).add(message);
    }

    @Override
    public List<Msg> getRecent(int n) {
        List<Msg> result = new ArrayList<>();
        int remaining = n;

        // 从最新的分片开始获取
        for (int i = shards.size() - 1; i >= 0 && remaining > 0; i--) {
            List<Msg> shard = shards.get(i);
            int take = Math.min(remaining, shard.size());
            result.addAll(0, shard.subList(shard.size() - take, shard.size()));
            remaining -= take;
        }

        return result;
    }
}
```

### 5.2 归档存储

**描述**: 将旧消息归档到长期存储

**实现**:
```java
public class ArchivableMemory implements Memory {
    private final Memory activeMemory;
    private final Memory archiveMemory;

    @Override
    public void add(Msg message) {
        activeMemory.add(message);

        // 当活跃记忆满时，归档旧消息
        if (activeMemory.size() > MAX_ACTIVE_SIZE) {
            archiveOldMessages();
        }
    }

    private void archiveOldMessages() {
        List<Msg> oldMessages = activeMemory.getMessagesBefore(cutoff);
        for (Msg msg : oldMessages) {
            archiveMemory.add(msg);
        }
    }
}
```

## 6. 监控和告警

### 6.1 监控指标

```java
@Component
public class MemoryMonitor {

    private final MeterRegistry meterRegistry;

    public void recordMemoryStats(Memory memory) {
        // 记录消息数量
        gauge("memory.size", memory.size());

        // 记录Token使用
        int tokens = calculateTokens(memory);
        gauge("memory.tokens", tokens);

        // 记录清理次数
        counter("memory.cleanup.count").increment();
    }
}
```

### 6.2 告警规则

```yaml
agentscope:
  memory:
    alerts:
      # 消息数量告警
      max-size: 1000
      max-size-warn: 800

      # Token使用告警
      max-tokens: 10000
      max-tokens-warn: 8000

      # 清理频率告警
      cleanup-interval: 1h
      cleanup-freq-warn: 30min
```

## 7. 最佳实践

### 7.1 选择合适的策略

**短期对话**:
- 使用InMemoryMemory
- 数量窗口：50-100条
- 无需持久化

**长期对话**:
- 使用LongTermMemory
- 混合策略：数量100条 + 时间24小时
- 启用压缩

**高并发**:
- 使用LongTermMemory
- 读写锁优化
- 异步持久化

### 7.2 配置建议

```yaml
agentscope:
  memory:
    # 基本配置
    type: long-term
    max-messages: 100

    # 持久化配置
    storage-path: ./data/memory
    auto-save: true

    # 清理配置
    cleanup:
      enabled: true
      interval: 1h
      retain-newest: 50

    # 压缩配置
    compression:
      enabled: true
      threshold: 150
      keep-recent: 20
```

## 8. 参考资料

- [spec.md](./spec.md) - 功能规格
- [plan.md](./plan.md) - 实施计划
- [README.md](./README.md) - 总体设计

---

**本文档详细说明了消息保留的各种策略和实现方案，帮助选择最适合的记忆管理方案。**
