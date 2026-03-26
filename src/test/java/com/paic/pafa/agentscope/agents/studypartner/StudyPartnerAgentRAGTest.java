package com.paic.pafa.agentscope.agents.studypartner;

import com.paic.pafa.agentscope.rag.DashScopeEmbeddingService;
import com.paic.pafa.agentscope.rag.DocumentLoader;
import com.paic.pafa.agentscope.rag.studypartner.SubjectKnowledge;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.tool.Toolkit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledIf;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 学习伴侣Agent RAG功能测试类
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@DisplayName("学习伴侣Agent RAG功能测试")
@EnabledIf("isApiKeyConfigured")
public class StudyPartnerAgentRAGTest {

    private StudyPartnerAgent agent;
    private DashScopeChatModel chatModel;

    @BeforeEach
    void setUp() {
        String apiKey = System.getenv("DASHSCOPE_API_KEY");
        if (apiKey != null && !apiKey.isEmpty()) {
            chatModel = DashScopeChatModel.builder()
                .apiKey(apiKey)
                .modelName("qwen-max")
                .build();

            // 创建带RAG的学习伴侣Agent
            InMemoryMemory memory = new InMemoryMemory();
            Toolkit toolkit = new Toolkit();
            toolkit.registerTool(new com.paic.pafa.agentscope.tool.TimeTool());
            toolkit.registerTool(new com.paic.pafa.agentscope.tool.CalculatorTool());
            toolkit.registerTool(new com.paic.pafa.agentscope.agents.studypartner.tools.StudyTool());

            com.paic.pafa.agentscope.rag.DashScopeEmbeddingService embeddingService =
                new com.paic.pafa.agentscope.rag.DashScopeEmbeddingService(apiKey);
            DocumentLoader documentLoader = new DocumentLoader();

            SubjectKnowledge subjectKnowledge = new SubjectKnowledge(
                embeddingService,
                documentLoader,
                "data/kb/study-partner"
            );

            String systemPrompt = "你是一个智能学习伴侣，使用知识库信息帮助学生理解知识。";
            agent = new StudyPartnerAgent(systemPrompt, chatModel, memory, toolkit, subjectKnowledge);
        }
    }

    @Test
    @DisplayName("测试数学知识点讲解（RAG增强）")
    void testMathExplanationWithRAG() {
        if (agent == null) {
            return;
        }

        String response = agent.chat("请解释一下二次函数的性质。");

        assertNotNull(response, "响应不应为null");
        assertFalse(response.isEmpty(), "响应不应为空");

        // 验证响应包含数学概念
        assertTrue(
            response.contains("二次函数") || response.contains("抛物线") ||
            response.contains("开口") || response.contains("对称轴"),
            "响应应包含二次函数相关概念"
        );

        System.out.println("数学讲解响应:\n" + response);
    }

    @Test
    @DisplayName("测试物理知识点讲解（RAG增强）")
    void testPhysicsExplanationWithRAG() {
        if (agent == null) {
            return;
        }

        String response = agent.chat("牛顿第二定律是什么？有什么应用？");

        assertNotNull(response, "响应不应为null");
        assertFalse(response.isEmpty(), "响应不应为空");

        // 验证响应包含物理概念
        assertTrue(
            response.contains("牛顿") || response.contains("F=ma") ||
            response.contains("加速度") || response.contains("力"),
            "响应应包含牛顿第二定律相关概念"
        );

        System.out.println("物理讲解响应:\n" + response);
    }

    @Test
    @DisplayName("测试练习题生成（RAG增强）")
    void testExerciseGenerationWithRAG() {
        if (agent == null) {
            return;
        }

        String response = agent.chat("给我出3道关于三角函数的练习题。");

        assertNotNull(response, "响应不应为null");
        assertFalse(response.isEmpty(), "响应不应为空");

        System.out.println("练习题生成响应:\n" + response);
    }

    @Test
    @DisplayName("测试知识点对比（RAG增强）")
    void testKnowledgeComparisonWithRAG() {
        if (agent == null) {
            return;
        }

        String response = agent.chat("等差数列和等比数列有什么区别？");

        assertNotNull(response, "响应不应为null");
        assertFalse(response.isEmpty(), "响应不应为空");

        // 验证响应包含数列概念
        assertTrue(
            response.contains("等差") || response.contains("等比") ||
            response.contains("数列") || response.contains("公差") || response.contains("公比"),
            "响应应包含数列相关概念"
        );

        System.out.println("知识点对比响应:\n" + response);
    }

    @Test
    @DisplayName("测试RAG统计信息")
    void testRAGStatistics() {
        if (agent == null) {
            return;
        }

        String stats = agent.getStatistics();

        assertNotNull(stats, "统计信息不应为null");
        assertTrue(stats.contains("RAG状态: 已启用"), "应显示RAG已启用");
        assertTrue(stats.contains("学科知识库"), "应包含学科知识库信息");

        System.out.println("RAG统计信息:\n" + stats);
    }

    @Test
    @DisplayName("测试学习建议（RAG增强）")
    void testStudyAdviceWithRAG() {
        if (agent == null) {
            return;
        }

        String response = agent.chat("我高二，想提高物理成绩，有什么建议？");

        assertNotNull(response, "响应不应为null");
        assertFalse(response.isEmpty(), "响应不应为空");

        System.out.println("学习建议响应:\n" + response);
    }

    @Test
    @DisplayName("测试多学科知识检索（RAG增强）")
    void testMultiSubjectRetrievalWithRAG() {
        if (agent == null) {
            return;
        }

        // 数学问题
        String response1 = agent.chat("导数的几何意义是什么？");
        assertNotNull(response1, "数学问题响应不应为null");
        System.out.println("数学问题响应:\n" + response1);

        // 物理问题
        String response2 = agent.chat("机械能守恒的条件是什么？");
        assertNotNull(response2, "物理问题响应不应为null");
        System.out.println("物理问题响应:\n" + response2);
    }

    static boolean isApiKeyConfigured() {
        String apiKey = System.getenv("DASHSCOPE_API_KEY");
        return apiKey != null && !apiKey.isEmpty() && !apiKey.equals("your-api-key");
    }
}
