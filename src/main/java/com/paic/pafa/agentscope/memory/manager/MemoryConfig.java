package com.paic.pafa.agentscope.memory.manager;

import com.paic.pafa.agentscope.memory.compressor.DefaultMemoryCompressor;
import com.paic.pafa.agentscope.memory.compressor.MemoryCompressor;
import com.paic.pafa.agentscope.memory.retriever.DefaultMemoryRetriever;
import com.paic.pafa.agentscope.memory.retriever.MemoryRetriever;

import java.util.List;

/**
 * 记忆配置类
 *
 * <p>配置记忆管理的各种参数和策略。</p>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class MemoryConfig {
    // 默认配置值
    private static final int DEFAULT_MAX_TOKENS = 4000;
    private static final int DEFAULT_MAX_MESSAGES = 100;
    private static final int DEFAULT_WINDOW_SIZE = 50;
    private static final int DEFAULT_MIN_WINDOW_SIZE = 10;
    private static final int DEFAULT_KEEP_COUNT = 30;
    private static final int DEFAULT_MESSAGE_TTL_HOURS = 0; // 0表示不自动删除
    private static final CompressionStrategy DEFAULT_COMPRESSION_STRATEGY =
            CompressionStrategy.SMART;

    // 配置参数
    private final int maxTokens;
    private final int maxMessages;
    private final int windowSize;
    private final int minWindowSize;
    private final int keepCount;
    private final int messageTTLHours;
    private final CompressionStrategy compressionStrategy;
    private final MemoryCompressor compressor;
    private final MemoryRetriever retriever;
    private final MemoryCompressor.ImportanceScorer importanceScorer;

    /**
     * 默认配置
     */
    public MemoryConfig() {
        this(
                DEFAULT_MAX_TOKENS,
                DEFAULT_MAX_MESSAGES,
                DEFAULT_WINDOW_SIZE,
                DEFAULT_MIN_WINDOW_SIZE,
                DEFAULT_KEEP_COUNT,
                DEFAULT_MESSAGE_TTL_HOURS,
                DEFAULT_COMPRESSION_STRATEGY,
                null,
                null,
                null
        );
    }

    /**
     * 自定义配置
     *
     * @param maxTokens 最大token数
     * @param maxMessages 最大消息数
     * @param windowSize 窗口大小
     * @param minWindowSize 最小窗口大小
     * @param keepCount 保留消息数
     * @param messageTTLHours 消息有效期（小时）
     * @param compressionStrategy 压缩策略
     * @param compressor 压缩器（null则使用默认）
     * @param retriever 检索器（null则使用默认）
     * @param importanceScorer 重要性评分器（null则使用默认）
     */
    public MemoryConfig(
            int maxTokens,
            int maxMessages,
            int windowSize,
            int minWindowSize,
            int keepCount,
            int messageTTLHours,
            CompressionStrategy compressionStrategy,
            MemoryCompressor compressor,
            MemoryRetriever retriever,
            MemoryCompressor.ImportanceScorer importanceScorer) {
        this.maxTokens = maxTokens > 0 ? maxTokens : DEFAULT_MAX_TOKENS;
        this.maxMessages = maxMessages > 0 ? maxMessages : DEFAULT_MAX_MESSAGES;
        this.windowSize = windowSize > 0 ? windowSize : DEFAULT_WINDOW_SIZE;
        this.minWindowSize = minWindowSize > 0 ? minWindowSize : DEFAULT_MIN_WINDOW_SIZE;
        this.keepCount = keepCount > 0 ? keepCount : DEFAULT_KEEP_COUNT;
        this.messageTTLHours = messageTTLHours >= 0 ? messageTTLHours : DEFAULT_MESSAGE_TTL_HOURS;
        this.compressionStrategy = compressionStrategy != null ?
                compressionStrategy : DEFAULT_COMPRESSION_STRATEGY;
        this.compressor = compressor != null ? compressor : new DefaultMemoryCompressor(
                this.maxTokens, this.windowSize);
        this.retriever = retriever != null ? retriever : new DefaultMemoryRetriever();
        this.importanceScorer = importanceScorer != null ? importanceScorer :
                DefaultMemoryCompressor.createDefaultImportanceScorer(List.of("重要", "关键", "核心"));
    }

    /**
     * 创建Builder
     */
    public static Builder builder() {
        return new Builder();
    }

    // Getters
    public int getMaxTokens() {
        return maxTokens;
    }

    public int getMaxMessages() {
        return maxMessages;
    }

    public int getWindowSize() {
        return windowSize;
    }

    public int getMinWindowSize() {
        return minWindowSize;
    }

    public int getKeepCount() {
        return keepCount;
    }

    public int getMessageTTLHours() {
        return messageTTLHours;
    }

    public CompressionStrategy getCompressionStrategy() {
        return compressionStrategy;
    }

    public MemoryCompressor getCompressor() {
        return compressor;
    }

    public MemoryRetriever getRetriever() {
        return retriever;
    }

    public MemoryCompressor.ImportanceScorer getImportanceScorer() {
        return importanceScorer;
    }

    @Override
    public String toString() {
        return "MemoryConfig{" +
                "maxTokens=" + maxTokens +
                ", maxMessages=" + maxMessages +
                ", windowSize=" + windowSize +
                ", minWindowSize=" + minWindowSize +
                ", keepCount=" + keepCount +
                ", messageTTLHours=" + messageTTLHours +
                ", compressionStrategy=" + compressionStrategy +
                '}';
    }

    /**
     * 压缩策略枚举
     */
    public enum CompressionStrategy {
        /**
         * 智能压缩（综合多种策略）
         */
        SMART,

        /**
         * 基于token数量压缩
         */
        TOKEN,

        /**
         * 基于滑动窗口压缩
         */
        WINDOW,

        /**
         * 基于重要性评分压缩
         */
        IMPORTANCE
    }

    /**
     * Builder类
     */
    public static class Builder {
        private int maxTokens = DEFAULT_MAX_TOKENS;
        private int maxMessages = DEFAULT_MAX_MESSAGES;
        private int windowSize = DEFAULT_WINDOW_SIZE;
        private int minWindowSize = DEFAULT_MIN_WINDOW_SIZE;
        private int keepCount = DEFAULT_KEEP_COUNT;
        private int messageTTLHours = DEFAULT_MESSAGE_TTL_HOURS;
        private CompressionStrategy compressionStrategy = DEFAULT_COMPRESSION_STRATEGY;
        private MemoryCompressor compressor;
        private MemoryRetriever retriever;
        private MemoryCompressor.ImportanceScorer importanceScorer;

        public Builder maxTokens(int maxTokens) {
            this.maxTokens = maxTokens;
            return this;
        }

        public Builder maxMessages(int maxMessages) {
            this.maxMessages = maxMessages;
            return this;
        }

        public Builder windowSize(int windowSize) {
            this.windowSize = windowSize;
            return this;
        }

        public Builder minWindowSize(int minWindowSize) {
            this.minWindowSize = minWindowSize;
            return this;
        }

        public Builder keepCount(int keepCount) {
            this.keepCount = keepCount;
            return this;
        }

        public Builder messageTTLHours(int messageTTLHours) {
            this.messageTTLHours = messageTTLHours;
            return this;
        }

        public Builder compressionStrategy(CompressionStrategy compressionStrategy) {
            this.compressionStrategy = compressionStrategy;
            return this;
        }

        public Builder compressor(MemoryCompressor compressor) {
            this.compressor = compressor;
            return this;
        }

        public Builder retriever(MemoryRetriever retriever) {
            this.retriever = retriever;
            return this;
        }

        public Builder importanceScorer(MemoryCompressor.ImportanceScorer importanceScorer) {
            this.importanceScorer = importanceScorer;
            return this;
        }

        /**
         * 构建客服Agent的配置
         */
        public Builder forCustomerService() {
            this.maxTokens(2000);
            this.maxMessages(50);
            this.windowSize(30);
            this.minWindowSize(10);
            this.compressionStrategy(CompressionStrategy.WINDOW);
            return this;
        }

        /**
         * 构建学习伴侣Agent的配置
         */
        public Builder forStudyPartner() {
            this.maxTokens(6000);
            this.maxMessages(200);
            this.windowSize(100);
            this.minWindowSize(20);
            this.compressionStrategy(CompressionStrategy.SMART);
            return this;
        }

        public MemoryConfig build() {
            return new MemoryConfig(
                    maxTokens,
                    maxMessages,
                    windowSize,
                    minWindowSize,
                    keepCount,
                    messageTTLHours,
                    compressionStrategy,
                    compressor,
                    retriever,
                    importanceScorer
            );
        }
    }
}
