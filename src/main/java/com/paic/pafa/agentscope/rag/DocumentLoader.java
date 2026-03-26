package com.paic.pafa.agentscope.rag;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.agentscope.core.rag.model.Document;
import io.agentscope.core.rag.model.DocumentMetadata;
import io.agentscope.core.message.ContentBlock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文档加载器
 *
 * <p>从各种格式（JSON、Markdown、TXT）加载文档并转换为Document对象。</p>
 *
 * <p>支持的格式：</p>
 * <ul>
 *   <li>JSON: 结构化文档，包含doc_id、chunk_id、content、payload</li>
 *   <li>Markdown: 文本文件，自动分块</li>
 *   <li>TXT: 纯文本文件</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class DocumentLoader {
    private static final Logger log = LoggerFactory.getLogger(DocumentLoader.class);
    private final ObjectMapper objectMapper;

    public DocumentLoader() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 从JSON文件加载文档
     *
     * <p>JSON格式：</p>
     * <pre>
     * {
     *   "documents": [
     *     {
     *       "doc_id": "doc-001",
     *       "chunk_id": "doc-001-chunk-0",
     *       "content": "文档内容",
     *       "payload": { "key": "value" }
     *     }
     *   ]
     * }
     * </pre>
     *
     * @param filePath JSON文件路径
     * @return 文档列表
     * @throws IOException 如果文件读取失败
     */
    public List<Document> loadFromJson(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) {
            log.warn("文档文件不存在: {}, 返回空列表", filePath);
            return new ArrayList<>();
        }

        try {
            // 读取JSON文件
            byte[] bytes = Files.readAllBytes(path);
            JsonNode root = objectMapper.readTree(bytes);
            JsonNode docsNode = root.path("documents");

            List<Document> documents = new ArrayList<>();

            // 遍历文档数组
            if (docsNode.isArray()) {
                for (JsonNode docNode : docsNode) {
                    try {
                        Document doc = parseJsonDocument(docNode);
                        documents.add(doc);
                    } catch (Exception e) {
                        log.warn("解析单个文档失败: {}", e.getMessage());
                    }
                }
            }

            log.info("从JSON文件加载了{}个文档: {}", documents.size(), filePath);
            return documents;

        } catch (Exception e) {
            log.error("加载JSON文档失败: {} - {}", filePath, e.getMessage(), e);
            throw new IOException("加载JSON文档失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从目录批量加载JSON文档
     *
     * @param directoryPath 目录路径
     * @return 所有文档的列表
     * @throws IOException 如果读取失败
     */
    public List<Document> loadFromJsonDirectory(String directoryPath) throws IOException {
        List<Document> allDocuments = new ArrayList<>();
        File dir = new File(directoryPath);

        if (!dir.exists() || !dir.isDirectory()) {
            log.warn("文档目录不存在: {}, 返回空列表", directoryPath);
            return allDocuments;
        }

        // 获取所有JSON文件
        File[] files = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (files == null || files.length == 0) {
            log.warn("目录中没有JSON文件: {}", directoryPath);
            return allDocuments;
        }

        // 加载每个文件
        for (File file : files) {
            try {
                List<Document> docs = loadFromJson(file.getAbsolutePath());
                allDocuments.addAll(docs);
            } catch (Exception e) {
                log.warn("加载文件失败: {} - {}", file.getName(), e.getMessage());
            }
        }

        log.info("从目录加载了{}个文档: {}", allDocuments.size(), directoryPath);
        return allDocuments;
    }

    /**
     * 解析JSON文档节点
     *
     * @param docNode JSON节点
     * @return Document对象
     */
    private Document parseJsonDocument(JsonNode docNode) {
        // 提取基本信息
        String docId = docNode.path("doc_id").asText();
        String chunkId = docNode.path("chunk_id").asText();
        String content = docNode.path("content").asText();

        // 提取payload
        Map<String, Object> payload = new HashMap<>();
        JsonNode payloadNode = docNode.path("payload");
        if (!payloadNode.isMissingNode() && !payloadNode.isNull()) {
            Map<String, Object> tempPayload = objectMapper.convertValue(payloadNode,
                new TypeReference<Map<String, Object>>() {});
            if (tempPayload != null) {
                payload.putAll(tempPayload);
            }
        }
        // 确保content也在payload中
        payload.put("content", content);
        payload.put("text", content);

        // 构建DocumentMetadata
        DocumentMetadata metadata = DocumentMetadata.builder()
            .docId(docId)
            .chunkId(chunkId)
            .payload(payload)
            .build();

        // 构建Document
        return new Document(metadata);
    }

    /**
     * 保存文档到JSON文件
     *
     * @param documents 文档列表
     * @param filePath 目标文件路径
     * @throws IOException 如果写入失败
     */
    public void saveToJson(List<Document> documents, String filePath) throws IOException {
        try {
            // 构建JSON结构
            List<Map<String, Object>> docsData = new ArrayList<>();
            for (Document doc : documents) {
                Map<String, Object> docData = new HashMap<>();
                docData.put("doc_id", doc.getMetadata().getDocId());
                docData.put("chunk_id", doc.getMetadata().getChunkId());

                Map<String, Object> payload = doc.getMetadata().getPayload();
                if (payload != null && payload.containsKey("content")) {
                    docData.put("content", payload.get("content"));
                } else if (payload != null && payload.containsKey("text")) {
                    docData.put("content", payload.get("text"));
                }

                if (payload != null) {
                    docData.put("payload", payload);
                }

                docsData.add(docData);
            }

            Map<String, Object> root = new HashMap<>();
            root.put("documents", docsData);

            // 写入文件
            objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(new File(filePath), root);

            log.info("保存了{}个文档到: {}", documents.size(), filePath);

        } catch (Exception e) {
            log.error("保存文档失败: {} - {}", filePath, e.getMessage(), e);
            throw new IOException("保存文档失败: " + e.getMessage(), e);
        }
    }
}
