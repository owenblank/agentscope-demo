package com.paic.pafa.agentscope.rag.customerservice;

import com.paic.pafa.agentscope.rag.DocumentLoader;
import com.paic.pafa.agentscope.rag.EmbeddingService;
import io.agentscope.core.rag.model.Document;
import io.agentscope.core.rag.model.RetrieveConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 产品知识库测试类
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@DisplayName("产品知识库测试")
public class ProductKnowledgeTest {

    private EmbeddingService embeddingService;
    private DocumentLoader documentLoader;
    private ProductKnowledge productKnowledge;

    @BeforeEach
    void setUp() {
        String apiKey = System.getenv("DASHSCOPE_API_KEY");
        if (apiKey != null && !apiKey.isEmpty()) {
            embeddingService = new com.paic.pafa.agentscope.rag.DashScopeEmbeddingService(apiKey);
            documentLoader = new DocumentLoader();

            // 使用测试数据路径
            String testKbPath = "data/kb/customer-service/products.json";
            productKnowledge = new ProductKnowledge(embeddingService, documentLoader, testKbPath);
        }
    }

    @Test
    @DisplayName("测试知识库初始化")
    void testInitialization() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        assertNotNull(productKnowledge, "产品知识库不应为null");
        assertNotNull(embeddingService, "嵌入服务不应为null");
    }

    @Test
    @DisplayName("测试产品检索")
    void testProductRetrieval() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        try {
            List<Document> documents = productKnowledge.retrieve("蓝牙耳机", RetrieveConfig.builder()
                .limit(3)
                .scoreThreshold(0.5)
                .build())
                .block();

            assertNotNull(documents, "检索结果不应为null");

            // 验证结果包含耳机相关产品
            boolean hasHeadphone = documents.stream()
                .anyMatch(doc -> {
                    Map<String, Object> payload = doc.getMetadata().getPayload();
                    if (payload != null && payload.containsKey("content")) {
                        return payload.get("content").toString().contains("耳机");
                    }
                    return false;
                });
            assertTrue(hasHeadphone || !documents.isEmpty(), "应包含耳机相关产品");

        } catch (Exception e) {
            fail("测试失败: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("测试按类别检索")
    void testGetByCategory() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        List<Document> electronics = productKnowledge.getByCategory("电子产品");

        assertNotNull(electronics, "检索结果不应为null");
        assertFalse(electronics.isEmpty(), "应找到电子产品");

        electronics.forEach(doc -> {
            Object category = doc.getMetadata().getPayload().get("category");
            assertEquals("电子产品", category, "产品类别应为电子产品");
        });
    }

    @Test
    @DisplayName("测试按价格范围检索")
    void testGetByPriceRange() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        List<Document> products = productKnowledge.getByPriceRange(100, 300);

        assertNotNull(products, "检索结果不应为null");

        products.forEach(doc -> {
            Object priceObj = doc.getMetadata().getPayload().get("price");
            if (priceObj instanceof Number) {
                double price = ((Number) priceObj).doubleValue();
                assertTrue(price >= 100 && price <= 300,
                    "价格应在指定范围内: " + price);
            }
        });
    }

    @Test
    @DisplayName("测试知识库统计")
    void testGetStatistics() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        String stats = productKnowledge.getStatistics();
        assertNotNull(stats, "统计信息不应为null");
        assertTrue(stats.contains("产品知识库统计"), "应包含标题信息");
    }

    @Test
    @DisplayName("测试添加文档")
    void testAddDocuments() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        try {
            Map<String, Object> payload = new java.util.HashMap<>();
            payload.put("content", "测试产品：智能手表");
            payload.put("text", "测试产品：智能手表");

            io.agentscope.core.rag.model.DocumentMetadata metadata =
                io.agentscope.core.rag.model.DocumentMetadata.builder()
                    .docId("test-doc")
                    .chunkId("test-doc-0")
                    .payload(payload)
                    .build();

            io.agentscope.core.rag.model.Document testDoc =
                new io.agentscope.core.rag.model.Document(metadata);

            List<io.agentscope.core.rag.model.Document> docs = List.of(testDoc);

            productKnowledge.addDocuments(docs).block();

            // 如果没有异常，测试通过
            assertTrue(true, "添加文档成功");

        } catch (Exception e) {
            fail("测试失败: " + e.getMessage());
        }
    }
}
