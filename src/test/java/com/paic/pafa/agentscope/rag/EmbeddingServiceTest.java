package com.paic.pafa.agentscope.rag;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 嵌入服务测试类
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@DisplayName("嵌入服务测试")
public class EmbeddingServiceTest {

    private EmbeddingService embeddingService;

    @BeforeEach
    void setUp() {
        // 注意：实际测试需要配置有效的DASHSCOPE_API_KEY
        String apiKey = System.getenv("DASHSCOPE_API_KEY");
        if (apiKey != null && !apiKey.isEmpty()) {
            embeddingService = new DashScopeEmbeddingService(apiKey);
        }
    }

    @Test
    @DisplayName("测试文本嵌入")
    void testEmbedding() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        String text = "这是一个测试文本";
        double[] embedding = embeddingService.embed(text);

        assertNotNull(embedding, "嵌入向量不应为null");
        assertTrue(embedding.length > 0, "嵌入向量维度应大于0");
        assertEquals(1536, embedding.length, "text-embedding-v2的向量维度应为1536");
    }

    @Test
    @DisplayName("测试相似度计算")
    void testSimilarity() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        String text1 = "这是一个测试文本";
        String text2 = "这是一个测试文本";
        String text3 = "完全不同的内容";

        double[] emb1 = embeddingService.embed(text1);
        double[] emb2 = embeddingService.embed(text2);
        double[] emb3 = embeddingService.embed(text3);

        // 相同文本的相似度应该接近1
        double sim12 = embeddingService.similarity(emb1, emb2);
        assertTrue(sim12 > 0.99, "相同文本的相似度应接近1");

        // 不同文本的相似度应该较低
        double sim13 = embeddingService.similarity(emb1, emb3);
        assertTrue(sim13 < 0.9, "不同文本的相似度应较低");
    }

    @Test
    @DisplayName("测试批量嵌入")
    void testBatchEmbedding() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        String[] texts = {"文本1", "文本2", "文本3"};
        double[][] embeddings = embeddingService.embedBatch(texts);

        assertNotNull(embeddings, "批量嵌入不应为null");
        assertEquals(texts.length, embeddings.length, "嵌入数量应与文本数量相同");

        for (double[] emb : embeddings) {
            assertEquals(1536, emb.length, "每个向量维度应为1536");
        }
    }

    @Test
    @DisplayName("测试余弦相似度边界条件")
    void testSimilarityBoundaryConditions() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        double[] v1 = {1.0, 0.0, 0.0};
        double[] v2 = {0.0, 1.0, 0.0};
        double[] v3 = {1.0, 0.0, 0.0};

        // 垂直向量的相似度应为0
        double sim12 = embeddingService.similarity(v1, v2);
        assertEquals(0.0, sim12, 0.001, "垂直向量的相似度应为0");

        // 相同向量的相似度应为1
        double sim13 = embeddingService.similarity(v1, v3);
        assertEquals(1.0, sim13, 0.001, "相同向量的相似度应为1");
    }

    @Test
    @DisplayName("测试向量维度不一致")
    void testDifferentDimensions() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        double[] v1 = {1.0, 2.0};
        double[] v2 = {1.0, 2.0, 3.0};

        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.similarity(v1, v2);
        }, "向量维度不一致时应抛出异常");
    }

    @Test
    @DisplayName("测试空文本处理")
    void testEmptyText() {
        if (embeddingService == null) {
            System.out.println("跳过测试：未配置DASHSCOPE_API_KEY");
            return;
        }

        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.embed("");
        }, "空文本应抛出异常");

        assertThrows(IllegalArgumentException.class, () -> {
            embeddingService.embed(null);
        }, "null文本应抛出异常");
    }
}
