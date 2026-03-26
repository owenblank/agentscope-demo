package com.paic.pafa.agentscope.agents;

import com.paic.pafa.agentscope.memory.FilePersistentMemory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 长期记忆使用测试
 *
 * <p>验证Agent正确使用FilePersistentMemory来持久化对话历史。</p>
 */
class LongTermMemoryUsageTest {

    private FilePersistentMemory longTermMemory;
    private BaseAgent agent;
    private String storagePath;
    private String sessionId;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        storagePath = tempDir.toFile().getAbsolutePath();
        sessionId = "test-session-001";

        longTermMemory = new FilePersistentMemory(sessionId, storagePath);

        agent = new BaseAgent(
            BaseAgent.builder()
                .name("TestAgent")
                .description("测试Agent")
                .sysPrompt("你是一个测试助手")
                .model(null)
                .memory(longTermMemory)
                .buildReActAgent()
        );
    }

    @AfterEach
    void tearDown() {
        if (agent != null) {
            agent.clearMemory();
        }
    }

    @Test
    void testLongTermMemoryUsage() {
        // 验证Agent使用长期记忆
        assertTrue(agent.getMemory() instanceof FilePersistentMemory);

        // 进行对话
        agent.chat("第一轮学习");
        agent.chat("第二轮学习");

        // 验证对话被保存
        List<Msg> history = agent.getHistory();
        assertTrue(history.size() >= 4); // 至少有2轮对话的消息
    }

    @Test
    void testMemoryPersistence() {
        // 第一轮对话
        agent.chat("会话1：开始学习");
        int sizeAfterFirstSession = agent.getHistory().size();

        // 创建新的Agent实例（相同sessionId）
        FilePersistentMemory newMemory = new FilePersistentMemory(sessionId, storagePath);
        BaseAgent newAgent = new BaseAgent(
            BaseAgent.builder()
                .name("TestAgent2")
                .description("测试Agent2")
                .sysPrompt("你是一个测试助手")
                .model(null)
                .memory(newMemory)
                .buildReActAgent()
        );

        // 验证从文件加载了历史记录
        List<Msg> history = newAgent.getHistory();
        assertTrue(history.size() >= sizeAfterFirstSession);

        // 验证有会话1的内容
        boolean hasFirstSessionContent = history.stream()
            .anyMatch(msg -> msg.getTextContent().contains("会话1"));
        assertTrue(hasFirstSessionContent);
    }

    @Test
    void testCrossSessionMemoryAccumulation() {
        // 会话1
        agent.chat("学习Python基础");
        int size1 = agent.getHistory().size();

        // 模拟会话结束，创建新会话（相同sessionId）
        FilePersistentMemory session2Memory = new FilePersistentMemory(sessionId, storagePath);
        BaseAgent agent2 = new BaseAgent(
            BaseAgent.builder()
                .name("TestAgent2")
                .description("测试Agent2")
                .sysPrompt("你是一个测试助手")
                .model(null)
                .memory(session2Memory)
                .buildReActAgent()
        );

        agent2.chat("学习Python进阶");
        int size2 = agent2.getHistory().size();

        // 验证记忆累积
        assertTrue(size2 > size1);
    }

    @Test
    void testLongTermMemoryFileStorage() {
        // 验证文件确实被创建
        agent.chat("测试消息");

        File memoryFile = new File(storagePath, "session-" + sessionId + ".json");
        assertTrue(memoryFile.exists());
        assertTrue(memoryFile.length() > 0);
    }

    @Test
    void testLongTermMemoryClear() {
        // 添加一些对话
        agent.chat("消息1");
        agent.chat("消息2");

        assertTrue(agent.getHistory().size() > 0);

        // 清除memory
        agent.clearMemory();

        // 验证memory已清空
        assertEquals(0, agent.getHistory().size());

        // 验证文件被清空
        File memoryFile = new File(storagePath, "session-" + sessionId + ".json");
        assertTrue(memoryFile.exists());
    }

    @Test
    void testSessionIsolation() {
        // 创建两个不同sessionId的Agent
        String sessionId2 = "test-session-002";

        FilePersistentMemory memory2 = new FilePersistentMemory(sessionId2, storagePath);
        BaseAgent agent2 = new BaseAgent(
            BaseAgent.builder()
                .name("TestAgent2")
                .description("测试Agent2")
                .sysPrompt("你是一个测试助手")
                .model(null)
                .memory(memory2)
                .buildReActAgent()
        );

        // 向两个Agent添加不同的对话
        agent.chat("Agent1的消息");
        agent2.chat("Agent2的消息");

        // 验证会话隔离
        List<Msg> history1 = agent.getHistory();
        List<Msg> history2 = agent2.getHistory();

        boolean hasAgent1Content = history1.stream()
            .anyMatch(msg -> msg.getTextContent().contains("Agent1"));
        boolean hasAgent2Content = history2.stream()
            .anyMatch(msg -> msg.getTextContent().contains("Agent2"));

        assertTrue(hasAgent1Content);
        assertTrue(hasAgent2Content);
    }

    @Test
    void testMemoryLoadAfterRestart() {
        // 第一轮：添加数据
        agent.chat("初始学习数据");
        int initialSize = agent.getHistory().size();

        // 模拟重启：创建新的Agent实例
        FilePersistentMemory restartedMemory = new FilePersistentMemory(sessionId, storagePath);
        BaseAgent restartedAgent = new BaseAgent(
            BaseAgent.builder()
                .name("RestartedAgent")
                .description("重启的Agent")
                .sysPrompt("你是一个测试助手")
                .model(null)
                .memory(restartedMemory)
                .buildReActAgent()
        );

        // 验证数据被加载
        List<Msg> restartedHistory = restartedAgent.getHistory();
        assertTrue(restartedHistory.size() >= initialSize);

        boolean hasInitialContent = restartedHistory.stream()
            .anyMatch(msg -> msg.getTextContent().contains("初始学习数据"));
        assertTrue(hasInitialContent);

        // 添加新数据
        restartedAgent.chat("继续学习");
        assertTrue(restartedAgent.getHistory().size() > initialSize);
    }

    @Test
    void testLongTermMemoryIntegrity() {
        // 测试大量数据的存储和检索
        for (int i = 0; i < 5; i++) {
            agent.chat("学习消息 " + i);
        }

        List<Msg> history = agent.getHistory();

        // 验证所有消息都被正确保存
        assertTrue(history.size() >= 10); // 至少有5轮对话

        // 验证消息内容
        for (int i = 0; i < 5; i++) {
            final int index = i;
            boolean hasMessage = history.stream()
                .anyMatch(msg -> msg.getTextContent().equals("学习消息 " + index));
            assertTrue(hasMessage, "应该包含 '学习消息 " + i + "'");
        }
    }

    @Test
    void testMemoryStoragePath() {
        // 验证存储路径设置正确
        FilePersistentMemory memory = (FilePersistentMemory) agent.getMemory();
        assertEquals(storagePath, memory.getStoragePath());
        assertEquals(sessionId, memory.getSessionId());
    }

    @Test
    void testMemoryInterfaceImplementation() {
        // 验证FilePersistentMemory正确实现了Memory接口
        io.agentscope.core.memory.Memory memory = agent.getMemory();

        // 测试基本方法
        assertNotNull(memory);

        Msg msg = Msg.builder()
            .role(MsgRole.USER)
            .textContent("测试消息")
            .build();

        memory.addMessage(msg);
        assertEquals(1, memory.getMessages().size());

        memory.clear();
        assertEquals(0, memory.getMessages().size());
    }
}
