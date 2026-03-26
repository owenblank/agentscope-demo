package com.paic.pafa.agentscope.agents.customerservice;

import com.paic.pafa.agentscope.agents.AgentFactory;
import com.paic.pafa.agentscope.rag.DashScopeEmbeddingService;
import com.paic.pafa.agentscope.rag.DocumentLoader;
import com.paic.pafa.agentscope.rag.customerservice.FAQKnowledge;
import com.paic.pafa.agentscope.rag.customerservice.ProductKnowledge;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.tool.Toolkit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.condition.EnabledIf;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 客服Agent RAG功能测试类
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@DisplayName("客服Agent RAG功能测试")
@EnabledIf("isApiKeyConfigured")
public class CustomerServiceAgentRAGTest {

    private CustomerServiceAgent agent;
    private DashScopeChatModel chatModel;

    @BeforeEach
    void setUp() {
        String apiKey = System.getenv("DASHSCOPE_API_KEY");
        if (apiKey != null && !apiKey.isEmpty()) {
            chatModel = DashScopeChatModel.builder()
                .apiKey(apiKey)
                .modelName("qwen-max")
                .build();

            // 创建带RAG的客服Agent
            InMemoryMemory memory = new InMemoryMemory();
            Toolkit toolkit = new Toolkit();
            toolkit.registerTool(new com.paic.pafa.agentscope.tool.TimeTool());
            toolkit.registerTool(new com.paic.pafa.agentscope.tool.CalculatorTool());
            toolkit.registerTool(new com.paic.pafa.agentscope.agents.customerservice.tools.CustomerServiceTool());

            com.paic.pafa.agentscope.rag.DashScopeEmbeddingService embeddingService =
                new com.paic.pafa.agentscope.rag.DashScopeEmbeddingService(apiKey);
            DocumentLoader documentLoader = new DocumentLoader();

            ProductKnowledge productKnowledge = new ProductKnowledge(
                embeddingService,
                documentLoader,
                "data/kb/customer-service/products.json"
            );

            FAQKnowledge faqKnowledge = new FAQKnowledge(
                embeddingService,
                documentLoader,
                "data/kb/customer-service/faq.json"
            );

            String systemPrompt = "你是一个专业的客服助手，使用知识库信息回答用户问题。";
            agent = new CustomerServiceAgent(systemPrompt, chatModel, memory, toolkit,
                productKnowledge, faqKnowledge);
        }
    }

    @Test
    @DisplayName("测试产品查询（RAG增强）")
    void testProductQueryWithRAG() {
        if (agent == null) {
            return;
        }

        String response = agent.chat("你们有什么蓝牙耳机？价格多少？");

        assertNotNull(response, "响应不应为null");
        assertFalse(response.isEmpty(), "响应不应为空");

        // 验证响应包含产品信息
        assertTrue(
            response.contains("耳机") || response.contains("蓝牙") || response.contains("299"),
            "响应应包含耳机相关信息"
        );

        System.out.println("产品查询响应:\n" + response);
    }

    @Test
    @DisplayName("测试FAQ查询（RAG增强）")
    void testFAQQueryWithRAG() {
        if (agent == null) {
            return;
        }

        String response = agent.chat("怎么退货？有什么政策？");

        assertNotNull(response, "响应不应为null");
        assertFalse(response.isEmpty(), "响应不应为空");

        // 验证响应包含退货政策信息
        assertTrue(
            response.contains("退货") || response.contains("7天") || response.contains("无理由"),
            "响应应包含退货政策相关信息"
        );

        System.out.println("FAQ查询响应:\n" + response);
    }

    @Test
    @DisplayName("测试物流咨询（RAG增强）")
    void testLogisticsQueryWithRAG() {
        if (agent == null) {
            return;
        }

        String response = agent.chat("你们发什么快递？几天能到？");

        assertNotNull(response, "响应不应为null");
        assertFalse(response.isEmpty(), "响应不应为空");

        System.out.println("物流咨询响应:\n" + response);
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
        assertTrue(stats.contains("产品知识库"), "应包含产品知识库信息");
        assertTrue(stats.contains("FAQ知识库"), "应包含FAQ知识库信息");

        System.out.println("RAG统计信息:\n" + stats);
    }

    @Test
    @DisplayName("测试多轮对话（RAG上下文）")
    void testMultiTurnConversationWithRAG() {
        if (agent == null) {
            return;
        }

        // 第一轮：询问产品
        String response1 = agent.chat("有什么电子产品推荐？");
        assertNotNull(response1, "第一轮响应不应为null");
        System.out.println("第一轮响应:\n" + response1);

        // 第二轮：基于前文询问
        String response2 = agent.chat("第一款的价格是多少？");
        assertNotNull(response2, "第二轮响应不应为null");
        System.out.println("第二轮响应:\n" + response2);

        // 第三轮：询问售后
        String response3 = agent.chat("如果质量问题能退货吗？");
        assertNotNull(response3, "第三轮响应不应为null");
        System.out.println("第三轮响应:\n" + response3);
    }

    static boolean isApiKeyConfigured() {
        String apiKey = System.getenv("DASHSCOPE_API_KEY");
        return apiKey != null && !apiKey.isEmpty() && !apiKey.equals("your-api-key");
    }
}
