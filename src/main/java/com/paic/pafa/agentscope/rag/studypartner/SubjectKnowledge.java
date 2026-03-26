package com.paic.pafa.agentscope.rag.studypartner;

import com.paic.pafa.agentscope.rag.DocumentLoader;
import com.paic.pafa.agentscope.rag.EmbeddingService;
import io.agentscope.core.rag.Knowledge;
import io.agentscope.core.rag.model.Document;
import io.agentscope.core.rag.model.RetrieveConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 学科知识库
 *
 * <p>实现Knowledge接口，提供学科知识点的向量检索功能。</p>
 *
 * <p>功能：</p>
 * <ul>
 *   <li>加载学科知识文档（JSON格式）</li>
 *   <li>使用DashScope Embedding API向量化</li>
 *   <li>基于向量相似度检索相关知识点</li>
 *   <li>支持按学科、难度、年级过滤</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class SubjectKnowledge implements Knowledge {
    private static final Logger log = LoggerFactory.getLogger(SubjectKnowledge.class);

    private final EmbeddingService embeddingService;
    private final DocumentLoader documentLoader;
    private final String dataPath;

    // 主索引：所有知识点
    private final ConcurrentHashMap<String, SubjectDocument> knowledgeIndex;

    // 学科索引：按学科分组
    private final ConcurrentHashMap<String, List<SubjectDocument>> subjectIndex;

    /**
     * 学科文档包装类
     */
    private static class SubjectDocument {
        Document document;
        double[] embedding;

        SubjectDocument(Document doc, double[] emb) {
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
    public SubjectKnowledge(EmbeddingService embeddingService,
                           DocumentLoader documentLoader,
                           String dataPath) {
        this.embeddingService = embeddingService;
        this.documentLoader = documentLoader;
        this.dataPath = dataPath;
        this.knowledgeIndex = new ConcurrentHashMap<>();
        this.subjectIndex = new ConcurrentHashMap<>();
    }

    /**
     * 初始化知识库（PostConstruct自动调用）
     */
    @PostConstruct
    public void initialize() {
        if (dataPath == null || dataPath.isEmpty()) {
            log.warn("学科知识库数据路径未配置，跳过初始化");
            return;
        }

        try {
            log.info("开始初始化学科知识库: {}", dataPath);

            // 加载文档（支持目录或单个文件）
            List<Document> documents = loadDocuments(dataPath);

            if (documents.isEmpty()) {
                log.warn("学科知识库为空: {}", dataPath);
                return;
            }

            // 向量化并建立索引
            indexDocuments(documents);

            log.info("学科知识库初始化完成，已索引{}个知识点", knowledgeIndex.size());

        } catch (Exception e) {
            log.error("初始化学科知识库失败: {} - {}", dataPath, e.getMessage(), e);
        }
    }

    /**
     * 销毁知识库
     */
    @PreDestroy
    public void destroy() {
        log.info("销毁学科知识库，释放资源");
        knowledgeIndex.clear();
        subjectIndex.clear();
    }

    /**
     * 加载文档（支持目录或单个文件）
     */
    private List<Document> loadDocuments(String path) throws IOException {
        File file = new File(path);

        if (file.isDirectory()) {
            // 从目录加载所有JSON文件
            return documentLoader.loadFromJsonDirectory(path);
        } else {
            // 从单个文件加载
            return documentLoader.loadFromJson(path);
        }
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
            log.info("添加了{}个知识点到知识库", documents.size());
        });
    }

    /**
     * 检索相关知识点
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
                double threshold = config != null ? config.getScoreThreshold() : 0.5;

                List<Document> results = knowledgeIndex.values().stream()
                    .map(subDoc -> {
                        double score = embeddingService.similarity(queryEmbedding, subDoc.embedding);
                        subDoc.document.setScore(score);
                        return subDoc.document;
                    })
                    .filter(doc -> doc.getScore() >= threshold)
                    .sorted(Comparator.comparingDouble(Document::getScore).reversed())
                    .limit(limit)
                    .collect(Collectors.toList());

                log.debug("知识点检索: 查询='{}', 结果数={}, 阈值={}",
                    query, results.size(), threshold);

                return results;

            } catch (Exception e) {
                log.error("知识点检索失败: {} - {}", query, e.getMessage(), e);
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

                // 存储到主索引
                String chunkId = doc.getMetadata().getChunkId();
                SubjectDocument subDoc = new SubjectDocument(doc, embedding);
                knowledgeIndex.put(chunkId, subDoc);

                // 存储到学科索引
                Map<String, Object> payload = doc.getMetadata().getPayload();
                if (payload != null) {
                    String subject = (String) payload.get("subject");
                    if (subject != null) {
                        subjectIndex.computeIfAbsent(subject, k -> new ArrayList<>()).add(subDoc);
                    }
                }

            } catch (Exception e) {
                log.warn("索引知识点失败: {} - {}", doc.getMetadata().getChunkId(), e.getMessage());
            }
        }
    }

    /**
     * 按学科检索知识点
     *
     * @param subject 学科名称（如：数学、物理、化学等）
     * @return 该学科的所有知识点
     */
    public List<Document> getBySubject(String subject) {
        List<SubjectDocument> docs = subjectIndex.get(subject);
        if (docs == null) {
            return new ArrayList<>();
        }

        return docs.stream()
            .map(subDoc -> subDoc.document)
            .collect(Collectors.toList());
    }

    /**
     * 按难度检索知识点
     *
     * @param difficulty 难度级别（如：初级、中级、高级）
     * @return 该难度的所有知识点
     */
    public List<Document> getByDifficulty(String difficulty) {
        return knowledgeIndex.values().stream()
            .filter(subDoc -> {
                Object diff = subDoc.document.getMetadata().getPayload().get("difficulty");
                return difficulty.equals(diff);
            })
            .map(subDoc -> subDoc.document)
            .collect(Collectors.toList());
    }

    /**
     * 按年级检索知识点
     *
     * @param grade 年级（如：高一、高二、高三）
     * @return 该年级的所有知识点
     */
    public List<Document> getByGrade(String grade) {
        return knowledgeIndex.values().stream()
            .filter(subDoc -> {
                Object gr = subDoc.document.getMetadata().getPayload().get("grade");
                return grade.equals(gr);
            })
            .map(subDoc -> subDoc.document)
            .collect(Collectors.toList());
    }

    /**
     * 按学科和难度检索知识点
     *
     * @param subject 学科
     * @param difficulty 难度
     * @return 匹配的知识点列表
     */
    public List<Document> getBySubjectAndDifficulty(String subject, String difficulty) {
        List<SubjectDocument> docs = subjectIndex.get(subject);
        if (docs == null) {
            return new ArrayList<>();
        }

        return docs.stream()
            .filter(subDoc -> {
                Object diff = subDoc.document.getMetadata().getPayload().get("difficulty");
                return difficulty.equals(diff);
            })
            .map(subDoc -> subDoc.document)
            .collect(Collectors.toList());
    }

    /**
     * 获取所有学科列表
     *
     * @return 学科名称集合
     */
    public Set<String> getSubjects() {
        return subjectIndex.keySet();
    }

    /**
     * 获取指定学科的知识点数量
     *
     * @param subject 学科名称
     * @return 知识点数量
     */
    public int getSubjectCount(String subject) {
        List<SubjectDocument> docs = subjectIndex.get(subject);
        return docs != null ? docs.size() : 0;
    }

    /**
     * 获取知识库统计信息
     *
     * @return 统计信息字符串
     */
    public String getStatistics() {
        StringBuilder stats = new StringBuilder();
        stats.append("学科知识库统计:\n");
        stats.append(String.format("- 知识点总数: %d\n", knowledgeIndex.size()));
        stats.append(String.format("- 学科数量: %d\n", subjectIndex.size()));
        stats.append(String.format("- 数据路径: %s\n", dataPath != null ? dataPath : "未配置"));

        if (!subjectIndex.isEmpty()) {
            stats.append("- 各学科知识点数:\n");
            subjectIndex.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> stats.append(String.format(
                    "  * %s: %d个\n", entry.getKey(), entry.getValue().size()
                )));
        }

        return stats.toString();
    }

    /**
     * 重新加载知识库
     */
    public void reload() {
        log.info("重新加载学科知识库");
        knowledgeIndex.clear();
        subjectIndex.clear();
        initialize();
    }
}
