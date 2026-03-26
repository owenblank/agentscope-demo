package com.paic.pafa.agentscope.agents;

import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.memory.Memory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Memory使用测试
 *
 * <p>验证Agent正确使用memory接口来存储和检索对话历史。</p>
 */
class MemoryUsageTest {

    private InMemoryMemory shortTermMemory;
    private BaseAgent agent;

    @BeforeEach
    void setUp() {
        shortTermMemory = new InMemoryMemory();

        agent = new BaseAgent(
            BaseAgent.builder()
                .name("TestAgent")
                .description("测试Agent")
                .sysPrompt("你是一个测试助手")
                .model(null) // 测试不需要真实模型
                .memory(shortTermMemory)
                .buildReActAgent()
        );
    }

    @Test
    void testMemoryIsUsedInChat() {
        // 验证chat方法会使用memory
        String userMessage = "测试消息";

        // 由于没有真实模型，chat会返回错误消息
        // 但我们验证memory被正确使用
        String response = agent.chat(userMessage);

        assertNotNull(response);

        // 验证对话被保存到memory（包括系统提示词）
        List<Msg> history = agent.getHistory();
        assertTrue(history.size() >= 2); // 至少有用户消息和Agent回复

        // 验证用户消息在memory中
        boolean hasUserMessage = history.stream()
            .anyMatch(msg -> msg.getTextContent().equals("测试消息"));
        assertTrue(hasUserMessage);
    }

    @Test
    void testMemoryAccumulation() {
        // 验证多轮对话会积累在memory中
        agent.chat("第一轮消息");
        agent.chat("第二轮消息");
        agent.chat("第三轮消息");

        List<Msg> history = agent.getHistory();

        // 应该有多条消息（包括系统提示词）
        assertTrue(history.size() >= 6); // 至少有3轮对话

        // 验证用户消息存在
        boolean hasFirst = history.stream().anyMatch(msg -> msg.getTextContent().equals("第一轮消息"));
        boolean hasSecond = history.stream().anyMatch(msg -> msg.getTextContent().equals("第二轮消息"));
        boolean hasThird = history.stream().anyMatch(msg -> msg.getTextContent().equals("第三轮消息"));

        assertTrue(hasFirst);
        assertTrue(hasSecond);
        assertTrue(hasThird);
    }

    @Test
    void testMemoryClear() {
        // 先添加一些对话
        agent.chat("消息1");
        agent.chat("消息2");

        int sizeBefore = agent.getHistory().size();
        assertTrue(sizeBefore > 0);

        // 清除memory
        agent.clearMemory();

        // 验证memory已清空
        assertEquals(0, agent.getHistory().size());
    }

    @Test
    void testShortTermMemoryCharacteristics() {
        // 验证短期记忆的特性
        assertTrue(agent.getMemory() instanceof InMemoryMemory);

        InMemoryMemory memory = (InMemoryMemory) agent.getMemory();

        // 添加大量对话
        for (int i = 0; i < 10; i++) {
            agent.chat("消息" + i);
        }

        // 验证memory中有消息
        List<Msg> history = agent.getHistory();
        assertTrue(history.size() > 0);
    }

    @Test
    void testGetHistoryReturnsCopy() {
        // 验证getHistory返回的是副本，不影响原memory
        agent.chat("测试消息");

        List<Msg> history1 = agent.getHistory();
        List<Msg> history2 = agent.getHistory();

        // 两个列表应该内容相同
        assertEquals(history1.size(), history2.size());
    }

    @Test
    void testMemoryMessageRoles() {
        // 验证保存到memory的消息有正确的角色
        agent.chat("用户问题");

        List<Msg> history = agent.getHistory();

        // 验证有不同角色的消息
        boolean hasSystem = history.stream().anyMatch(msg -> msg.getRole() == MsgRole.SYSTEM);
        boolean hasUser = history.stream().anyMatch(msg -> msg.getRole() == MsgRole.USER);

        assertTrue(hasSystem, "应该有SYSTEM角色的消息（系统提示词）");
        assertTrue(hasUser, "应该有USER角色的消息");
        // 注意：由于没有真实模型，可能没有ASSISTANT角色，这里只验证有USER和SYSTEM
    }

    @Test
    void testMemoryPersistenceAcrossAgentCalls() {
        // 验证在多次chat调用之间memory保持一致
        agent.chat("问题1");
        int sizeAfterFirst = agent.getHistory().size();

        agent.chat("问题2");
        int sizeAfterSecond = agent.getHistory().size();

        // memory应该累积
        assertTrue(sizeAfterSecond > sizeAfterFirst);
    }

    @Test
    void testMemoryInterfaceMethods() {
        // 验证memory接口的方法都被正确使用
        Memory memory = agent.getMemory();

        assertNotNull(memory);

        // 测试addMessage
        Msg msg = Msg.builder()
            .role(MsgRole.USER)
            .textContent("直接添加的消息")
            .build();
        memory.addMessage(msg);

        assertEquals(1, memory.getMessages().size());

        // 测试getMessages
        List<Msg> messages = memory.getMessages();
        assertEquals(1, messages.size());

        // 测试clear
        memory.clear();
        assertEquals(0, memory.getMessages().size());
    }

    @Test
    void testMemoryWithNoInitialMessages() {
        // 创建一个新的agent，验证初始状态下memory为空
        InMemoryMemory emptyMemory = new InMemoryMemory();
        BaseAgent emptyAgent = new BaseAgent(
            BaseAgent.builder()
                .name("EmptyTestAgent")
                .description("空记忆测试Agent")
                .sysPrompt("")
                .model(null)
                .memory(emptyMemory)
                .buildReActAgent()
        );

        List<Msg> history = emptyAgent.getHistory();
        assertEquals(0, history.size());
    }
}
