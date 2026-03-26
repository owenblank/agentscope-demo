package com.paic.pafa.agentscope.memory.manager;

import io.agentscope.core.message.Msg;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.memory.Memory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 记忆管理器测试
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
class MemoryManagerTest {
    private static final Logger log = LoggerFactory.getLogger(MemoryManagerTest.class);

    private MemoryManager manager;
    private Memory memory;

    @BeforeEach
    void setUp() {
        MemoryConfig config = MemoryConfig.builder()
                .maxTokens(1000)
                .maxMessages(50)
                .windowSize(20)
                .compressionStrategy(MemoryConfig.CompressionStrategy.TOKEN)
                .build();

        manager = new MemoryManager(config);
        memory = new InMemoryMemory();

        log.info("初始化记忆管理器: {}", config);
    }

    private Msg createMessage(String role, String content) {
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
    void testAddMessage() {
        Msg msg = createMessage("user", "测试消息");

        manager.addMessage(memory, msg);

        List<Msg> messages = memory.getMessages();
        assertEquals(1, messages.size());
        assertEquals("测试消息", messages.get(0).getTextContent());

        log.info("添加消息测试: 通过");
    }

    @Test
    void testAddMessagesWithAutoCompress() {
        // 添加大量消息，触发自动压缩
        for (int i = 0; i < 100; i++) {
            Msg msg = createMessage("user", "这是第" + i + "条测试消息，包含一些内容用于测试自动压缩功能");
            manager.addMessage(memory, msg);
        }

        List<Msg> messages = memory.getMessages();
        assertTrue(messages.size() < 100); // 应该被压缩

        MemoryManager.MemoryStats stats = manager.getStats(memory);
        assertTrue(stats.getTotalTokens() <= 1000); // token数量应该受限

        log.info("自动压缩测试: 100条 -> {}条消息, tokens={}",
                messages.size(), stats.getTotalTokens());
    }

    @Test
    void testRetrieveByKeyword() {
        // 添加测试消息
        manager.addMessage(memory, createMessage("user", "我想查询订单"));
        manager.addMessage(memory, createMessage("assistant", "好的，请提供订单号"));
        manager.addMessage(memory, createMessage("user", "订单号是12345"));

        List<Msg> results = manager.retrieveByKeyword(memory, "订单");

        assertNotNull(results);
        assertTrue(results.size() >= 2); // 至少2条包含"订单"的消息

        log.info("关键词检索测试: 找到{}条匹配", results.size());
    }

    @Test
    void testRetrieveRecent() {
        // 添加10条消息
        for (int i = 0; i < 10; i++) {
            manager.addMessage(memory, createMessage("user", "消息" + i));
        }

        List<Msg> results = manager.retrieveRecent(memory, 5);

        assertNotNull(results);
        assertEquals(5, results.size());

        // 验证是最后5条
        for (int i = 0; i < 5; i++) {
            assertTrue(results.get(i).getTextContent().contains("消息" + (5 + i)));
        }

        log.info("最近消息检索测试: 找到最近5条消息");
    }

    @Test
    void testRetrieveBySimilarity() {
        manager.addMessage(memory, createMessage("user", "我想学习Python编程"));
        manager.addMessage(memory, createMessage("user", "数学函数求导问题"));
        manager.addMessage(memory, createMessage("user", "订单查询"));

        List<Msg> results = manager.retrieveBySimilarity(memory, "编程语言", 2);

        assertNotNull(results);
        assertEquals(2, results.size());
        assertTrue(results.get(0).getTextContent().contains("Python"));

        log.info("相似度检索测试: top2结果");
    }

    @Test
    void testDeleteByCondition() {
        // 添加不同类型的消息
        for (int i = 0; i < 10; i++) {
            String role = (i % 2 == 0) ? "user" : "assistant";
            manager.addMessage(memory, createMessage(role, "消息" + i));
        }

        // 删除所有assistant消息
        int deletedCount = manager.deleteByCondition(memory,
                msg -> msg.getRole() == io.agentscope.core.message.MsgRole.ASSISTANT);

        assertEquals(5, deletedCount);

        List<Msg> remaining = memory.getMessages();
        for (Msg msg : remaining) {
            assertEquals(io.agentscope.core.message.MsgRole.USER, msg.getRole());
        }

        log.info("条件删除测试: 删除了{}条assistant消息", deletedCount);
    }

    @Test
    void testGetStats() {
        // 添加一些消息
        for (int i = 0; i < 5; i++) {
            manager.addMessage(memory, createMessage("user", "测试消息" + i));
        }

        MemoryManager.MemoryStats stats = manager.getStats(memory);

        assertNotNull(stats);
        assertEquals(5, stats.getMessageCount());
        assertTrue(stats.getTotalTokens() > 0);
        assertEquals("InMemoryMemory", stats.getMemoryType());

        log.info("记忆统计测试: {}", stats);
    }

    @Test
    void testCompressMemory() {
        // 添加大量消息
        for (int i = 0; i < 60; i++) {
            manager.addMessage(memory, createMessage("user",
                    "这是第" + i + "条测试消息，包含足够的内容来测试压缩功能"));
        }

        // 手动触发压缩
        manager.compressMemory(memory);

        List<Msg> messages = memory.getMessages();
        MemoryManager.MemoryStats stats = manager.getStats(memory);

        assertTrue(messages.size() < 60);
        assertTrue(stats.getTotalTokens() <= 1000);

        log.info("手动压缩测试: 60条 -> {}条消息, tokens={}",
                messages.size(), stats.getTotalTokens());
    }

    @Test
    void testMaintainMemory() {
        // 添加一些消息
        for (int i = 0; i < 30; i++) {
            manager.addMessage(memory, createMessage("user", "维护测试消息" + i));
        }

        // 执行维护
        manager.maintain(memory);

        List<Msg> messages = memory.getMessages();
        assertNotNull(messages);
        // 验证记忆仍然可用
        assertTrue(messages.size() > 0);

        log.info("记忆维护测试: 维护后还有{}条消息", messages.size());
    }

    @Test
    void testCustomerServiceConfig() {
        MemoryConfig csConfig = MemoryConfig.builder()
                .forCustomerService()
                .build();

        MemoryManager csManager = new MemoryManager(csConfig);
        Memory csMemory = new InMemoryMemory();

        // 添加客服消息
        for (int i = 0; i < 40; i++) {
            csManager.addMessage(csMemory, createMessage("user", "客服咨询" + i));
        }

        MemoryManager.MemoryStats stats = csManager.getStats(csMemory);
        assertTrue(stats.getMessageCount() <= 50); // 客服配置最多50条

        log.info("客服配置测试: {}", stats);
    }

    @Test
    void testStudyPartnerConfig() {
        MemoryConfig spConfig = MemoryConfig.builder()
                .forStudyPartner()
                .build();

        MemoryManager spManager = new MemoryManager(spConfig);
        Memory spMemory = new InMemoryMemory();

        // 添加学习消息
        for (int i = 0; i < 150; i++) {
            spManager.addMessage(spMemory, createMessage("user", "学习问题" + i));
        }

        MemoryManager.MemoryStats stats = spManager.getStats(spMemory);
        assertTrue(stats.getMessageCount() <= 200); // 学习伴侣配置最多200条

        log.info("学习伴侣配置测试: {}", stats);
    }

    @Test
    void testRetrieveByCondition() {
        // 添加测试消息
        manager.addMessage(memory, createMessage("user", "用户消息1"));
        manager.addMessage(memory, createMessage("assistant", "助手消息1"));
        manager.addMessage(memory, createMessage("user", "用户消息2"));

        // 只检索用户消息
        List<Msg> results = manager.retrieveByCondition(memory,
                msg -> msg.getRole() == io.agentscope.core.message.MsgRole.USER);

        assertNotNull(results);
        assertEquals(2, results.size());

        for (Msg msg : results) {
            assertEquals(io.agentscope.core.message.MsgRole.USER, msg.getRole());
        }

        log.info("条件检索测试: 找到{}条用户消息", results.size());
    }

    @Test
    void testUpdateMessage() {
        Msg originalMsg = createMessage("user", "原始消息");
        manager.addMessage(memory, originalMsg);

        // 更新消息
        Msg updatedMsg = createMessage("user", "更新后的消息");
        manager.updateMessage(memory, 0, updatedMsg);

        List<Msg> messages = memory.getMessages();
        assertEquals(1, messages.size());
        assertEquals("更新后的消息", messages.get(0).getTextContent());

        log.info("更新消息测试: 通过");
    }

    @Test
    void testNullAndEmptyHandling() {
        // 测试null处理
        manager.addMessage(memory, null);
        assertTrue(memory.getMessages().isEmpty());

        // 测试空检索
        List<Msg> results = manager.retrieve(memory, null);
        assertTrue(results.isEmpty());

        results = manager.retrieve(memory, "");
        assertTrue(results.isEmpty());

        log.info("null和空值处理测试: 通过");
    }
}
