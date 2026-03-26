package com.paic.pafa.agentscope.memory.compressor;

import io.agentscope.core.message.Msg;
import io.agentscope.core.memory.Memory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * 默认记忆压缩器实现
 *
 * <p>提供多种记忆压缩策略的实现。</p>
 *
 * <p>支持的压缩策略：</p>
 * <ul>
 *   <li>Token限制压缩：根据token数量限制压缩记忆</li>
 *   <li>滑动窗口压缩：保留最近N条消息</li>
 *   <li>重要性评分压缩：基于重要性保留消息</li>
 *   <li>时间衰减压缩：基于时间衰减保留消息</li>
 *   <li>自定义策略压缩：支持自定义压缩逻辑</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class DefaultMemoryCompressor implements MemoryCompressor {
    private static final Logger log = LoggerFactory.getLogger(DefaultMemoryCompressor.class);

    private final int defaultMaxTokens;
    private final int defaultWindowSize;

    /**
     * 默认构造函数
     */
    public DefaultMemoryCompressor() {
        this(4000, 50); // 默认最大4000 tokens，保留最近50条消息
    }

    /**
     * 构造函数
     *
     * @param defaultMaxTokens 默认最大token数
     * @param defaultWindowSize 默认窗口大小
     */
    public DefaultMemoryCompressor(int defaultMaxTokens, int defaultWindowSize) {
        this.defaultMaxTokens = defaultMaxTokens;
        this.defaultWindowSize = defaultWindowSize;
        log.debug("初始化记忆压缩器: maxTokens={}, windowSize={}", defaultMaxTokens, defaultWindowSize);
    }

    @Override
    public List<Msg> compress(Memory memory) {
        if (memory == null) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        return compressByTokens(messages, defaultMaxTokens);
    }

    @Override
    public List<Msg> compressMessages(List<Msg> messages) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        // 默认使用token限制压缩
        return compressByTokens(messages, defaultMaxTokens);
    }

    @Override
    public List<Msg> compressByTokens(List<Msg> messages, int maxTokens) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        List<Msg> result = new ArrayList<>();
        int totalTokens = 0;

        // 从最新消息开始保留
        for (int i = messages.size() - 1; i >= 0; i--) {
            Msg msg = messages.get(i);
            int msgTokens = estimateTokens(msg);

            if (totalTokens + msgTokens <= maxTokens) {
                result.add(0, msg);
                totalTokens += msgTokens;
            } else {
                break;
            }
        }

        log.debug("Token限制压缩: {}条消息 -> {}条消息, tokens: {} -> {}",
                messages.size(), result.size(), estimateTotalTokens(messages), totalTokens);

        return result;
    }

    @Override
    public List<Msg> compressByWindow(List<Msg> messages, int windowSize) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        int fromIndex = Math.max(0, messages.size() - windowSize);
        List<Msg> result = new ArrayList<>(messages.subList(fromIndex, messages.size()));

        log.debug("滑动窗口压缩: {}条消息 -> {}条消息, 窗口大小={}",
                messages.size(), result.size(), windowSize);

        return result;
    }

    @Override
    public List<Msg> compressByImportance(List<Msg> messages, int keepCount,
                                         ImportanceScorer importanceScorer) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        if (keepCount >= messages.size()) {
            return new ArrayList<>(messages);
        }

        // 为每条消息计算重要性分数
        Map<Msg, Double> scores = new HashMap<>();
        for (Msg msg : messages) {
            scores.put(msg, importanceScorer.score(msg));
        }

        // 按重要性排序并保留top N
        List<Msg> sorted = messages.stream()
                .sorted((a, b) -> Double.compare(scores.get(b), scores.get(a)))
                .limit(keepCount)
                .collect(Collectors.toList());

        // 按原始时间顺序排序
        sorted.sort((a, b) -> {
            Instant timeA = extractTime(a);
            Instant timeB = extractTime(b);
            return timeA.compareTo(timeB);
        });

        log.debug("重要性评分压缩: {}条消息 -> {}条消息, 保留比例={}%",
                messages.size(), sorted.size(), (keepCount * 100 / messages.size()));

        return sorted;
    }

    @Override
    public List<Msg> compressByFilter(List<Msg> messages, Predicate<Msg> filter) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        List<Msg> result = messages.stream()
                .filter(filter)
                .collect(Collectors.toList());

        log.debug("自定义过滤压缩: {}条消息 -> {}条消息",
                messages.size(), result.size());

        return result;
    }

    /**
     * 基于时间衰减压缩
     *
     * <p>保留最近的和重要的消息，使用时间衰减算法。</p>
     *
     * @param messages 原始消息列表
     * @param keepCount 保留的消息数量
     * @param decayRate 衰减率（0-1之间，越小衰减越快）
     * @return 压缩后的消息列表
     */
    public List<Msg> compressByTimeDecay(List<Msg> messages, int keepCount, double decayRate) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        if (keepCount >= messages.size()) {
            return new ArrayList<>(messages);
        }

        Instant now = Instant.now();

        // 计算每条消息的衰减分数
        Map<Msg, Double> decayScores = new HashMap<>();
        for (Msg msg : messages) {
            Instant msgTime = extractTime(msg);
            long hoursSince = ChronoUnit.HOURS.between(msgTime, now);

            // 时间衰减分数：e^(-decayRate * hours)
            double decayScore = Math.exp(-decayRate * hoursSince);
            decayScores.put(msg, decayScore);
        }

        // 使用重要性评分压缩，其中重要性=时间衰减分数
        return compressByImportance(messages, keepCount, decayScores::get);
    }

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
    public List<Msg> compressSmart(List<Msg> messages, int maxTokens, int minWindowSize) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        // 首先确保保留最近的消息
        List<Msg> windowPreserved = compressByWindow(messages, minWindowSize);

        // 如果窗口内的消息已经超过token限制，按token压缩
        if (estimateTotalTokens(windowPreserved) > maxTokens) {
            return compressByTokens(windowPreserved, maxTokens);
        }

        // 如果还有空间，尝试添加更早的重要消息
        int remainingTokens = maxTokens - estimateTotalTokens(windowPreserved);

        List<Msg> olderMessages = messages.subList(0, Math.max(0, messages.size() - minWindowSize));
        List<Msg> selectedOlder = new ArrayList<>();

        // 基于时间衰减选择更早的消息
        if (!olderMessages.isEmpty()) {
            List<Msg> decayCompressed = compressByTimeDecay(olderMessages,
                    olderMessages.size(), 0.01);

            // 添加尽可能多的消息
            for (Msg msg : decayCompressed) {
                int msgTokens = estimateTokens(msg);
                if (msgTokens <= remainingTokens) {
                    selectedOlder.add(msg);
                    remainingTokens -= msgTokens;
                } else {
                    break;
                }
            }
        }

        // 合并结果
        List<Msg> result = new ArrayList<>();
        result.addAll(selectedOlder);
        result.addAll(windowPreserved);

        log.debug("智能压缩: {}条消息 -> {}条消息, tokens={}",
                messages.size(), result.size(), estimateTotalTokens(result));

        return result;
    }

    /**
     * 提取消息的时间戳
     *
     * @param msg 消息
     * @return 时间戳
     */
    private Instant extractTime(Msg msg) {
        try {
            // 尝试从消息元数据中提取时间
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

        // 如果没有时间戳，返回当前时间（实际使用中应该记录消息时间）
        return Instant.now();
    }

    /**
     * 创建默认的重要性评分器
     *
     * <p>评分规则：</p>
 * <ul>
     *   <li>最近的消息分数更高</li>
     *   <li>较长的消息分数略高</li>
     *   <li>包含关键词的消息分数更高</li>
     * </ul>
     *
     * @param keywords 关键词列表
     * @return 重要性评分器
     */
    public static ImportanceScorer createDefaultImportanceScorer(List<String> keywords) {
        return (msg) -> {
            double score = 0.0;

            // 基于时间的新鲜度分数
            try {
                if (msg.getMetadata() != null) {
                    Object timeObj = msg.getMetadata().get("timestamp");
                    if (timeObj instanceof Instant) {
                        Instant msgTime = (Instant) timeObj;
                        long hoursSince = ChronoUnit.HOURS.between(msgTime, Instant.now());
                        score += Math.max(0, 100 - hoursSince); // 最近100小时内线性衰减
                    }
                }
            } catch (Exception e) {
                score += 50; // 默认分数
            }

            // 基于长度的分数
            int length = msg.getTextContent() != null ? msg.getTextContent().length() : 0;
            score += Math.min(20, length / 50); // 最多加20分

            // 基于关键词的分数
            if (keywords != null && !keywords.isEmpty()) {
                String text = msg.getTextContent() != null ? msg.getTextContent().toLowerCase() : "";
                for (String keyword : keywords) {
                    if (text.contains(keyword.toLowerCase())) {
                        score += 30; // 每个关键词加30分
                    }
                }
            }

            return score;
        };
    }
}
