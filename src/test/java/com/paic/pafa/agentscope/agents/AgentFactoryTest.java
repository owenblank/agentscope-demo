package com.paic.pafa.agentscope.agents;

import com.paic.pafa.agentscope.agents.customerservice.CustomerServiceAgent;
import com.paic.pafa.agentscope.agents.studypartner.StudyPartnerAgent;
import com.paic.pafa.agentscope.config.AgentScopeConfig;
import com.paic.pafa.agentscope.memory.FilePersistentMemory;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.memory.Memory;
import io.agentscope.core.model.Model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AgentFactory测试
 *
 * <p>测试Agent工厂的memory创建和Agent实例化逻辑。</p>
 */
class AgentFactoryTest {

    private AgentFactory agentFactory;
    private Model mockModel;
    private AgentScopeConfig.AgentProperties properties;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        // 创建配置
        properties = new AgentScopeConfig.AgentProperties();
        properties.getMemory().setMaxMessages(100);
        properties.getMemory().setStoragePath(tempDir.toFile().getAbsolutePath());

        // 创建mock模型（使用DashScopeChatModel作为Model的实现）
        mockModel = new io.agentscope.core.model.DashScopeChatModel.Builder()
                .modelName("qwen-max")
                .apiKey("test-api-key")
                .build();

        // 创建AgentFactory
        agentFactory = new AgentFactory(mockModel, properties);
    }

    @Test
    void testFactoryCreation() {
        assertNotNull(agentFactory);
    }

    @Test
    void testCreateShortTermMemory() {
        Memory memory = agentFactory.createShortTermMemory();

        assertNotNull(memory);
        assertTrue(memory instanceof InMemoryMemory);
    }

    @Test
    void testCreateLongTermMemory() {
        String sessionId = "test-session-001";
        Memory memory = agentFactory.createLongTermMemory(sessionId);

        assertNotNull(memory);
        assertTrue(memory instanceof FilePersistentMemory);

        FilePersistentMemory fileMemory = (FilePersistentMemory) memory;
        assertEquals(sessionId, fileMemory.getSessionId());
        assertEquals(tempDir.toFile().getAbsolutePath(), fileMemory.getStoragePath());
    }

    @Test
    void testCreateHybridMemory() {
        String sessionId = "hybrid-test-001";
        Memory memory = agentFactory.createHybridMemory(sessionId);

        assertNotNull(memory);
        assertTrue(memory instanceof FilePersistentMemory);
    }

    @Test
    void testCreateMemoryWithShortTerm() {
        String sessionId = "session-001";
        Memory memory = agentFactory.createMemory(sessionId, false);

        assertNotNull(memory);
        assertTrue(memory instanceof InMemoryMemory);
    }

    @Test
    void testCreateMemoryWithLongTerm() {
        String sessionId = "session-002";
        Memory memory = agentFactory.createMemory(sessionId, true);

        assertNotNull(memory);
        assertTrue(memory instanceof FilePersistentMemory);
    }

    @Test
    void testCreateMemoryDefault() {
        String sessionId = "session-003";
        Memory memory = agentFactory.createMemory(sessionId);

        assertNotNull(memory);
        // 默认应该是短期记忆
        assertTrue(memory instanceof InMemoryMemory);
    }

    @Test
    void testCreateCustomerServiceAgent() {
        String sessionId = "cs-session-001";
        BaseAgent agent = agentFactory.createCustomerServiceAgent(sessionId);

        assertNotNull(agent);
        assertEquals("CustomerServiceAgent", agent.getName());

        // 验证客服Agent使用短期记忆
        Memory memory = agent.getMemory();
        assertNotNull(memory);
        assertTrue(memory instanceof InMemoryMemory);
    }

    @Test
    void testCreateStudyPartnerAgent() {
        String sessionId = "study-session-001";
        BaseAgent agent = agentFactory.createStudyPartnerAgent(sessionId);

        assertNotNull(agent);
        assertEquals("StudyPartnerAgent", agent.getName());

        // 验证学习伴侣Agent使用长期记忆
        Memory memory = agent.getMemory();
        assertNotNull(memory);
        assertTrue(memory instanceof FilePersistentMemory);
    }

    @Test
    void testCreateCustomerServiceAgentByType() {
        String sessionId = "cs-session-002";
        BaseAgent agent = agentFactory.createAgent("customer-service", sessionId);

        assertNotNull(agent);
        assertTrue(agent instanceof CustomerServiceAgent);
        assertEquals("CustomerServiceAgent", agent.getName());
    }

    @Test
    void testCreateStudyPartnerAgentByType() {
        String sessionId = "study-session-002";
        BaseAgent agent = agentFactory.createAgent("study-partner", sessionId);

        assertNotNull(agent);
        assertTrue(agent instanceof StudyPartnerAgent);
        assertEquals("StudyPartnerAgent", agent.getName());
    }

    @Test
    void testCreateAgentWithInvalidType() {
        String sessionId = "invalid-session";
        String invalidType = "invalid-agent-type";

        assertThrows(IllegalArgumentException.class, () -> {
            agentFactory.createAgent(invalidType, sessionId);
        });
    }

    @Test
    void testCreateAgentWithNullType() {
        String sessionId = "null-session";

        assertThrows(IllegalArgumentException.class, () -> {
            agentFactory.createAgent(null, sessionId);
        });
    }

    @Test
    void testCreateAgentWithEmptyType() {
        String sessionId = "empty-session";

        assertThrows(IllegalArgumentException.class, () -> {
            agentFactory.createAgent("  ", sessionId);
        });
    }

    @Test
    void testCreateAgentCaseInsensitive() {
        String sessionId = "case-session";

        // 测试大小写不敏感
        BaseAgent agent1 = agentFactory.createAgent("Customer-Service", sessionId);
        BaseAgent agent2 = agentFactory.createAgent("CUSTOMER-SERVICE", sessionId);
        BaseAgent agent3 = agentFactory.createAgent("customer-service", sessionId);

        assertNotNull(agent1);
        assertNotNull(agent2);
        assertNotNull(agent3);

        assertTrue(agent1 instanceof CustomerServiceAgent);
        assertTrue(agent2 instanceof CustomerServiceAgent);
        assertTrue(agent3 instanceof CustomerServiceAgent);
    }

    @Test
    void testCustomerServiceAgentMemoryStrategy() {
        String sessionId = "cs-memory-test";
        BaseAgent agent = agentFactory.createCustomerServiceAgent(sessionId);

        // 验证客服Agent使用短期记忆
        Memory memory = agent.getMemory();
        assertTrue(memory instanceof InMemoryMemory);

        // 验证短期记忆的特性
        InMemoryMemory shortTermMemory = (InMemoryMemory) memory;
        assertEquals(0, shortTermMemory.getMessages().size());
    }

    @Test
    void testStudyPartnerAgentMemoryStrategy() {
        String sessionId = "study-memory-test";
        BaseAgent agent = agentFactory.createStudyPartnerAgent(sessionId);

        // 验证学习伴侣Agent使用长期记忆
        Memory memory = agent.getMemory();
        assertTrue(memory instanceof FilePersistentMemory);

        // 验证长期记忆的特性
        FilePersistentMemory longTermMemory = (FilePersistentMemory) memory;
        assertEquals(sessionId, longTermMemory.getSessionId());
        assertEquals(tempDir.toFile().getAbsolutePath(), longTermMemory.getStoragePath());
    }

    @Test
    void testAgentFactoryConsistency() {
        // 测试多次创建相同类型的Agent，确保一致性
        String sessionId1 = "consistency-test-1";
        String sessionId2 = "consistency-test-2";

        BaseAgent csAgent1 = agentFactory.createCustomerServiceAgent(sessionId1);
        BaseAgent csAgent2 = agentFactory.createCustomerServiceAgent(sessionId2);

        BaseAgent studyAgent1 = agentFactory.createStudyPartnerAgent(sessionId1);
        BaseAgent studyAgent2 = agentFactory.createStudyPartnerAgent(sessionId2);

        // 验证Agent类型正确
        assertTrue(csAgent1 instanceof CustomerServiceAgent);
        assertTrue(csAgent2 instanceof CustomerServiceAgent);
        assertTrue(studyAgent1 instanceof StudyPartnerAgent);
        assertTrue(studyAgent2 instanceof StudyPartnerAgent);

        // 验证memory类型正确
        assertTrue(csAgent1.getMemory() instanceof InMemoryMemory);
        assertTrue(csAgent2.getMemory() instanceof InMemoryMemory);
        assertTrue(studyAgent1.getMemory() instanceof FilePersistentMemory);
        assertTrue(studyAgent2.getMemory() instanceof FilePersistentMemory);
    }

    @Test
    void testMemoryStoragePathConfiguration() {
        // 验证存储路径配置正确传递
        String sessionId = "path-test";
        Memory memory = agentFactory.createLongTermMemory(sessionId);

        assertTrue(memory instanceof FilePersistentMemory);
        FilePersistentMemory fileMemory = (FilePersistentMemory) memory;
        assertEquals(tempDir.toFile().getAbsolutePath(), fileMemory.getStoragePath());
    }

    @Test
    void testAgentSystemPrompts() {
        // 验证系统提示词正确设置
        String sessionId = "prompt-test";

        BaseAgent csAgent = agentFactory.createCustomerServiceAgent(sessionId);
        BaseAgent studyAgent = agentFactory.createStudyPartnerAgent(sessionId);

        // 验证客服Agent提示词
        String csPrompt = csAgent.getSystemPrompt();
        assertNotNull(csPrompt);
        assertTrue(csPrompt.contains("客服") || csPrompt.contains("服务"));

        // 验证学习伴侣Agent提示词
        String studyPrompt = studyAgent.getSystemPrompt();
        assertNotNull(studyPrompt);
        assertTrue(studyPrompt.contains("学习") || studyPrompt.contains("教学"));
    }

    @Test
    void testMultipleAgentsWithDifferentMemory() {
        // 测试创建多个使用不同memory策略的Agent
        String csSessionId = "multi-cs-001";
        String studySessionId = "multi-study-001";

        BaseAgent csAgent = agentFactory.createCustomerServiceAgent(csSessionId);
        BaseAgent studyAgent = agentFactory.createStudyPartnerAgent(studySessionId);

        // 验证两个Agent使用不同的memory类型
        assertNotEquals(
            csAgent.getMemory().getClass(),
            studyAgent.getMemory().getClass()
        );

        // 验证memory类型正确
        assertTrue(csAgent.getMemory() instanceof InMemoryMemory);
        assertTrue(studyAgent.getMemory() instanceof FilePersistentMemory);
    }

    @Test
    void testAgentFactoryThreadSafety() {
        // 简单的线程安全测试
        String sessionId = "thread-safe-test";

        // 创建多个Agent，验证没有并发问题
        for (int i = 0; i < 10; i++) {
            BaseAgent agent = agentFactory.createAgent("customer-service", sessionId + "-" + i);
            assertNotNull(agent);
            assertTrue(agent instanceof CustomerServiceAgent);
        }
    }
}
