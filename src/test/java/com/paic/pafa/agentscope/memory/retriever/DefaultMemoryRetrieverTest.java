package com.paic.pafa.agentscope.memory.retriever;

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
 * 默认记忆检索器测试
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
class DefaultMemoryRetrieverTest {
    private static final Logger log = LoggerFactory.getLogger(DefaultMemoryRetrieverTest.class);

    private MemoryRetriever retriever;
    private Memory memory;

    @BeforeEach
    void setUp() {
        retriever = new DefaultMemoryRetriever();
        memory = new InMemoryMemory();

        // 添加测试消息
        addTestMessages();
    }

    private void addTestMessages() {
        // 添加不同类型的消息
        memory.addMessage(createMessage("user", "你好，我想查询订单"));
        memory.addMessage(createMessage("assistant", "您好，请问您的订单号是多少？"));
        memory.addMessage(createMessage("user", "订单号是12345"));
        memory.addMessage(createMessage("assistant", "好的，我帮您查询订单12345的信息"));
        memory.addMessage(createMessage("user", "我想学习Python编程"));
        memory.addMessage(createMessage("assistant", "Python是一门很好的编程语言"));
        memory.addMessage(createMessage("user", "数学函数怎么求导"));
        memory.addMessage(createMessage("assistant", "求导是微积分的基本概念"));

        log.info("添加了8条测试消息");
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
    void testRetrieveByKeyword() {
        List<Msg> results = retriever.retrieveByKeyword(memory, "订单");

        assertNotNull(results);
        assertTrue(results.size() >= 3); // 至少包含3条关于订单的消息

        for (Msg msg : results) {
            assertTrue(msg.getTextContent().contains("订单"));
        }

        log.info("关键词检索[订单]: 找到{}条匹配", results.size());
    }

    @Test
    void testRetrieveByKeywords() {
        List<String> keywords = List.of("Python", "数学");
        List<Msg> results = retriever.retrieveByKeywords(memory, keywords);

        assertNotNull(results);
        assertTrue(results.size() >= 2); // 至少包含2条关于Python或数学的消息

        log.info("多关键词检索(OR)[Python, 数学]: 找到{}条匹配", results.size());
    }

    @Test
    void testRetrieveByAllKeywords() {
        List<String> keywords = List.of("订单", "查询");
        List<Msg> results = retriever.retrieveByAllKeywords(memory, keywords);

        assertNotNull(results);
        // 所有结果应该同时包含"订单"和"查询"
        for (Msg msg : results) {
            assertTrue(msg.getTextContent().contains("订单"));
            assertTrue(msg.getTextContent().contains("查询"));
        }

        log.info("多关键词检索(AND)[订单, 查询]: 找到{}条匹配", results.size());
    }

    @Test
    void testRetrieveRecent() {
        List<Msg> results = retriever.retrieveRecent(memory, 3);

        assertNotNull(results);
        assertEquals(3, results.size());

        // 验证是最后3条消息
        List<Msg> allMessages = memory.getMessages();
        assertEquals(allMessages.get(allMessages.size() - 3), results.get(0));
        assertEquals(allMessages.get(allMessages.size() - 1), results.get(2));

        log.info("最近3条消息检索: 找到{}条", results.size());
    }

    @Test
    void testRetrieveByRegex() {
        List<Msg> results = retriever.retrieveByRegex(memory, "\\d+");

        assertNotNull(results);
        assertTrue(results.size() >= 2); // 至少包含数字的消息

        for (Msg msg : results) {
            assertTrue(msg.getTextContent().matches(".*\\d+.*"));
        }

        log.info("正则检索[\\d+]: 找到{}条匹配", results.size());
    }

    @Test
    void testRetrieveBySimilarity() {
        List<Msg> results = retriever.retrieveBySimilarity(memory, "编程语言", 3);

        assertNotNull(results);
        assertEquals(3, results.size());

        // 第一条应该是关于Python的消息
        assertTrue(results.get(0).getTextContent().contains("Python"));

        log.info("相似度检索[编程语言]: top3结果");
    }

    @Test
    void testRetrieveContext() {
        List<Msg> allMessages = memory.getMessages();
        int targetIndex = 4; // "我想学习Python编程"

        List<Msg> results = retriever.retrieveContext(memory, targetIndex, 1);

        assertNotNull(results);
        assertEquals(3, results.size()); // 前后各1条 + 目标消息

        // 验证上下文
        assertEquals(allMessages.get(3), results.get(0)); // 前一条
        assertEquals(allMessages.get(4), results.get(1)); // 目标消息
        assertEquals(allMessages.get(5), results.get(2)); // 后一条

        log.info("上下文检索: 索引4, 上下文大小1, 返回{}条消息", results.size());
    }

    @Test
    void testRetrieveByCondition() {
        // 检索所有用户消息
        List<Msg> results = retriever.retrieveByCondition(memory,
                msg -> msg.getRole() == io.agentscope.core.message.MsgRole.USER);

        assertNotNull(results);
        assertTrue(results.size() >= 4); // 至少4条用户消息

        for (Msg msg : results) {
            assertEquals(io.agentscope.core.message.MsgRole.USER, msg.getRole());
        }

        log.info("自定义条件检索[用户消息]: 找到{}条匹配", results.size());
    }

    @Test
    void testRetrieveEmptyMemory() {
        Memory emptyMemory = new InMemoryMemory();
        List<Msg> results = retriever.retrieveByKeyword(emptyMemory, "订单");

        assertNotNull(results);
        assertTrue(results.isEmpty());

        log.info("空记忆检索: 通过");
    }

    @Test
    void testRetrieveWithInvalidKeyword() {
        List<Msg> results = retriever.retrieveByKeyword(memory, "不存在的内容");

        assertNotNull(results);
        assertTrue(results.isEmpty());

        log.info("无效关键词检索: 找到0条匹配");
    }

    @Test
    void testRetrieveWithNullKeyword() {
        List<Msg> results = retriever.retrieveByKeyword(memory, null);

        assertNotNull(results);
        assertTrue(results.isEmpty());

        log.info("null关键词检索: 通过");
    }
}
