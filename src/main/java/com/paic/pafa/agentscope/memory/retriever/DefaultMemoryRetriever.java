package com.paic.pafa.agentscope.memory.retriever;

import io.agentscope.core.message.Msg;
import io.agentscope.core.memory.Memory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.*;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 默认记忆检索器实现
 *
 * <p>提供多种记忆检索策略的实现。</p>
 *
 * <p>支持的检索策略：</p>
 * <ul>
 *   <li>关键词检索：根据关键词搜索消息</li>
 *   <li>时间范围检索：检索指定时间范围内的消息</li>
 *   <li>语义相似度检索：基于字符串相似度检索</li>
 *   <li>正则表达式检索：使用正则表达式搜索</li>
 *   <li>上下文检索：检索相关上下文</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class DefaultMemoryRetriever implements MemoryRetriever {
    private static final Logger log = LoggerFactory.getLogger(DefaultMemoryRetriever.class);

    @Override
    public List<Msg> retrieve(Memory memory, String query) {
        if (memory == null || query == null || query.trim().isEmpty()) {
            return new ArrayList<>();
        }

        // 默认使用关键词检索
        return retrieveByKeyword(memory, query);
    }

    @Override
    public List<Msg> retrieveByKeyword(Memory memory, String keyword) {
        if (memory == null || keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        return retrieveByKeyword(messages, keyword);
    }

    @Override
    public List<Msg> retrieveByKeyword(List<Msg> messages, String keyword) {
        if (messages == null || messages.isEmpty()) {
            return new ArrayList<>();
        }

        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }

        String lowerKeyword = keyword.toLowerCase();
        List<Msg> result = messages.stream()
                .filter(msg -> msg.getTextContent() != null &&
                        msg.getTextContent().toLowerCase().contains(lowerKeyword))
                .collect(Collectors.toList());

        log.debug("关键词检索[{}]: {}条消息 -> {}条匹配",
                keyword, messages.size(), result.size());

        return result;
    }

    @Override
    public List<Msg> retrieveByKeywords(Memory memory, List<String> keywords) {
        if (memory == null || keywords == null || keywords.isEmpty()) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        // OR逻辑：包含任一关键词即可
        Set<Msg> result = new HashSet<>();
        for (String keyword : keywords) {
            result.addAll(retrieveByKeyword(messages, keyword));
        }

        log.debug("多关键词检索(OR): {}个关键词, {}条消息 -> {}条匹配",
                keywords.size(), messages.size(), result.size());

        return new ArrayList<>(result);
    }

    @Override
    public List<Msg> retrieveByAllKeywords(Memory memory, List<String> keywords) {
        if (memory == null || keywords == null || keywords.isEmpty()) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        // AND逻辑：必须包含所有关键词
        List<Msg> result = messages.stream()
                .filter(msg -> {
                    String text = msg.getTextContent() != null ?
                            msg.getTextContent().toLowerCase() : "";
                    return keywords.stream()
                            .allMatch(kw -> text.contains(kw.toLowerCase()));
                })
                .collect(Collectors.toList());

        log.debug("多关键词检索(AND): {}个关键词, {}条消息 -> {}条匹配",
                keywords.size(), messages.size(), result.size());

        return result;
    }

    @Override
    public List<Msg> retrieveByTimeRange(Memory memory, Instant startTime, Instant endTime) {
        if (memory == null || startTime == null || endTime == null) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        List<Msg> result = messages.stream()
                .filter(msg -> {
                    Instant msgTime = extractTime(msg);
                    return !msgTime.isBefore(startTime) && !msgTime.isAfter(endTime);
                })
                .collect(Collectors.toList());

        log.debug("时间范围检索: {} -> {}, {}条消息 -> {}条匹配",
                startTime, endTime, messages.size(), result.size());

        return result;
    }

    @Override
    public List<Msg> retrieveRecent(Memory memory, int count) {
        if (memory == null || count <= 0) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        int fromIndex = Math.max(0, messages.size() - count);
        List<Msg> result = new ArrayList<>(messages.subList(fromIndex, messages.size()));

        log.debug("最近{}条消息检索: 总共{}条消息", count, messages.size());

        return result;
    }

    @Override
    public List<Msg> retrieveByRegex(Memory memory, String regex) {
        if (memory == null || regex == null || regex.trim().isEmpty()) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        try {
            Pattern pattern = Pattern.compile(regex);
            List<Msg> result = messages.stream()
                    .filter(msg -> msg.getTextContent() != null &&
                            pattern.matcher(msg.getTextContent()).find())
                    .collect(Collectors.toList());

            log.debug("正则检索[{}]: {}条消息 -> {}条匹配",
                    regex, messages.size(), result.size());

            return result;
        } catch (Exception e) {
            log.error("正则表达式错误: {}", regex, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<Msg> retrieveByCondition(Memory memory, Predicate<Msg> condition) {
        if (memory == null || condition == null) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        List<Msg> result = messages.stream()
                .filter(condition)
                .collect(Collectors.toList());

        log.debug("自定义条件检索: {}条消息 -> {}条匹配",
                messages.size(), result.size());

        return result;
    }

    @Override
    public List<Msg> retrieveBySimilarity(Memory memory, String query, int topK) {
        if (memory == null || query == null || query.trim().isEmpty() || topK <= 0) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        if (messages.isEmpty()) {
            return new ArrayList<>();
        }

        // 计算每条消息与查询的相似度
        Map<Msg, Double> similarities = new HashMap<>();
        for (Msg msg : messages) {
            double similarity = calculateSimilarity(query, msg.getTextContent());
            similarities.put(msg, similarity);
        }

        // 按相似度排序并取topK
        List<Msg> result = messages.stream()
                .sorted((a, b) -> Double.compare(similarities.get(b), similarities.get(a)))
                .limit(topK)
                .collect(Collectors.toList());

        log.debug("相似度检索[{}]: top{} -> {}条结果",
                query, topK, result.size());

        return result;
    }

    @Override
    public List<Msg> retrieveContext(Memory memory, int messageIndex, int contextSize) {
        if (memory == null || messageIndex < 0 || contextSize <= 0) {
            return new ArrayList<>();
        }

        List<Msg> messages = memory.getMessages();
        if (messages.isEmpty() || messageIndex >= messages.size()) {
            return new ArrayList<>();
        }

        int fromIndex = Math.max(0, messageIndex - contextSize);
        int toIndex = Math.min(messages.size(), messageIndex + contextSize + 1);

        List<Msg> result = new ArrayList<>(messages.subList(fromIndex, toIndex));

        log.debug("上下文检索: 索引={}, 上下文大小={}, 返回{}条消息",
                messageIndex, contextSize, result.size());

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
     * 计算字符串相似度（简化版）
     *
     * <p>使用编辑距离算法计算相似度。</p>
     * <p>实际生产环境建议使用向量嵌入（Embedding）进行语义相似度计算。</p>
     *
     * @param text1 文本1
     * @param text2 文本2
     * @return 相似度分数（0-1之间）
     */
    private double calculateSimilarity(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0.0;
        }

        if (text1.equals(text2)) {
            return 1.0;
        }

        // 简化的相似度计算：基于公共子序列
        int maxLen = Math.max(text1.length(), text2.length());
        if (maxLen == 0) {
            return 1.0;
        }

        // 计算编辑距离
        int distance = levenshteinDistance(text1, text2);
        return 1.0 - (double) distance / maxLen;
    }

    /**
     * 计算编辑距离（Levenshtein距离）
     *
     * @param text1 文本1
     * @param text2 文本2
     * @return 编辑距离
     */
    private int levenshteinDistance(String text1, String text2) {
        int m = text1.length();
        int n = text2.length();

        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= n; j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j], dp[i][j - 1]),
                            dp[i - 1][j - 1]) + 1;
                }
            }
        }

        return dp[m][n];
    }
}
