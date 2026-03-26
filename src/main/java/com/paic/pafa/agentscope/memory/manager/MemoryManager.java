package com.paic.pafa.agentscope.memory.manager;

import com.paic.pafa.agentscope.memory.compressor.MemoryCompressor;
import com.paic.pafa.agentscope.memory.retriever.MemoryRetriever;
import io.agentscope.core.message.Msg;
import io.agentscope.core.memory.Memory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * 记忆管理器
 *
 * <p>整合记忆压缩、检索和更新功能，提供统一的记忆管理接口。</p>
 *
 * <p>主要功能：</p>
 * <ul>
 *   <li>记忆压缩：自动压缩过长的记忆，控制token数量</li>
 *   <li>记忆检索：支持多种检索策略</li>
 *   <li>记忆更新：智能更新记忆内容</li>
 *   <li>记忆监控：监控记忆使用情况</li>
 *   <li>记忆维护：定期维护记忆质量</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class MemoryManager {
    private static final Logger log = LoggerFactory.getLogger(MemoryManager.class);

    private final MemoryCompressor compressor;
    private final MemoryRetriever retriever;
    private final MemoryConfig config;

    /**
     * 构造函数（使用默认配置）
     */
    public MemoryManager() {
        this(new MemoryConfig());
    }

    /**
     * 构造函数
     *
     * @param config 记忆配置
     */
    public MemoryManager(MemoryConfig config) {
        this.config = config;
        this.compressor = config.getCompressor();
        this.retriever = config.getRetriever();
        log.info("记忆管理器初始化完成: {}", config);
    }

    /**
     * 添加消息到记忆（带自动压缩）
     *
     * @param memory 记忆组件
     * @param message 消息
     */
    public void addMessage(Memory memory, Msg message) {
        if (memory == null || message == null) {
            log.warn("尝试添加null消息或memory");
            return;
        }

        // 如果消息没有时间戳，创建一个带时间戳的新消息
        Msg messageToAdd = message;
        if (message.getMetadata() == null || !message.getMetadata().containsKey("timestamp")) {
            // 创建新的消息，添加时间戳
            Map<String, Object> metadata = new HashMap<>();
            if (message.getMetadata() != null) {
                metadata.putAll(message.getMetadata());
            }
            metadata.put("timestamp", Instant.now().toString());

            messageToAdd = Msg.builder()
                    .id(message.getId())
                    .name(message.getName())
                    .role(message.getRole())
                    .content(message.getContent())
                    .metadata(metadata)
                    .timestamp(message.getTimestamp())
                    .build();
        }

        memory.addMessage(messageToAdd);

        // 检查是否需要压缩
        if (shouldCompress(memory)) {
            compressMemory(memory);
        }
    }

    /**
     * 批量添加消息
     *
     * @param memory 记忆组件
     * @param messages 消息列表
     */
    public void addMessages(Memory memory, List<Msg> messages) {
        if (memory == null || messages == null || messages.isEmpty()) {
            return;
        }

        for (Msg message : messages) {
            addMessage(memory, message);
        }
    }

    /**
     * 检查是否需要压缩
     *
     * @param memory 记忆组件
     * @return 是否需要压缩
     */
    private boolean shouldCompress(Memory memory) {
        List<Msg> messages = memory.getMessages();

        // 检查消息数量
        if (messages.size() > config.getMaxMessages()) {
            log.debug("消息数量超过限制: {} > {}", messages.size(), config.getMaxMessages());
            return true;
        }

        // 检查token数量
        int totalTokens = compressor.estimateTotalTokens(messages);
        if (totalTokens > config.getMaxTokens()) {
            log.debug("Token数量超过限制: {} > {}", totalTokens, config.getMaxTokens());
            return true;
        }

        return false;
    }

    /**
     * 压缩记忆
     *
     * @param memory 记忆组件
     */
    public void compressMemory(Memory memory) {
        if (memory == null) {
            return;
        }

        List<Msg> originalMessages = memory.getMessages();
        List<Msg> compressedMessages;

        // 根据配置选择压缩策略
        switch (config.getCompressionStrategy()) {
            case SMART:
                compressedMessages = compressor.compressSmart(
                        originalMessages,
                        config.getMaxTokens(),
                        config.getMinWindowSize()
                );
                break;
            case TOKEN:
                compressedMessages = compressor.compressByTokens(
                        originalMessages,
                        config.getMaxTokens()
                );
                break;
            case WINDOW:
                compressedMessages = compressor.compressByWindow(
                        originalMessages,
                        config.getWindowSize()
                );
                break;
            case IMPORTANCE:
                compressedMessages = compressor.compressByImportance(
                        originalMessages,
                        config.getKeepCount(),
                        config.getImportanceScorer()
                );
                break;
            default:
                compressedMessages = compressor.compressMessages(originalMessages);
        }

        // 更新记忆
        if (compressedMessages.size() < originalMessages.size()) {
            memory.clear();
            for (Msg msg : compressedMessages) {
                memory.addMessage(msg);
            }

            log.info("记忆压缩完成: {}条 -> {}条消息, tokens: {} -> {}",
                    originalMessages.size(),
                    compressedMessages.size(),
                    compressor.estimateTotalTokens(originalMessages),
                    compressor.estimateTotalTokens(compressedMessages)
            );
        }
    }

    /**
     * 检索记忆
     *
     * @param memory 记忆组件
     * @param query 查询条件
     * @return 检索结果
     */
    public List<Msg> retrieve(Memory memory, String query) {
        if (memory == null || query == null || query.trim().isEmpty()) {
            return List.of();
        }

        return retriever.retrieve(memory, query);
    }

    /**
     * 关键词检索
     *
     * @param memory 记忆组件
     * @param keyword 关键词
     * @return 检索结果
     */
    public List<Msg> retrieveByKeyword(Memory memory, String keyword) {
        if (memory == null || keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }

        return retriever.retrieveByKeyword(memory, keyword);
    }

    /**
     * 时间范围检索
     *
     * @param memory 记忆组件
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 检索结果
     */
    public List<Msg> retrieveByTimeRange(Memory memory, Instant startTime, Instant endTime) {
        if (memory == null || startTime == null || endTime == null) {
            return List.of();
        }

        return retriever.retrieveByTimeRange(memory, startTime, endTime);
    }

    /**
     * 最近消息检索
     *
     * @param memory 记忆组件
     * @param count 消息数量
     * @return 检索结果
     */
    public List<Msg> retrieveRecent(Memory memory, int count) {
        if (memory == null || count <= 0) {
            return List.of();
        }

        return retriever.retrieveRecent(memory, count);
    }

    /**
     * 相似度检索
     *
     * @param memory 记忆组件
     * @param query 查询文本
     * @param topK 返回topK条
     * @return 检索结果
     */
    public List<Msg> retrieveBySimilarity(Memory memory, String query, int topK) {
        if (memory == null || query == null || query.trim().isEmpty() || topK <= 0) {
            return List.of();
        }

        return retriever.retrieveBySimilarity(memory, query, topK);
    }

    /**
     * 自定义条件检索
     *
     * @param memory 记忆组件
     * @param condition 过滤条件
     * @return 检索结果
     */
    public List<Msg> retrieveByCondition(Memory memory, Predicate<Msg> condition) {
        if (memory == null || condition == null) {
            return List.of();
        }

        return retriever.retrieveByCondition(memory, condition);
    }

    /**
     * 更新记忆中的消息
     *
     * @param memory 记忆组件
     * @param index 消息索引
     * @param updatedMessage 更新后的消息
     */
    public void updateMessage(Memory memory, int index, Msg updatedMessage) {
        if (memory == null || updatedMessage == null) {
            return;
        }

        List<Msg> messages = memory.getMessages();
        if (index < 0 || index >= messages.size()) {
            log.warn("无效的消息索引: {}", index);
            return;
        }

        // 删除旧消息，添加新消息
        memory.deleteMessage(index);
        memory.addMessage(updatedMessage);

        log.debug("更新消息[{}]", index);
    }

    /**
     * 删除符合条件的消息
     *
     * @param memory 记忆组件
     * @param condition 删除条件
     * @return 删除的消息数量
     */
    public int deleteByCondition(Memory memory, Predicate<Msg> condition) {
        if (memory == null || condition == null) {
            return 0;
        }

        List<Msg> messages = memory.getMessages();
        int deletedCount = 0;

        // 从后往前删除，避免索引问题
        for (int i = messages.size() - 1; i >= 0; i--) {
            if (condition.test(messages.get(i))) {
                memory.deleteMessage(i);
                deletedCount++;
            }
        }

        log.info("删除了{}条消息", deletedCount);
        return deletedCount;
    }

    /**
     * 获取记忆统计信息
     *
     * @param memory 记忆组件
     * @return 统计信息
     */
    public MemoryStats getStats(Memory memory) {
        if (memory == null) {
            return new MemoryStats(0, 0, memory.getClass().getSimpleName());
        }

        List<Msg> messages = memory.getMessages();
        int messageCount = messages.size();
        int totalTokens = compressor.estimateTotalTokens(messages);
        String memoryType = memory.getClass().getSimpleName();

        return new MemoryStats(messageCount, totalTokens, memoryType);
    }

    /**
     * 维护记忆（定期清理和优化）
     *
     * @param memory 记忆组件
     */
    public void maintain(Memory memory) {
        if (memory == null) {
            return;
        }

        log.debug("开始维护记忆...");

        // 1. 压缩过长的记忆
        if (shouldCompress(memory)) {
            compressMemory(memory);
        }

        // 2. 删除过期的消息（如果有时间限制）
        if (config.getMessageTTLHours() > 0) {
            Instant expireTime = Instant.now().minusSeconds(config.getMessageTTLHours() * 3600L);
            int deleted = deleteByCondition(memory, msg -> {
                Instant msgTime = extractTime(msg);
                return msgTime.isBefore(expireTime);
            });
            if (deleted > 0) {
                log.info("删除了{}条过期消息", deleted);
            }
        }

        log.debug("记忆维护完成");
    }

    /**
     * 提取消息时间戳
     */
    private Instant extractTime(Msg msg) {
        try {
            if (msg.getMetadata() != null) {
                Object timeObj = msg.getMetadata().get("timestamp");
                if (timeObj instanceof Instant) {
                    return (Instant) timeObj;
                } else if (timeObj instanceof Long) {
                    return Instant.ofEpochMilli((Long) timeObj);
                } else if (timeObj instanceof String) {
                    return Instant.parse((String) timeObj);
                }
            }
        } catch (Exception e) {
            log.debug("提取消息时间失败: {}", e.getMessage());
        }
        return Instant.now();
    }

    /**
     * 获取压缩器
     *
     * @return 压缩器
     */
    public MemoryCompressor getCompressor() {
        return compressor;
    }

    /**
     * 获取检索器
     *
     * @return 检索器
     */
    public MemoryRetriever getRetriever() {
        return retriever;
    }

    /**
     * 获取配置
     *
     * @return 配置
     */
    public MemoryConfig getConfig() {
        return config;
    }

    /**
     * 记忆统计信息
     */
    public static class MemoryStats {
        private final int messageCount;
        private final int totalTokens;
        private final String memoryType;

        public MemoryStats(int messageCount, int totalTokens, String memoryType) {
            this.messageCount = messageCount;
            this.totalTokens = totalTokens;
            this.memoryType = memoryType;
        }

        public int getMessageCount() {
            return messageCount;
        }

        public int getTotalTokens() {
            return totalTokens;
        }

        public String getMemoryType() {
            return memoryType;
        }

        @Override
        public String toString() {
            return String.format("MemoryStats{messageCount=%d, totalTokens=%d, memoryType='%s'}",
                    messageCount, totalTokens, memoryType);
        }
    }
}
