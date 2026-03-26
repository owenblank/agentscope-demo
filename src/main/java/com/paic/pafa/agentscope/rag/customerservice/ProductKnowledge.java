package com.paic.pafa.agentscope.rag.customerservice;

import com.paic.pafa.agentscope.rag.DocumentLoader;
import com.paic.pafa.agentscope.rag.EmbeddingService;
import io.agentscope.core.rag.Knowledge;
import io.agentscope.core.rag.model.Document;
import io.agentscope.core.rag.model.RetrieveConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 产品知识库
 *
 * <p>实现Knowledge接口，提供产品信息的向量检索功能。</p>
 *
 * <p>功能：</p>
 * <ul>
 *   <li>加载产品信息文档（JSON格式）</li>
 *   <li>使用DashScope Embedding API向量化</li>
 *   <li>基于向量相似度检索相关产品</li>
 *   <li>支持按类别、价格范围过滤</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class ProductKnowledge implements Knowledge {
    private static final Logger log = LoggerFactory.getLogger(ProductKnowledge.class);

    private final EmbeddingService embeddingService;
    private final DocumentLoader documentLoader;
    private final String dataPath;

    // 内存索引：存储所有产品的文档和向量
    private final ConcurrentHashMap<String, ProductDocument> productIndex;

    /**
     * 产品文档包装类
     */
    private static class ProductDocument {
        Document document;
        double[] embedding;

        ProductDocument(Document doc, double[] emb) {
            this.document = doc;
            this.embedding = emb;
        }
    }

    /**
     * 构造函数
     *
     * @param embeddingService 嵌入服务
     * @param documentLoader 文档加载器
     * @param dataPath 知识库数据路径
     */
    public ProductKnowledge(EmbeddingService embeddingService,
                           DocumentLoader documentLoader,
                           String dataPath) {
        this.embeddingService = embeddingService;
        this.documentLoader = documentLoader;
        this.dataPath = dataPath;
        this.productIndex = new ConcurrentHashMap<>();
    }

    /**
     * 初始化知识库（PostConstruct自动调用）
     */
    @PostConstruct
    public void initialize() {
        if (dataPath == null || dataPath.isEmpty()) {
            log.warn("产品知识库数据路径未配置，跳过初始化");
            return;
        }

        try {
            log.info("开始初始化产品知识库: {}", dataPath);

            // 加载文档
            List<Document> documents = documentLoader.loadFromJson(dataPath);

            if (documents.isEmpty()) {
                log.warn("产品知识库为空: {}", dataPath);
                return;
            }

            // 向量化并建立索引
            indexDocuments(documents);

            log.info("产品知识库初始化完成，已索引{}个产品", productIndex.size());

        } catch (IOException e) {
            log.error("初始化产品知识库失败: {} - {}", dataPath, e.getMessage(), e);
        }
    }

    /**
     * 销毁知识库
     */
    @PreDestroy
    public void destroy() {
        log.info("销毁产品知识库，释放资源");
        productIndex.clear();
    }

    /**
     * 添加文档到知识库
     *
     * @param documents 文档列表
     * @return 完成信号
     */
    @Override
    public reactor.core.publisher.Mono<Void> addDocuments(List<Document> documents) {
        return reactor.core.publisher.Mono.fromRunnable(() -> {
            indexDocuments(documents);
            log.info("添加了{}个产品文档到知识库", documents.size());
        });
    }

    /**
     * 检索相关产品
     *
     * @param query 查询文本
     * @param config 检索配置
     * @return 相关文档列表
     */
    @Override
    public reactor.core.publisher.Mono<List<Document>> retrieve(String query, RetrieveConfig config) {
        return reactor.core.publisher.Mono.fromSupplier(() -> {
            try {
                // 向量化查询
                double[] queryEmbedding = embeddingService.embed(query);

                // 计算相似度并排序
                int limit = config != null ? config.getLimit() : 5;
                double threshold = config != null ? config.getScoreThreshold() : 0.6;

                List<Document> results = productIndex.values().stream()
                    .map(prodDoc -> {
                        double score = embeddingService.similarity(queryEmbedding, prodDoc.embedding);
                        prodDoc.document.setScore(score);
                        return prodDoc.document;
                    })
                    .filter(doc -> doc.getScore() >= threshold)
                    .sorted(Comparator.comparingDouble(Document::getScore).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());

                log.debug("产品检索: 查询='{}', 结果数={}, 阈值={}",
                    query, results.size(), threshold);

                return results;

            } catch (Exception e) {
                log.error("产品检索失败: {} - {}", query, e.getMessage(), e);
                return new ArrayList<>();
            }
        });
    }

    /**
     * 索引文档（向量化并存储）
     *
     * @param documents 文档列表
     */
    private void indexDocuments(List<Document> documents) {
        for (Document doc : documents) {
            try {
                // 向量化文档内容
                String content = doc.getMetadata().getContentText();
                double[] embedding = embeddingService.embed(content);

                // 存储到索引
                String chunkId = doc.getMetadata().getChunkId();
                productIndex.put(chunkId, new ProductDocument(doc, embedding));

            } catch (Exception e) {
                log.warn("索引文档失败: {} - {}", doc.getMetadata().getChunkId(), e.getMessage());
            }
        }
    }

    /**
     * 按类别检索产品
     *
     * @param category 产品类别
     * @return 该类别的所有产品
     */
    public List<Document> getByCategory(String category) {
        return productIndex.values().stream()
            .filter(prodDoc -> {
                Object cat = prodDoc.document.getMetadata().getPayload().get("category");
                return category.equals(cat);
            })
            .map(prodDoc -> prodDoc.document)
            .collect(Collectors.toList());
    }

    /**
     * 按价格范围检索产品
     *
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @return 价格范围内的产品
     */
    public List<Document> getByPriceRange(double minPrice, double maxPrice) {
        return productIndex.values().stream()
            .filter(prodDoc -> {
                Object priceObj = prodDoc.document.getMetadata().getPayload().get("price");
                if (priceObj instanceof Number) {
                    double price = ((Number) priceObj).doubleValue();
                    return price >= minPrice && price <= maxPrice;
                }
                return false;
            })
            .map(prodDoc -> prodDoc.document)
            .collect(Collectors.toList());
    }

    /**
     * 获取知识库统计信息
     *
     * @return 统计信息字符串
     */
    public String getStatistics() {
        return String.format(
            "产品知识库统计:\n" +
            "- 产品总数: %d\n" +
            "- 数据路径: %s\n" +
            "- 索引状态: %s",
            productIndex.size(),
            dataPath != null ? dataPath : "未配置",
            productIndex.isEmpty() ? "空" : "已索引"
        );
    }

    /**
     * 重新加载知识库
     */
    public void reload() {
        log.info("重新加载产品知识库");
        productIndex.clear();
        initialize();
    }
}
