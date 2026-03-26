package com.paic.pafa.agentscope.memory.compressor;

import io.agentscope.core.message.Msg;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.memory.Memory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 默认记忆压缩器测试
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
class DefaultMemoryCompressorTest {
    private static final Logger log = LoggerFactory.getLogger(DefaultMemoryCompressorTest.class);

    private MemoryCompressor compressor;
    private Memory memory;

    @BeforeEach
    void setUp() {
        compressor = new DefaultMemoryCompressor();
        memory = new InMemoryMemory();
    }

    /**
     * 创建测试消息
     */
    private Msg createTestMessage(String role, String content) {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("timestamp", Instant.now().toString());
        return Msg.builder()
                .role("user".equals(role) ?
                        io.agentscope.core.message.MsgRole.USER :
                        io.agentscope.core.message.MsgRole.ASSISTANT)
                .textContent(content)
                .metadata(metadata)
                .build();
    }

    @Test
    void testCompressEmptyMemory() {
        List<Msg> result = compressor.compress(memory);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        log.info("测试压缩空记忆: 通过");
    }

    @Test
    void testCompressByTokens() {
        // 添加100条消息
        for (int i = 0; i < 100; i++) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("timestamp", Instant.now().toString());
            Msg msg = Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent("这是第" + i + "条测试消息，包含一些中文内容用于估算token数量")
                    .metadata(metadata)
                    .build();
            memory.addMessage(msg);
        }

        // 压缩到最大1000个token
        List<Msg> compressed = compressor.compressByTokens(memory.getMessages(), 1000);

        assertNotNull(compressed);
        assertTrue(compressed.size() < 100);
        int totalTokens = compressor.estimateTotalTokens(compressed);
        assertTrue(totalTokens <= 1000);

        log.info("测试token限制压缩: 100条 -> {}条消息, tokens={}",
                compressed.size(), totalTokens);
    }

    @Test
    void testCompressByWindow() {
        // 添加100条消息
        for (int i = 0; i < 100; i++) {
            memory.addMessage(createTestMessage("user", "消息" + i));
        }

        // 使用滑动窗口，保留最近30条
        List<Msg> compressed = compressor.compressByWindow(memory.getMessages(), 30);

        assertNotNull(compressed);
        assertEquals(30, compressed.size());

        // 验证保留的是最后30条
        for (int i = 0; i < 30; i++) {
            assertTrue(compressed.get(i).getTextContent().contains("消息" + (70 + i)));
        }

        log.info("测试滑动窗口压缩: 100条 -> 30条消息");
    }

    @Test
    void testCompressByImportance() {
        // 添加50条消息，其中一些包含重要关键词
        for (int i = 0; i < 50; i++) {
            String content;
            if (i % 10 == 0) {
                content = "重要：这是关键消息" + i + "，包含重要信息";
            } else {
                content = "普通消息" + i;
            }
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("timestamp", Instant.now().minusSeconds(50 - i).toString()); // 越新的时间越近
            Msg msg = Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent(content)
                    .metadata(metadata)
                    .build();
            memory.addMessage(msg);
        }

        // 使用重要性评分压缩，保留20条
        List<String> keywords = List.of("重要", "关键");
        List<Msg> compressed = compressor.compressByImportance(
                memory.getMessages(),
                20,
                DefaultMemoryCompressor.createDefaultImportanceScorer(keywords)
        );

        assertNotNull(compressed);
        assertEquals(20, compressed.size());

        // 验证重要消息被保留
        long importantCount = compressed.stream()
                .filter(msg -> msg.getTextContent().contains("重要") ||
                        msg.getTextContent().contains("关键"))
                .count();
        assertTrue(importantCount > 0);

        log.info("测试重要性评分压缩: 50条 -> {}条消息，包含{}条重要消息",
                compressed.size(), importantCount);
    }

    @Test
    void testCompressByFilter() {
        // 添加各种类型的消息
        for (int i = 0; i < 20; i++) {
            String content;
            if (i % 3 == 0) {
                content = "系统消息" + i;
            } else if (i % 3 == 1) {
                content = "用户消息" + i;
            } else {
                content = "助手消息" + i;
            }
            memory.addMessage(createTestMessage("user", content));
        }

        // 只保留用户消息
        List<Msg> compressed = compressor.compressByFilter(
                memory.getMessages(),
                msg -> msg.getTextContent().contains("用户")
        );

        assertNotNull(compressed);
        assertTrue(compressed.size() < 20);

        // 验证只包含用户消息
        for (Msg msg : compressed) {
            assertTrue(msg.getTextContent().contains("用户"));
        }

        log.info("测试自定义过滤压缩: 20条 -> {}条用户消息", compressed.size());
    }

    @Test
    void testEstimateTokens() {
        // 测试中文文本
        Msg chineseMsg = createTestMessage("user", "这是一条中文消息");
        int chineseTokens = compressor.estimateTokens(chineseMsg);
        assertTrue(chineseTokens > 0);
        log.info("中文消息token估算: {} tokens", chineseTokens);

        // 测试英文文本
        Msg englishMsg = createTestMessage("user", "This is an English message");
        int englishTokens = compressor.estimateTokens(englishMsg);
        assertTrue(englishTokens > 0);
        log.info("英文消息token估算: {} tokens", englishTokens);

        // 测试混合文本
        Msg mixedMsg = createTestMessage("user", "混合Mixed消息Message");
        int mixedTokens = compressor.estimateTokens(mixedMsg);
        assertTrue(mixedTokens > 0);
        log.info("混合消息token估算: {} tokens", mixedTokens);
    }

    @Test
    void testSmartCompress() {
        DefaultMemoryCompressor smartCompressor = new DefaultMemoryCompressor();

        // 添加100条消息
        List<Msg> messages = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("timestamp", Instant.now().minusSeconds(100 - i).toString());
            Msg msg = Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent("这是第" + i + "条消息，用于测试智能压缩功能")
                    .metadata(metadata)
                    .build();
            messages.add(msg);
        }

        // 智能压缩：最大10000 tokens，最少保留20条
        List<Msg> compressed = smartCompressor.compressSmart(messages, 10000, 20);

        assertNotNull(compressed);
        // 验证压缩后的消息数量合理
        assertTrue(compressed.size() <= 100);
        assertTrue(compressed.size() >= 20); // 至少保留20条

        int totalTokens = smartCompressor.estimateTotalTokens(compressed);
        // 验证token估算正常工作
        assertTrue(totalTokens > 0);

        log.info("测试智能压缩: 100条 -> {}条消息, 估算tokens={}",
                compressed.size(), totalTokens);
    }

    @Test
    void testTimeDecayCompress() {
        DefaultMemoryCompressor decayCompressor = new DefaultMemoryCompressor();

        // 添加50条消息，时间跨度从100小时前到现在
        List<Msg> messages = new ArrayList<>();
        for (int i = 0; i < 50; i++) {
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("timestamp", Instant.now().minusSeconds((50 - i) * 3600).toString());
            Msg msg = Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent("消息" + i)
                    .metadata(metadata)
                    .build();
            messages.add(msg);
        }

        // 使用时间衰减压缩，保留20条
        List<Msg> compressed = decayCompressor.compressByTimeDecay(messages, 20, 0.01);

        assertNotNull(compressed);
        assertEquals(20, compressed.size());

        // 验证保留的主要是较新的消息
        long recentCount = compressed.stream()
                .filter(msg -> {
                    Map<String, Object> meta = msg.getMetadata();
                    if (meta != null && meta.containsKey("timestamp")) {
                        Instant time = Instant.parse((String) meta.get("timestamp"));
                        return time.isAfter(Instant.now().minusSeconds(25 * 3600));
                    }
                    return false;
                })
                .count();

        assertTrue(recentCount > 10); // 大部分应该是较新的消息

        log.info("测试时间衰减压缩: 50条 -> {}条消息，其中{}条为最近消息",
                compressed.size(), recentCount);
    }
}
