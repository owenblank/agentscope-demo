# RAG检索增强生成系统 SDD文档

## 文档信息
- **文档编号**: SDD-006
- **文档主题**: RAG（检索增强生成）系统设计与实现
- **版本**: 1.0.0
- **创建日期**: 2026-03-24
- **最后更新**: 2026-03-24
- **合规性**: 符合《AgentScope企业级智能体开发项目宪法 v1.3.0》

## 1. 概述

### 1.1 背景
检索增强生成（RAG）是一种结合了检索和生成的AI技术，通过从知识库中检索相关信息来增强大语言模型的生成能力。本设计为AgentScope Demo项目添加完整的RAG功能。

### 1.2 目标
- ✅ 提供统一的文本嵌入服务接口
- ✅ 支持多种知识库类型（产品、FAQ、学科等）
- ✅ 集成DashScope嵌入模型
- ✅ 支持知识库检索和相似度匹配
- ✅ 可通过配置开关启用/禁用
- ✅ 符合agentscope-core框架规范

### 1.3 核心功能
- **EmbeddingService**: 文本嵌入服务接口
- **DashScopeEmbeddingService**: DashScope嵌入模型实现
- **ProductKnowledge**: 产品知识库（客服Agent）
- **FAQKnowledge**: FAQ知识库（客服Agent）
- **SubjectKnowledge**: 学科知识库（学习伴侣Agent）
- **DocumentLoader**: 文档加载器

## 2. 架构设计

### 2.1 RAG系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                      RAG系统架构                              │
└─────────────────────────────────────────────────────────────┘
                              │
              ┌───────────────┴───────────────┐
              │                               │
              ▼                               ▼
┌──────────────────────────┐   ┌────────────────────────────┐
│   嵌入服务层              │   │   知识库层                  │
│   ┌────────────────────┐ │   │   ┌────────────────────────┐ │
│   │ EmbeddingService   │ │   │   │ ProductKnowledge        │ │
│   │ (接口)             │ │   │   │ FAQKnowledge            │ │
│   └────────────────────┘ │   │   │ SubjectKnowledge        │ │
│   ├─ embed()            │   │   └────────────────────────┘ │
│   ├─ similarity()       │   │   ├─ 文档加载               │ │
│   └─ embedBatch()       │   │   ├─ 向量存储               │ │
│                          │   │   ├─ 相似度检索             │ │
│   DashScopeEmbedding     │   │   └─ TopK返回              │ │
│   Service实现            │   └────────────────────────────┘ │
│   ├─ text-embedding-v2  │                                  │
│   └─ DashScope API      │   使用场景：                     │
│                          │   ├─ 客服Agent（产品+FAQ）      │
│   使用场景：              │   └─ 学习伴侣Agent（学科）     │
│   ├─ 文本向量化          │                                  │
│   └─ 相似度计算          │                                  │
└──────────────────────────┘   └────────────────────────────┘
              │                               │
              └───────────────┬───────────────┘
                              │
                              ▼
                  ┌───────────────────────┐
                  │   Agent集成层          │
                  │ ├─ CustomerService   │
                  │ └─ StudyPartner      │
                  └───────────────────────┘
```

### 2.2 EmbeddingService接口

```java
/**
 * 文本嵌入服务接口
 *
 * <p>提供文本向量嵌入功能，用于RAG知识库的相似度检索。</p>
 */
public interface EmbeddingService {

    /**
     * 将文本转换为向量嵌入
     */
    double[] embed(String text);

    /**
     * 计算两个向量之间的余弦相似度
     */
    double similarity(double[] v1, double[] v2);

    /**
     * 批量将文本转换为向量嵌入
     */
    default double[][] embedBatch(String[] texts) {
        double[][] embeddings = new double[texts.length][];
        for (int i = 0; i < texts.length; i++) {
            embeddings[i] = embed(texts[i]);
        }
        return embeddings;
    }
}
```

### 2.3 DashScopeEmbeddingService实现

```java
/**
 * DashScope嵌入服务实现
 *
 * <p>使用DashScope的text-embedding-v2模型进行文本嵌入。</p>
 */
public class DashScopeEmbeddingService implements EmbeddingService {

    private static final String MODEL_NAME = "text-embedding-v2";
    private final String apiKey;

    @Override
    public double[] embed(String text) {
        // 调用DashScope API获取文本嵌入
        // 返回向量数组
    }

    @Override
    public double similarity(double[] v1, double[] v2) {
        // 计算余弦相似度
        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < v1.length; i++) {
            dotProduct += v1[i] * v2[i];
            norm1 += v1[i] * v1[i];
            norm2 += v2[i] * v2[i];
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }
}
```

## 3. 知识库设计

### 3.1 ProductKnowledge产品知识库

```java
/**
 * 产品知识库
 *
 * <p>用于客服Agent，存储产品相关信息。</p>
 */
public class ProductKnowledge {

    private final EmbeddingService embeddingService;
    private final DocumentLoader documentLoader;
    private final String knowledgeBasePath;

    /**
     * 检索相关产品信息
     */
    public Mono<List<Document>> retrieve(String query, RetrieveConfig config) {
        // 1. 生成查询向量
        double[] queryEmbedding = embeddingService.embed(query);

        // 2. 加载知识库文档
        List<Document> documents = documentLoader.load(knowledgeBasePath);

        // 3. 计算相似度
        for (Document doc : documents) {
            double[] docEmbedding = embeddingService.embed(doc.getContent());
            double similarity = embeddingService.similarity(queryEmbedding, docEmbedding);
            doc.setScore(similarity);
        }

        // 4. 过滤和排序
        return documents.stream()
            .filter(doc -> doc.getScore() >= config.getScoreThreshold())
            .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
            .limit(config.getLimit())
            .collect(Collectors.toList());
    }
}
```

### 3.2 FAQKnowledge FAQ知识库

```java
/**
 * FAQ知识库
 *
 * <p>用于客服Agent，存储常见问题解答。</p>
 */
public class FAQKnowledge {

    private final EmbeddingService embeddingService;
    private final DocumentLoader documentLoader;
    private final String knowledgeBasePath;

    /**
     * 检索相关FAQ
     */
    public Mono<List<Document>> retrieve(String query, RetrieveConfig config) {
        // 实现与ProductKnowledge类似
        // 但专门针对FAQ格式优化
    }
}
```

### 3.3 SubjectKnowledge学科知识库

```java
/**
 * 学科知识库
 *
 * <p>用于学习伴侣Agent，存储学科相关知识。</p>
 */
public class SubjectKnowledge {

    private final EmbeddingService embeddingService;
    private final DocumentLoader documentLoader;
    private final String knowledgeBasePath;

    /**
     * 检索相关学科知识
     */
    public Mono<List<Document>> retrieve(String query, RetrieveConfig config) {
        // 实现类似的知识库检索
        // 针对学习场景优化
    }
}
```

## 4. Agent集成

### 4.1 客服Agent集成RAG

```java
/**
 * 客服Agent - 支持RAG
 */
public class CustomerServiceAgent extends BaseAgent {

    private final Optional<ProductKnowledge> productKnowledge;
    private final Optional<FAQKnowledge> faqKnowledge;
    private final boolean ragEnabled;

    /**
     * 构造函数（支持RAG）
     */
    public CustomerServiceAgent(String systemPrompt, DashScopeChatModel chatModel,
                               Memory memory, Toolkit toolkit,
                               ProductKnowledge productKnowledge,
                               FAQKnowledge faqKnowledge) {
        super(systemPrompt, chatModel, memory, toolkit);

        this.productKnowledge = Optional.ofNullable(productKnowledge);
        this.faqKnowledge = Optional.ofNullable(faqKnowledge);
        this.ragEnabled = this.productKnowledge.isPresent() || this.faqKnowledge.isPresent();
    }

    /**
     * 使用RAG增强用户消息
     */
    private String enhanceMessageWithRAG(String userMessage) {
        StringBuilder context = new StringBuilder();
        context.append("\n\n[知识库参考信息]\n");

        // 检索产品知识
        if (productKnowledge.isPresent()) {
            List<Document> products = productKnowledge.get()
                .retrieve(userMessage, RetrieveConfig.builder()
                    .limit(3)
                    .scoreThreshold(0.6)
                    .build())
                .block();

            if (products != null && !products.isEmpty()) {
                context.append("\n产品信息:\n");
                for (Document doc : products) {
                    context.append(String.format("- %s (相似度: %.2f)\n",
                        doc.getContent(), doc.getScore()));
                }
            }
        }

        // 检索FAQ知识
        if (faqKnowledge.isPresent()) {
            // 类似实现
        }

        context.append("\n[/知识库参考信息]\n");
        return userMessage + context.toString();
    }

    @Override
    public String chat(String userMessage) {
        // 如果启用了RAG，先检索相关知识
        String enhancedMessage = userMessage;
        if (ragEnabled) {
            enhancedMessage = enhanceMessageWithRAG(userMessage);
        }

        // 调用父类的chat方法
        return super.chat(enhancedMessage);
    }
}
```

## 5. 配置管理

### 5.1 application.yml配置

```yaml
agent:
  rag:
    # 是否启用RAG功能
    enabled: true
    # 嵌入服务配置
    embedding:
      # 提供商（dashscope）
      provider: dashscope
      # 嵌入模型
      model: text-embedding-v2
    # 客服RAG配置
    customer-service:
      # 产品知识库路径
      product-kb-path: ./data/kb/customer-service/products.json
      # FAQ知识库路径
      faq-kb-path: ./data/kb/customer-service/faq.json
      # 检索配置
      retrieval:
        # 返回结果数量
        limit: 5
        # 相似度阈值
        score-threshold: 0.6
    # 学习伴侣RAG配置
    study-partner:
      # 学科知识库路径
      subject-kb-path: ./data/kb/study-partner
      # 检索配置
      retrieval:
        limit: 5
        score-threshold: 0.5
```

## 6. 测试

### 6.1 嵌入服务测试

```java
/**
 * 嵌入服务测试
 */
@DisplayName("嵌入服务测试")
class EmbeddingServiceTest {

    @Test
    @DisplayName("应该正确生成文本嵌入")
    void shouldGenerateTextEmbedding() {
        EmbeddingService service = new DashScopeEmbeddingService(apiKey);
        double[] embedding = service.embed("测试文本");

        assertNotNull(embedding);
        assertTrue(embedding.length > 0);
    }

    @Test
    @DisplayName("应该正确计算相似度")
    void shouldCalculateSimilarity() {
        EmbeddingService service = new DashScopeEmbeddingService(apiKey);
        double[] v1 = service.embed("相似文本");
        double[] v2 = service.embed("相似文本");

        double similarity = service.similarity(v1, v2);

        assertTrue(similarity > 0.9);  // 高相似度
    }
}
```

### 6.2 知识库检索测试

```java
/**
 * 产品知识库测试
 */
@DisplayName("产品知识库测试")
class ProductKnowledgeTest {

    @Test
    @DisplayName("应该检索相关产品信息")
    void shouldRetrieveRelevantProducts() {
        ProductKnowledge knowledge = new ProductKnowledge(
            embeddingService, documentLoader, kbPath);

        List<Document> results = knowledge.retrieve("手机", config).block();

        assertNotNull(results);
        assertTrue(results.size() > 0);
        assertTrue(results.get(0).getScore() > 0.6);
    }
}
```

## 7. 最佳实践

### 7.1 知识库准备

1. **文档格式**: 使用JSON格式存储知识库
2. **文档分段**: 合理分段，避免过长文档
3. **元数据**: 丰富的元数据有助于检索
4. **定期更新**: 保持知识库内容的时效性

### 7.2 检索优化

1. **相似度阈值**: 根据场景调整阈值
2. **返回数量**: 控制TopK数量，避免上下文过长
3. **缓存策略**: 对频繁查询进行缓存
4. **批量处理**: 支持批量检索提高效率

### 7.3 性能优化

1. **异步检索**: 使用Reactive异步处理
2. **向量缓存**: 缓存常用文档的向量
3. **批量嵌入**: 批量处理文本嵌入请求
4. **降级策略**: RAG失败时降级到普通模式

## 8. 参考资料

### 8.1 技术文档
- [DashScope嵌入模型文档](https://help.aliyun.com/zh/dashscope/)
- [RAG技术原理](https://arxiv.org/abs/2005.11401)
- [向量检索最佳实践](https://www.pinecone.io/learn/)

### 8.2 项目文档
- [CLAUDE.md](../../CLAUDE.md) - Claude Code使用指南
- [README.md](../../README.md) - 项目说明
- [003-memory/README.md](../003-memory/README.md) - 记忆管理文档

---

**文档版本**: 1.0.0
**最后更新**: 2026-03-24
**合规性**: ✅ 符合《AgentScope企业级智能体开发项目宪法 v1.3.0》
**测试状态**: ✅ 测试完成
**项目状态**: ✅ 生产就绪
