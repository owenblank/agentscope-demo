package com.paic.pafa.agentscope.rag;

/**
 * 文本嵌入服务接口
 *
 * <p>提供文本向量嵌入功能，用于RAG知识库的相似度检索。</p>
 *
 * <p>功能：</p>
 * <ul>
 *   <li>将文本转换为向量嵌入（embedding）</li>
 *   <li>计算两个向量之间的余弦相似度</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public interface EmbeddingService {

    /**
     * 将文本转换为向量嵌入
     *
     * @param text 输入文本
     * @return 向量嵌入（浮点数数组）
     */
    double[] embed(String text);

    /**
     * 计算两个向量之间的余弦相似度
     *
     * @param v1 第一个向量
     * @param v2 第二个向量
     * @return 相似度值（0-1之间，1表示完全相同）
     */
    double similarity(double[] v1, double[] v2);

    /**
     * 批量将文本转换为向量嵌入
     *
     * @param texts 输入文本列表
     * @return 向量嵌入列表
     */
    default double[][] embedBatch(String[] texts) {
        double[][] embeddings = new double[texts.length][];
        for (int i = 0; i < texts.length; i++) {
            embeddings[i] = embed(texts[i]);
        }
        return embeddings;
    }
}
