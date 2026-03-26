package com.paic.pafa.agentscope.rag;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * DashScope文本嵌入服务实现
 *
 * <p>使用阿里云DashScope API的文本嵌入服务（text-embedding-v2）。</p>
 *
 * <p>特性：</p>
 * <ul>
 *   <li>支持中文和英文文本嵌入</li>
 *   <li>返回1536维向量</li>
 *   <li>使用余弦相似度计算文本相似性</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@Component
public class DashScopeEmbeddingService implements EmbeddingService {
    private static final Logger log = LoggerFactory.getLogger(DashScopeEmbeddingService.class);

    private static final String API_URL =
        "https://dashscope.aliyuncs.com/api/v1/services/embeddings/text-embedding/text-embedding";
    private static final String MODEL = "text-embedding-v2";

    private final String apiKey;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    /**
     * 构造函数
     *
     * @param apiKey DashScope API密钥（从配置注入）
     */
    public DashScopeEmbeddingService(@Value("${dashscope.api-key}") String apiKey) {
        this.apiKey = apiKey;
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();

        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("your-api-key")) {
            log.warn("DashScope API密钥未配置，嵌入服务将无法正常工作");
        } else {
            log.info("DashScope嵌入服务初始化完成，模型: {}", MODEL);
        }
    }

    /**
     * 将文本转换为向量嵌入
     *
     * @param text 输入文本
     * @return 向量嵌入（1536维浮点数数组）
     * @throws RuntimeException 如果API调用失败
     */
    @Override
    public double[] embed(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("输入文本不能为空");
        }

        try {
            // 构建请求体
            String requestBody = buildRequestBody(text);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            // 发送请求
            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);
            String response = restTemplate.postForObject(API_URL, entity, String.class);

            // 解析响应
            return parseEmbedding(response);

        } catch (Exception e) {
            log.error("DashScope嵌入API调用失败: {}", e.getMessage(), e);
            throw new RuntimeException("文本嵌入失败: " + e.getMessage(), e);
        }
    }

    /**
     * 计算两个向量之间的余弦相似度
     *
     * @param v1 第一个向量
     * @param v2 第二个向量
     * @return 相似度值（0-1之间）
     * @throws IllegalArgumentException 如果向量维度不同
     */
    @Override
    public double similarity(double[] v1, double[] v2) {
        if (v1.length != v2.length) {
            throw new IllegalArgumentException("向量维度必须相同: v1=" + v1.length + ", v2=" + v2.length);
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < v1.length; i++) {
            dotProduct += v1[i] * v2[i];
            norm1 += v1[i] * v1[i];
            norm2 += v2[i] * v2[i];
        }

        double denominator = Math.sqrt(norm1) * Math.sqrt(norm2);
        if (denominator == 0) {
            return 0.0;
        }

        return dotProduct / denominator;
    }

    /**
     * 构建API请求体
     *
     * @param text 输入文本
     * @return JSON格式的请求体
     */
    private String buildRequestBody(String text) {
        // 转义文本中的特殊字符
        String escapedText = text.replace("\\", "\\\\")
                                  .replace("\"", "\\\"")
                                  .replace("\n", "\\n")
                                  .replace("\r", "\\r")
                                  .replace("\t", "\\t");

        return String.format(
            "{\"model\":\"%s\",\"input\":{\"texts\":[\"%s\"]}}",
            MODEL, escapedText
        );
    }

    /**
     * 解析API响应，提取向量嵌入
     *
     * @param response API响应JSON字符串
     * @return 向量嵌入数组
     * @throws Exception 如果解析失败
     */
    private double[] parseEmbedding(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);

        // 检查是否有错误
        if (root.has("code") && !root.path("code").asText().isEmpty()) {
            String message = root.path("message").asText();
            throw new RuntimeException("DashScope API错误: " + message);
        }

        // 提取嵌入向量
        JsonNode output = root.path("output");
        JsonNode embeddings = output.path("embeddings");

        if (!embeddings.isArray() || embeddings.size() == 0) {
            throw new RuntimeException("API响应中没有嵌入向量");
        }

        JsonNode embedding = embeddings.get(0);
        JsonNode embeddingArray = embedding.path("embedding");

        if (!embeddingArray.isArray()) {
            throw new RuntimeException("嵌入向量格式错误");
        }

        // 转换为double数组
        double[] vector = new double[embeddingArray.size()];
        for (int i = 0; i < embeddingArray.size(); i++) {
            vector[i] = embeddingArray.get(i).asDouble();
        }

        log.debug("成功解析嵌入向量，维度: {}", vector.length);
        return vector;
    }

    /**
     * 获取嵌入向量维度
     *
     * @return 向量维度（text-embedding-v2为1536）
     */
    public int getEmbeddingDimension() {
        return 1536; // text-embedding-v2的向量维度
    }

    /**
     * 检查API密钥是否已配置
     *
     * @return 如果API密钥已配置返回true
     */
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty() && !apiKey.equals("your-api-key");
    }
}
