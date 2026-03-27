# RAG系统使用指南

## 快速开始

### 1. 启用RAG功能

在`application.yml`中配置：

```yaml
agent:
  rag:
    enabled: true  # 启用RAG功能
```

### 2. 准备知识库文件

创建知识库JSON文件（例如`products.json`）：

```json
[
  {
    "id": "product-001",
    "title": "智能手机X",
    "content": "智能手机X配备6.5英寸OLED屏幕，120Hz刷新率...",
    "category": "手机",
    "price": 3999
  },
  {
    "id": "product-002",
    "title": "笔记本Pro",
    "content": "笔记本Pro采用第13代Intel处理器，32GB内存...",
    "category": "电脑",
    "price": 8999
  }
]
```

### 3. 使用RAG增强的Agent

```java
// 创建带RAG的客服Agent
ProductKnowledge productKnowledge = new ProductKnowledge(
    embeddingService,
    documentLoader,
    "./data/kb/customer-service/products.json"
);

FAQKnowledge faqKnowledge = new FAQKnowledge(
    embeddingService,
    documentLoader,
    "./data/kb/customer-service/faq.json"
);

CustomerServiceAgent agent = new CustomerServiceAgent(
    systemPrompt,
    chatModel,
    memory,
    toolkit,
    productKnowledge,  // 传入知识库
    faqKnowledge
);

// Agent会自动使用RAG检索相关信息
String response = agent.chat("你们的手机有什么型号？");
```

## 功能详解

### 1. 文本嵌入

**EmbeddingService接口**提供统一的文本嵌入功能：

```java
// 创建嵌入服务
EmbeddingService embeddingService = new DashScopeEmbeddingService(apiKey);

// 生成文本向量
double[] embedding = embeddingService.embed("这是一段文本");

// 计算相似度
double similarity = embeddingService.similarity(embedding1, embedding2);

// 批量嵌入
String[] texts = {"文本1", "文本2", "文本3"};
double[][] embeddings = embeddingService.embedBatch(texts);
```

### 2. 知识库检索

**检索配置**：

```java
RetrieveConfig config = RetrieveConfig.builder()
    .limit(5)              // 返回Top5结果
    .scoreThreshold(0.6)   // 相似度阈值0.6
    .build();

// 检索相关文档
List<Document> results = productKnowledge.retrieve("智能手机", config).block();

for (Document doc : results) {
    System.out.println(doc.getContent());
    System.out.println("相似度: " + doc.getScore());
}
```

### 3. Agent集成

**自动RAG增强**：

```java
public class CustomerServiceAgent extends BaseAgent {

    @Override
    public String chat(String userMessage) {
        String enhancedMessage = userMessage;

        // 如果启用RAG，自动检索相关知识
        if (ragEnabled) {
            enhancedMessage = enhanceMessageWithRAG(userMessage);
        }

        return super.chat(enhancedMessage);
    }

    private String enhanceMessageWithRAG(String userMessage) {
        StringBuilder context = new StringBuilder();

        // 检索产品知识
        if (productKnowledge.isPresent()) {
            List<Document> products = productKnowledge.get()
                .retrieve(userMessage, config)
                .block();

            context.append("\n[产品信息]\n");
            for (Document doc : products) {
                context.append("- ").append(doc.getContent()).append("\n");
            }
        }

        return userMessage + context.toString();
    }
}
```

## 学习场景示例

### 客服场景

```java
// 用户问题：询问产品信息
String question = "你们的旗舰手机有哪些功能？";

// RAG检索到的上下文：
String ragContext = """
[知识库参考信息]

产品信息:
1. 智能手机X Pro (相似度: 0.85)
- 6.7英寸OLED屏幕，支持120Hz自适应刷新率
- 骁龙8 Gen 2处理器，16GB内存
- 5000mAh电池，支持100W快充
- 5000万像素主摄，支持8K视频录制

2. 智能手机X (相似度: 0.78)
- 6.5英寸OLED屏幕，120Hz刷新率
- 骁龙8+ Gen 1处理器，12GB内存
- 4500mAh电池，支持67W快充

[/知识库参考信息]
""";

// Agent基于检索到的信息生成回答
String response = agent.chat(question);
// 回答会包含具体的产品功能信息
```

### 学习伴侣场景

```java
// 学科知识库
SubjectKnowledge subjectKnowledge = new SubjectKnowledge(
    embeddingService,
    documentLoader,
    "./data/kb/study-partner/math.json"
);

StudyPartnerAgent agent = new StudyPartnerAgent(
    systemPrompt,
    chatModel,
    memory,
    toolkit,
    subjectKnowledge
);

// 学生提问
String question = "请解释一下向量的点积";

// RAG检索到的数学知识
String ragContext = """
[知识库参考信息]

学科知识:
1. 向量点积定义 (相似度: 0.92)
- 两个向量点积等于它们对应分量乘积之和
- 几何意义：一个向量在另一个向量上的投影长度
- 计算公式：a·b = |a||b|cosθ

2. 点积的性质 (相似度: 0.88)
- 交换律：a·b = b·a
- 分配律：a·(b+c) = a·b + a·c
- 正交性：a·b = 0 ⟺ a⊥b

[/知识库参考信息]
""";

String response = agent.chat(question);
// 回答会包含详细的数学解释和例子
```

## 高级用法

### 1. 自定义检索策略

```java
// 实现自定义知识库
public class CustomKnowledge implements Knowledge {

    @Override
    public Mono<List<Document>> retrieve(String query, RetrieveConfig config) {
        // 1. 自定义文档加载
        List<Document> documents = loadCustomDocuments();

        // 2. 自定义相似度计算
        for (Document doc : documents) {
            double score = customSimilarity(query, doc);
            doc.setScore(score);
        }

        // 3. 自定义排序和过滤
        return Mono.just(customSortAndFilter(documents, config));
    }
}
```

### 2. 多知识库联合检索

```java
// 同时检索多个知识库
List<Document> allResults = new ArrayList<>();

// 检索产品知识
List<Document> products = productKnowledge.retrieve(query, config).block();
allResults.addAll(products);

// 检索FAQ知识
List<Document> faqs = faqKnowledge.retrieve(query, config).block();
allResults.addAll(faqs);

// 合并去重
Map<String, Document> uniqueDocs = new HashMap<>();
for (Document doc : allResults) {
    String key = doc.getId();
    if (!uniqueDocs.containsKey(key) || doc.getScore() > uniqueDocs.get(key).getScore()) {
        uniqueDocs.put(key, doc);
    }
}

// 按相似度排序
List<Document> finalResults = uniqueDocs.values().stream()
    .sorted((a, b) -> Double.compare(b.getScore(), a.getScore()))
    .limit(config.getLimit())
    .collect(Collectors.toList());
```

### 3. 动态知识库更新

```java
// 定期更新知识库
@Scheduled(cron = "0 0 */6 * * ?")  // 每6小时更新一次
public void updateKnowledgeBase() {
    log.info("开始更新知识库...");

    // 1. 从数据源加载最新文档
    List<Document> newDocs = fetchLatestDocuments();

    // 2. 生成嵌入向量
    for (Document doc : newDocs) {
        double[] embedding = embeddingService.embed(doc.getContent());
        doc.setEmbedding(embedding);
    }

    // 3. 更新知识库
    productKnowledge.updateDocuments(newDocs);

    log.info("知识库更新完成，新增{}个文档", newDocs.size());
}
```

## 配置优化

### 1. 相似度阈值调整

```yaml
agent:
  rag:
    customer-service:
      retrieval:
        score-threshold: 0.7  # 提高阈值，只返回高相关度结果
```

**阈值选择建议**：
- **0.5-0.6**: 宽松召回，适合探索性查询
- **0.6-0.7**: 平衡召回和精度，适合一般场景
- **0.7-0.8**: 精确召回，适合特定领域查询
- **0.8+**: 严格召回，只返回高度相关结果

### 2. 返回数量优化

```yaml
agent:
  rag:
    customer-service:
      retrieval:
        limit: 3  # 减少返回数量，控制上下文长度
```

**数量选择建议**：
- **3-5**: 适合简单查询，上下文较短
- **5-10**: 适合复杂查询，需要更多信息
- **10+**: 适合综合查询，但可能影响生成质量

### 3. 嵌入模型选择

```yaml
agent:
  rag:
    embedding:
      model: text-embedding-v2  # 使用v2版本
      # 备选模型
      # model: text-embedding-v1
      # model: text-embedding-translation-v2
```

**模型选择建议**：
- **text-embedding-v2**: 通用场景，性能和准确度平衡
- **text-embedding-v1**: 轻量级，响应更快
- **text-embedding-translation-v2**: 跨语言场景

## 最佳实践

### 1. 知识库准备

**文档结构化**：
```json
{
  "id": "doc-001",
  "title": "清晰的标题",
  "content": "详细的描述内容...",
  "category": "分类",
  "tags": ["标签1", "标签2"],
  "metadata": {
    "author": "作者",
    "date": "2026-03-24",
    "version": "1.0"
  }
}
```

**内容优化**：
- 使用清晰简洁的语言
- 包含关键信息和关键词
- 保持文档长度适中（200-500字）
- 添加结构化元数据

### 2. 检索优化

**查询预处理**：
```java
// 扩展查询关键词
String expandedQuery = expandQuery(query);

// 使用同义词
String synonymQuery = replaceWithSynonyms(query);

// 分词检索
String[] tokens = tokenize(query);
```

**结果后处理**：
```java
// 去重
List<Document> uniqueResults = removeDuplicates(results);

// 重新排序
List<Document> rerankedResults = rerank(results, query);

// 摘要生成
String summary = generateSummary(results);
```

### 3. 性能优化

**缓存策略**：
```java
// 缓存嵌入向量
Map<String, double[]> embeddingCache = new LRUCache<>(1000);

double[] getCachedEmbedding(String text) {
    return embeddingCache.computeIfAbsent(text, t -> {
        return embeddingService.embed(t);
    });
}
```

**批量处理**：
```java
// 批量生成嵌入
List<String> texts = getDocumentTexts();
double[][] embeddings = embeddingService.embedBatch(texts.toArray(new String[0]));

// 批量检索
List<String> queries = getQueries();
List<List<Document>> results = batchRetrieve(queries);
```

## 故障排除

### 常见问题

| 问题 | 原因 | 解决方案 |
|------|------|----------|
| 检索结果为空 | 知识库文件不存在或格式错误 | 检查文件路径和JSON格式 |
| 相似度都很低 | 查询与知识库不匹配 | 调整相似度阈值或优化查询 |
| 响应速度慢 | 嵌入生成耗时 | 使用缓存或批量处理 |
| 超时错误 | DashScope API超时 | 增加超时时间或重试机制 |

### 调试技巧

**启用详细日志**：
```yaml
logging:
  level:
    com.paic.pafa.agentscope.knowledge: DEBUG
```

**检查嵌入质量**：
```java
double[] emb1 = embeddingService.embed("测试文本1");
double[] emb2 = embeddingService.embed("测试文本2");
double similarity = embeddingService.similarity(emb1, emb2);
log.info("相似度: {}", similarity);  // 应该接近1.0
```

**验证检索结果**：
```java
List<Document> results = knowledge.retrieve(query, config).block();
for (Document doc : results) {
    log.info("文档: {}, 相似度: {}", doc.getId(), doc.getScore());
}
```

---

**文档版本**: 1.0.0
**最后更新**: 2026-03-24
