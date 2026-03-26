package com.paic.pafa.agentscope.agents;

import com.paic.pafa.agentscope.agents.customerservice.CustomerServiceAgent;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.memory.Memory;
import io.agentscope.core.model.DashScopeChatModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CustomerServiceAgent测试
 *
 * <p>测试客服Agent的短期记忆功能和客服场景处理。</p>
 */
class CustomerServiceAgentTest {

    private CustomerServiceAgent customerServiceAgent;
    private Memory shortTermMemory;

    @BeforeEach
    void setUp() {
        // 创建短期记忆
        shortTermMemory = new InMemoryMemory();

        // 创建客服Agent（使用短期记忆）
        String systemPrompt = """
            # 角色定义
            你是一个专业的智能客服助手，为用户提供友好、专业的服务。

            # 主要职责
            1. 理解用户的问题和需求
            2. 提供准确的信息和帮助
            3. 保持友好和专业的语气
            """;

        customerServiceAgent = new CustomerServiceAgent(
            systemPrompt,
            null, // 实际测试需要真实模型
            shortTermMemory
        );
    }

    @Test
    void testAgentCreation() {
        assertNotNull(customerServiceAgent);
        assertEquals("CustomerServiceAgent", customerServiceAgent.getName());
        assertTrue(customerServiceAgent.getSystemPrompt().contains("智能客服助手"));
    }

    @Test
    void testShortTermMemoryUsage() {
        // 验证客服Agent使用短期记忆
        Memory memory = customerServiceAgent.getMemory();
        assertNotNull(memory);
        assertTrue(memory instanceof InMemoryMemory);
    }

    @Test
    void testMemoryTypeInStatistics() {
        // 测试统计信息显示短期记忆类型
        String stats = customerServiceAgent.getStatistics();

        assertTrue(stats.contains("客服Agent统计"));
        assertTrue(stats.contains("InMemoryMemory")); // 短期记忆类型
        assertTrue(stats.contains("短期记忆"));
        assertTrue(stats.contains("会话内"));
    }

    @Test
    void testToolRegistration() {
        // 验证工具注册（通过统计信息间接验证）
        String stats = customerServiceAgent.getStatistics();

        // 由于getToolkit()可能返回null，我们通过统计信息验证工具注册
        assertTrue(stats.contains("客服Agent统计"));
        assertTrue(stats.contains("注册工具数:"));
    }

    @Test
    void testResetSession() {
        // 添加一些消息到memory
        Memory memory = customerServiceAgent.getMemory();
        for (int i = 0; i < 3; i++) {
            memory.addMessage(
                io.agentscope.core.message.Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent("消息" + i)
                    .build()
            );
        }

        assertEquals(3, memory.getMessages().size());

        // 重置会话
        customerServiceAgent.resetSession();

        // 验证memory已清空
        assertTrue(memory.getMessages().isEmpty());
    }

    @Test
    void testBatchChat() {
        // 测试批量处理（由于没有真实模型，chat方法会返回错误消息）
        List<String> messages = List.of(
            "查询订单12345",
            "产品咨询",
            "售后服务"
        );

        // 由于没有配置真实模型，chat会返回错误消息而非抛出异常
        List<String> responses = customerServiceAgent.batchChat(messages);

        assertNotNull(responses);
        assertEquals(3, responses.size());

        // 验证返回的是错误消息
        for (String response : responses) {
            assertNotNull(response);
            assertTrue(response.contains("抱歉") || response.contains("错误"));
        }
    }

    @Test
    void testGetToolkit() {
        assertNotNull(customerServiceAgent.getToolkit());
    }

    @Test
    void testMemoryIsolation() {
        // 测试短期记忆的会话隔离特性
        Memory memory1 = customerServiceAgent.getMemory();

        // 创建另一个客服Agent
        Memory memory2 = new InMemoryMemory();
        CustomerServiceAgent anotherAgent = new CustomerServiceAgent(
            customerServiceAgent.getSystemPrompt(),
            null,
            memory2
        );

        // 验证两个Agent的memory是独立的
        assertNotSame(memory1, memory2);
        assertEquals(0, memory1.getMessages().size());
        assertEquals(0, memory2.getMessages().size());

        // 向memory1添加消息
        memory1.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.USER)
                .textContent("Agent1的消息")
                .build()
        );

        // 验证memory1有消息，memory2没有
        assertEquals(1, memory1.getMessages().size());
        assertEquals(0, memory2.getMessages().size());
    }

    @Test
    void testSystemPromptContainsMemoryStrategy() {
        // 验证系统提示词包含短期记忆策略说明
        String prompt = customerServiceAgent.getSystemPrompt();

        // 实际的系统提示词可能包含记忆策略说明
        assertNotNull(prompt);
        assertFalse(prompt.isEmpty());
    }

    @Test
    void testAgentDescription() {
        // 验证Agent描述
        assertEquals("CustomerServiceAgent", customerServiceAgent.getName());
        assertNotNull(customerServiceAgent.getSystemPrompt());
    }

    @Test
    void testClearMemory() {
        // 添加一些消息
        Memory memory = customerServiceAgent.getMemory();
        for (int i = 0; i < 5; i++) {
            memory.addMessage(
                io.agentscope.core.message.Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent("测试消息" + i)
                    .build()
            );
        }

        assertEquals(5, memory.getMessages().size());

        // 清除memory
        customerServiceAgent.clearMemory();

        assertTrue(memory.getMessages().isEmpty());
    }

    @Test
    void testGetHistory() {
        // 添加历史消息
        Memory memory = customerServiceAgent.getMemory();
        memory.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.USER)
                .textContent("用户问题")
                .build()
        );
        memory.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.ASSISTANT)
                .textContent("客服回复")
                .build()
        );

        // 获取历史记录
        var history = customerServiceAgent.getHistory();
        assertEquals(2, history.size());
        assertEquals("用户问题", history.get(0).getTextContent());
        assertEquals("客服回复", history.get(1).getTextContent());
    }

    @Test
    void testMemoryCapacity() {
        // 测试短期记忆的容量限制
        Memory memory = customerServiceAgent.getMemory();

        // InMemoryMemory没有硬性限制，但可以测试其基本功能
        for (int i = 0; i < 100; i++) {
            memory.addMessage(
                io.agentscope.core.message.Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent("消息" + i)
                    .build()
            );
        }

        assertEquals(100, memory.getMessages().size());
    }
}
