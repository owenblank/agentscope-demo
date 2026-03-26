package com.paic.pafa.agentscope.memory.compressor;

import io.agentscope.core.message.Msg;
import io.agentscope.core.memory.Memory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 记忆压缩器接口
 *
 * <p>提供记忆压缩和优化的核心能力，支持多种压缩策略。</p>
 *
 * <p>主要功能：</p>
 * <ul>
 *   <li>Token限制压缩：根据token数量限制压缩记忆</li>
 *   <li>滑动窗口压缩：保留最近N条消息</li>
 *   <li>重要性评分压缩：基于重要性保留消息</li>
 *   <li>自定义策略压缩：支持自定义压缩逻辑</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public interface MemoryCompressor {

    /**
     * 压缩记忆
     *
     * @param memory 原始记忆
     * @return 压缩后的消息列表
     */
    List<Msg> compress(Memory memory);

    /**
     * 压缩消息列表
     *
     * @param messages 原始消息列表
     * @return 压缩后的消息列表
     */
    List<Msg> compressMessages(List<Msg> messages);

    /**
     * 基于token限制压缩
     *
     * @param messages 原始消息列表
     * @param maxTokens 最大token数
     * @return 压缩后的消息列表
     */
    List<Msg> compressByTokens(List<Msg> messages, int maxTokens);

    /**
     * 基于滑动窗口压缩
     *
     * @param messages 原始消息列表
     * @param windowSize 窗口大小（保留最近的消息数）
     * @return 压缩后的消息列表
     */
    List<Msg> compressByWindow(List<Msg> messages, int windowSize);

    /**
     * 基于重要性评分压缩
     *
     * @param messages 原始消息列表
     * @param keepCount 保留的消息数量
     * @param importanceScorer 重要性评分器
     * @return 压缩后的消息列表
     */
    List<Msg> compressByImportance(List<Msg> messages, int keepCount,
                                   ImportanceScorer importanceScorer);

    /**
     * 基于自定义策略压缩
     *
     * @param messages 原始消息列表
     * @param filter 过滤条件
     * @return 压缩后的消息列表
     */
    List<Msg> compressByFilter(List<Msg> messages, Predicate<Msg> filter);

    /**
     * 智能压缩（综合多种策略）
     *
     * <p>结合token限制、滑动窗口和重要性评分的智能压缩。</p>
     *
     * @param messages 原始消息列表
     * @param maxTokens 最大token数
     * @param minWindowSize 最小窗口大小（保留最近的消息数）
     * @return 压缩后的消息列表
     */
    List<Msg> compressSmart(List<Msg> messages, int maxTokens, int minWindowSize);

    /**
     * 估算消息的token数量
     *
     * @param message 消息
     * @return 估算的token数量
     */
    default int estimateTokens(Msg message) {
        if (message == null || message.getTextContent() == null) {
            return 0;
        }
        // 简单估算：中文约1字符=1token，英文约4字符=1token
        String text = message.getTextContent();
        int chineseChars = text.replaceAll("[^\\u4e00-\\u9fa5]", "").length();
        int otherChars = text.length() - chineseChars;
        return chineseChars + (otherChars / 4);
    }

    /**
     * 估算消息列表的总token数量
     *
     * @param messages 消息列表
     * @return 总token数量
     */
    default int estimateTotalTokens(List<Msg> messages) {
        return messages.stream()
                .mapToInt(this::estimateTokens)
                .sum();
    }

    /**
     * 重要性评分器接口
     */
    @FunctionalInterface
    interface ImportanceScorer {
        /**
         * 为消息评分
         *
         * @param message 消息
         * @return 重要性分数（分数越高越重要）
         */
        double score(Msg message);
    }
}
