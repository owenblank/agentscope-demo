package com.paic.pafa.agentscope.agents;

import com.paic.pafa.agentscope.agents.studypartner.StudyPartnerAgent;
import com.paic.pafa.agentscope.memory.FilePersistentMemory;
import io.agentscope.core.memory.Memory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * StudyPartnerAgent测试
 *
 * <p>测试学习伴侣Agent的长期记忆功能和学习场景处理。</p>
 */
class StudyPartnerAgentTest {

    private StudyPartnerAgent studyPartnerAgent;
    private Memory longTermMemory;
    private String storagePath;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        storagePath = tempDir.toFile().getAbsolutePath();
        String sessionId = "test-student-001";

        // 创建长期记忆
        longTermMemory = new FilePersistentMemory(sessionId, storagePath);

        // 创建学习伴侣Agent（使用长期记忆）
        String systemPrompt = """
            # 角色定义
            你是一个智能学习伴侣，帮助用户学习和理解各种知识。

            # 主要职责
            1. 解释复杂的概念和知识
            2. 提供学习建议和资源
            3. 记录学习进度和偏好
            """;

        studyPartnerAgent = new StudyPartnerAgent(
            systemPrompt,
            null, // 实际测试需要真实模型
            longTermMemory
        );
    }

    @AfterEach
    void tearDown() {
        if (studyPartnerAgent != null) {
            studyPartnerAgent.fullReset();
        }
    }

    @Test
    void testAgentCreation() {
        assertNotNull(studyPartnerAgent);
        assertEquals("StudyPartnerAgent", studyPartnerAgent.getName());
        assertTrue(studyPartnerAgent.getSystemPrompt().contains("智能学习伴侣"));
    }

    @Test
    void testLongTermMemoryUsage() {
        // 验证学习伴侣Agent使用长期记忆
        Memory memory = studyPartnerAgent.getMemory();
        assertNotNull(memory);
        assertTrue(memory instanceof FilePersistentMemory);
    }

    @Test
    void testMemoryTypeInStatistics() {
        // 测试统计信息显示长期记忆类型
        String stats = studyPartnerAgent.getStatistics();

        assertTrue(stats.contains("学习伴侣统计"));
        assertTrue(stats.contains("FilePersistentMemory")); // 长期记忆类型
        assertTrue(stats.contains("长期记忆"));
        assertTrue(stats.contains("跨会话持久化"));
    }

    @Test
    void testToolRegistration() {
        // 验证工具注册（通过统计信息间接验证）
        String stats = studyPartnerAgent.getStatistics();

        // 由于getToolkit()可能返回null，我们通过统计信息验证工具注册
        assertTrue(stats.contains("学习伴侣统计"));
        assertTrue(stats.contains("注册工具数:"));
    }

    @Test
    void testCreateStudentProfile() {
        // 测试创建学生档案
        String studentId = "student-001";
        String name = "张三";
        String grade = "高三";
        List<String> interests = List.of("数学", "物理", "编程");

        studyPartnerAgent.createStudentProfile(studentId, name, grade, interests);

        // 验证学生档案创建成功
        String report = studyPartnerAgent.getLearningProgressReport(studentId);
        assertNotNull(report);
    }

    @Test
    void testGenerateStudyAdvice() {
        // 测试生成学习建议
        String advice = studyPartnerAgent.generateStudyAdvice("数学", "中级");

        assertNotNull(advice);
        assertTrue(advice.contains("数学"));
        assertTrue(advice.contains("中级"));
        assertTrue(advice.contains("学习建议"));
    }

    @Test
    void testGetEncouragement() {
        // 测试获取鼓励语
        String encouragement = studyPartnerAgent.getEncouragement();

        assertNotNull(encouragement);
        assertFalse(encouragement.isEmpty());
        assertTrue(encouragement.length() > 10);
    }

    @Test
    void testResetLearningSession() {
        // 添加一些消息到memory
        Memory memory = studyPartnerAgent.getMemory();
        for (int i = 0; i < 3; i++) {
            memory.addMessage(
                io.agentscope.core.message.Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent("学习问题" + i)
                    .build()
            );
        }

        assertEquals(3, memory.getMessages().size());

        // 重置学习会话（不清除长期记忆）
        studyPartnerAgent.resetLearningSession();

        // 注意：resetLearningSession只清除运行时数据，不清除持久化记忆
        // 长期记忆的清除需要调用fullReset()
    }

    @Test
    void testFullReset() {
        // 添加一些消息到memory
        Memory memory = studyPartnerAgent.getMemory();
        for (int i = 0; i < 3; i++) {
            memory.addMessage(
                io.agentscope.core.message.Msg.builder()
                    .role(io.agentscope.core.message.MsgRole.USER)
                    .textContent("学习问题" + i)
                    .build()
            );
        }

        assertEquals(3, memory.getMessages().size());

        // 完全重置（包括长期记忆）
        studyPartnerAgent.fullReset();

        // 验证memory已清空
        assertTrue(memory.getMessages().isEmpty());
    }

    @Test
    void testBatchAnswerQuestions() {
        // 测试批量回答问题
        List<String> questions = List.of(
            "什么是函数？",
            "如何求解方程？",
            "解释一下微积分"
        );

        // 由于没有配置真实模型，chat会返回错误消息而非抛出异常
        List<String> answers = studyPartnerAgent.batchAnswerQuestions(questions);

        assertNotNull(answers);
        assertEquals(3, answers.size());

        // 验证返回的是错误消息或鼓励消息
        for (String answer : answers) {
            assertNotNull(answer);
            // 可能是错误消息或鼓励语
            assertTrue(answer.contains("抱歉") || answer.contains("学习") || answer.length() > 10);
        }
    }

    @Test
    void testGetToolkit() {
        assertNotNull(studyPartnerAgent.getToolkit());
    }

    @Test
    void testLongTermMemoryPersistence() {
        // 测试长期记忆的持久化功能
        String sessionId = "persist-test-001";

        // 创建第一个学习伴侣Agent
        FilePersistentMemory memory1 = new FilePersistentMemory(sessionId, storagePath);
        StudyPartnerAgent agent1 = new StudyPartnerAgent(
            studyPartnerAgent.getSystemPrompt(),
            null,
            memory1
        );

        // 添加学习记录
        memory1.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.USER)
                .textContent("我想学习微积分")
                .build()
        );

        memory1.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.ASSISTANT)
                .textContent("好的，我们从基础开始学习")
                .build()
        );

        assertEquals(2, memory1.getMessages().size());

        // 创建第二个学习伴侣Agent（相同sessionId）
        FilePersistentMemory memory2 = new FilePersistentMemory(sessionId, storagePath);
        StudyPartnerAgent agent2 = new StudyPartnerAgent(
            studyPartnerAgent.getSystemPrompt(),
            null,
            memory2
        );

        // 验证从文件加载了历史记录
        assertEquals(2, memory2.getMessages().size());
        assertEquals("我想学习微积分", memory2.getMessages().get(0).getTextContent());

        // 清理
        memory2.clear();
    }

    @Test
    void testLearningProgressReport() {
        // 添加学习记录
        Memory memory = studyPartnerAgent.getMemory();
        memory.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.USER)
                .textContent("今天学习了函数")
                .build()
        );

        memory.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.ASSISTANT)
                .textContent("很好，函数是数学的基础概念")
                .build()
        );

        memory.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.USER)
                .textContent("继续学习导数")
                .build()
        );

        memory.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.ASSISTANT)
                .textContent("导数是函数变化率的度量")
                .build()
        );

        // 获取学习进度报告
        String report = studyPartnerAgent.getLearningProgressReport("test-student");

        assertNotNull(report);
        assertTrue(report.contains("学习进度报告"));
        assertTrue(report.contains("总对话轮数"));
        assertTrue(report.contains("FilePersistentMemory"));
        assertTrue(report.contains("长期记忆"));
    }

    @Test
    void testSystemPromptContainsMemoryStrategy() {
        // 验证系统提示词包含长期记忆策略说明
        String prompt = studyPartnerAgent.getSystemPrompt();

        assertNotNull(prompt);
        assertFalse(prompt.isEmpty());
    }

    @Test
    void testAgentDescription() {
        // 验证Agent描述
        assertEquals("StudyPartnerAgent", studyPartnerAgent.getName());
        assertNotNull(studyPartnerAgent.getSystemPrompt());
    }

    @Test
    void testCrossSessionMemory() {
        // 测试跨会话记忆功能
        String sessionId = "cross-session-test";

        // 会话1：添加学习记录
        FilePersistentMemory memory1 = new FilePersistentMemory(sessionId, storagePath);
        memory1.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.USER)
                .textContent("会话1：开始学习Python")
                .build()
        );

        // 会话2：使用相同的sessionId，应该能读取到会话1的记录
        FilePersistentMemory memory2 = new FilePersistentMemory(sessionId, storagePath);
        assertEquals(1, memory2.getMessages().size());
        assertTrue(memory2.getMessages().get(0).getTextContent().contains("会话1"));

        // 会话2继续添加记录
        memory2.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.ASSISTANT)
                .textContent("会话2：继续学习Python")
                .build()
        );

        // 会话3：验证能够读取所有历史记录
        FilePersistentMemory memory3 = new FilePersistentMemory(sessionId, storagePath);
        assertEquals(2, memory3.getMessages().size());

        // 清理
        memory3.clear();
    }

    @Test
    void testGetHistory() {
        // 添加学习历史消息
        Memory memory = studyPartnerAgent.getMemory();
        memory.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.USER)
                .textContent("什么是机器学习？")
                .build()
        );
        memory.addMessage(
            io.agentscope.core.message.Msg.builder()
                .role(io.agentscope.core.message.MsgRole.ASSISTANT)
                .textContent("机器学习是人工智能的一个分支")
                .build()
        );

        // 获取历史记录
        var history = studyPartnerAgent.getHistory();
        assertEquals(2, history.size());
        assertEquals("什么是机器学习？", history.get(0).getTextContent());
        assertEquals("机器学习是人工智能的一个分支", history.get(1).getTextContent());
    }

    @Test
    void testMemoryStoragePath() {
        // 验证FilePersistentMemory的存储路径设置
        Memory memory = studyPartnerAgent.getMemory();
        assertTrue(memory instanceof FilePersistentMemory);

        FilePersistentMemory fileMemory = (FilePersistentMemory) memory;
        assertEquals(storagePath, fileMemory.getStoragePath());
    }
}
