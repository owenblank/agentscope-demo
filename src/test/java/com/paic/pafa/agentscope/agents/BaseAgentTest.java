package com.paic.pafa.agentscope.agents;

import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.memory.Memory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.model.DashScopeChatModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BaseAgent测试
 */
class BaseAgentTest {

    private DashScopeChatModel mockModel;
    private Memory memory;
    private BaseAgent baseAgent;

    @BeforeEach
    void setUp() {
        // 创建模拟模型（实际使用时需要配置API密钥）
        memory = new InMemoryMemory();

        // 创建一个简单的测试Agent
        baseAgent = new BaseAgent(
            BaseAgent.builder()
                .name("TestAgent")
                .description("测试Agent")
                .sysPrompt("你是一个测试助手")
                .model(null) // 实际测试需要真实模型
                .memory(memory)
                .buildReActAgent()
        );
    }

    @Test
    void testAgentCreation() {
        assertNotNull(baseAgent);
        assertEquals("TestAgent", baseAgent.getName());
        assertEquals("你是一个测试助手", baseAgent.getSystemPrompt());
    }

    @Test
    void testMemoryOperations() {
        // 测试memory操作
        assertTrue(memory.getMessages().isEmpty());

        Msg msg = Msg.builder()
            .role(MsgRole.USER)
            .textContent("测试消息")
            .build();

        memory.addMessage(msg);
        assertEquals(1, memory.getMessages().size());

        memory.clear();
        assertTrue(memory.getMessages().isEmpty());
    }

    @Test
    void testClearMemory() {
        // 添加一些消息到memory
        for (int i = 0; i < 5; i++) {
            Msg msg = Msg.builder()
                .role(MsgRole.USER)
                .textContent("消息" + i)
                .build();
            memory.addMessage(msg);
        }

        assertEquals(5, memory.getMessages().size());

        // 清除memory
        baseAgent.clearMemory();

        assertTrue(memory.getMessages().isEmpty());
    }

    @Test
    void testGetHistory() {
        // 添加一些消息
        Msg msg1 = Msg.builder()
            .role(MsgRole.USER)
            .textContent("用户消息")
            .build();

        Msg msg2 = Msg.builder()
            .role(MsgRole.ASSISTANT)
            .textContent("助手消息")
            .build();

        memory.addMessage(msg1);
        memory.addMessage(msg2);

        // 获取历史记录
        List<Msg> history = baseAgent.getHistory();
        assertEquals(2, history.size());
        assertEquals("用户消息", history.get(0).getTextContent());
        assertEquals("助手消息", history.get(1).getTextContent());
    }

    @Test
    void testGetAgentName() {
        assertEquals("TestAgent", baseAgent.getName());
    }

    @Test
    void testGetSystemPrompt() {
        assertEquals("你是一个测试助手", baseAgent.getSystemPrompt());
    }

    @Test
    void testGetMemory() {
        Memory agentMemory = baseAgent.getMemory();
        assertNotNull(agentMemory);
        assertSame(memory, agentMemory);
    }
}
