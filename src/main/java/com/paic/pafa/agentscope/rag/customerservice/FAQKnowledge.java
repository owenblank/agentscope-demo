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
 * 客服FAQ知识库
 *
 * <p>实现Knowledge接口，提供常见问题和解决方案的向量检索功能。</p>
 *
 * <p>功能：</p>
 * <ul>
 *   <li>加载FAQ文档（JSON格式）</li>
 *   <li>使用DashScope Embedding API向量化</li>
 *   <li>基于向量相似度检索相关FAQ</li>
 *   <li>支持按问题类型、优先级过滤</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class FAQKnowledge implements Knowledge {
    private static final Logger log = LoggerFactory.getLogger(FAQKnowledge.class);

    private final EmbeddingService embeddingService;
    private final DocumentLoader documentLoader;
    private final String dataPath;

    // 内存索引：存储所有FAQ的文档和向量
    private final ConcurrentHashMap<String, FAQDocument> faqIndex;

    /**
     * FAQ文档包装类
     */
    private static class FAQDocument {
        Document document;
        double[] embedding;

        FAQDocument(Document doc, double[] emb) {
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
    public FAQKnowledge(EmbeddingService embeddingService,
                       DocumentLoader documentLoader,
                       String dataPath) {
        this.embeddingService = embeddingService;
        this.documentLoader = documentLoader;
        this.dataPath = dataPath;
        this.faqIndex = new ConcurrentHashMap<>();
    }

    /**
     * 初始化知识库（PostConstruct自动调用）
     */
    @PostConstruct
    public void initialize() {
        if (dataPath == null || dataPath.isEmpty()) {
            log.warn("FAQ知识库数据路径未配置，跳过初始化");
            return;
        }

        try {
            log.info("开始初始化FAQ知识库: {}", dataPath);

            // 加载文档
            List<Document> documents = documentLoader.loadFromJson(dataPath);

            if (documents.isEmpty()) {
                log.warn("FAQ知识库为空: {}", dataPath);
                return;
            }

            // 向量化并建立索引
            indexDocuments(documents);

            log.info("FAQ知识库初始化完成，已索引{}个FAQ", faqIndex.size());

        } catch (IOException e) {
            log.error("初始化FAQ知识库失败: {} - {}", dataPath, e.getMessage(), e);
        }
    }

    /**
     * 销毁知识库
     */
    @PreDestroy
    public void destroy() {
        log.info("销毁FAQ知识库，释放资源");
        faqIndex.clear();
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
            log.info("添加了{}个FAQ文档到知识库", documents.size());
        });
    }

    /**
     * 检索相关FAQ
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

                List<Document> results = faqIndex.values().stream()
                    .map(faqDoc -> {
                        double score = embeddingService.similarity(queryEmbedding, faqDoc.embedding);
                        faqDoc.document.setScore(score);
                        return faqDoc.document;
                    })
                    .filter(doc -> doc.getScore() >= threshold)
                    .sorted(Comparator.comparingDouble(Document::getScore).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());

                log.debug("FAQ检索: 查询='{}', 结果数={}, 阈值={}",
                    query, results.size(), threshold);

                return results;

            } catch (Exception e) {
                log.error("FAQ检索失败: {} - {}", query, e.getMessage(), e);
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
                faqIndex.put(chunkId, new FAQDocument(doc, embedding));

            } catch (Exception e) {
                log.warn("索引FAQ文档失败: {} - {}", doc.getMetadata().getChunkId(), e.getMessage());
            }
        }
    }

    /**
     * 按问题类型检索FAQ
     *
     * @param type 问题类型（如：退货、支付、物流等）
     * @return 该类型的所有FAQ
     */
    public List<Document> getByType(String type) {
        return faqIndex.values().stream()
            .filter(faqDoc -> {
                Object faqType = faqDoc.document.getMetadata().getPayload().get("type");
                return type.equals(faqType);
            })
            .map(faqDoc -> faqDoc.document)
            .collect(Collectors.toList());
    }

    /**
     * 获取热门FAQ
     *
     * @param limit 返回数量
     * @return 热门FAQ列表（按priority排序）
     */
    public List<Document> getPopularFAQs(int limit) {
        return faqIndex.values().stream()
            .map(faqDoc -> faqDoc.document)
            .filter(doc -> {
                Object priority = doc.getMetadata().getPayload().get("priority");
                return priority != null && ((Number) priority).intValue() > 0;
            })
            .sorted(Comparator.comparingDouble(doc -> {
                Object priority = doc.getMetadata().getPayload().get("priority");
                return -((Number) priority).doubleValue(); // 降序
            }))
            .limit(limit)
            .collect(Collectors.toList());
    }

    /**
     * 获取知识库统计信息
     *
     * @return 统计信息字符串
     */
    public String getStatistics() {
        return String.format(
            "FAQ知识库统计:\n" +
            "- FAQ总数: %d\n" +
            "- 数据路径: %s\n" +
            "- 索引状态: %s",
            faqIndex.size(),
            dataPath != null ? dataPath : "未配置",
            faqIndex.isEmpty() ? "空" : "已索引"
        );
    }

    /**
     * 重新加载知识库
     */
    public void reload() {
        log.info("重新加载FAQ知识库");
        faqIndex.clear();
        initialize();
    }
}
