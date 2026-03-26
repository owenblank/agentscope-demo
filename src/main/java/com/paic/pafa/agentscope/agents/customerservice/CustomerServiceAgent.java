package com.paic.pafa.agentscope.agents.customerservice;

import com.paic.pafa.agentscope.agents.BaseAgent;
import com.paic.pafa.agentscope.agents.customerservice.tools.CustomerServiceTool;
import com.paic.pafa.agentscope.rag.customerservice.FAQKnowledge;
import com.paic.pafa.agentscope.rag.customerservice.ProductKnowledge;
import com.paic.pafa.agentscope.tool.CalculatorTool;
import com.paic.pafa.agentscope.tool.TimeTool;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.memory.Memory;
import io.agentscope.core.model.Model;
import io.agentscope.core.rag.Knowledge;
import io.agentscope.core.rag.model.Document;
import io.agentscope.core.rag.model.RetrieveConfig;
import io.agentscope.core.tool.Toolkit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 客服Agent
 *
 * <p>智能客服助手，能够处理订单查询、产品咨询、售后支持等常见客服场景。
 * 使用agentscope-core的ReActAgent实现完整的ReAct模式。</p>
 *
 * <p>记忆策略：</p>
 * <ul>
 *   <li>短期记忆：使用agentscope-core的InMemoryMemory，关注当前会话</li>
 *   <li>会话隔离：每个用户会话独立，不跨会话共享信息</li>
 *   <li>即时响应：专注于当前问题的快速解决</li>
 * </ul>
 *
 * <p>ReAct工作流程：
 * <ol>
 *   <li>理解用户问题（Reasoning）</li>
 *   <li>选择合适的工具（Action）</li>
 *   <li>执行工具并获取结果（Observation）</li>
 *   <li>基于结果生成回复（Answer）</li>
 * </ol>
 * </p>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class CustomerServiceAgent extends BaseAgent {
    private static final Logger log = LoggerFactory.getLogger(CustomerServiceAgent.class);

    private final Toolkit toolkit;
    private final Optional<ProductKnowledge> productKnowledge;
    private final Optional<FAQKnowledge> faqKnowledge;
    private final boolean ragEnabled;

    /**
     * 构造函数（无RAG）
     *
     * @param systemPrompt 系统提示词
     * @param chatModel LLM聊天模型（支持多种提供商）
     * @param memory 记忆组件（通常为InMemoryMemory短期记忆）
     */
    public CustomerServiceAgent(String systemPrompt, Model chatModel, Memory memory) {
        this(systemPrompt, chatModel, memory, createDefaultToolkit(), null, null);
    }

    /**
     * 完整构造函数（无RAG）
     *
     * @param systemPrompt 系统提示词
     * @param chatModel LLM聊天模型（支持多种提供商）
     * @param memory 记忆组件
     * @param toolkit 工具包
     */
    public CustomerServiceAgent(String systemPrompt, Model chatModel,
                               Memory memory, Toolkit toolkit) {
        this(systemPrompt, chatModel, memory, toolkit, null, null);
    }

    /**
     * 完整构造函数（支持RAG）
     *
     * @param systemPrompt 系统提示词
     * @param chatModel LLM聊天模型（支持多种提供商）
     * @param memory 记忆组件
     * @param toolkit 工具包
     * @param productKnowledge 产品知识库（可选）
     * @param faqKnowledge FAQ知识库（可选）
     */
    public CustomerServiceAgent(String systemPrompt, Model chatModel,
                               Memory memory, Toolkit toolkit,
                               ProductKnowledge productKnowledge,
                               FAQKnowledge faqKnowledge) {
        super(BaseAgent.builder()
                .name("CustomerServiceAgent")
                .description("智能客服助手，处理订单查询、产品咨询、售后支持等场景")
                .sysPrompt(systemPrompt)
                .model(chatModel)
                .memory(memory)
                .toolkit(toolkit)
                .maxIters(10)
                .enableMetaTool(true)
                .buildReActAgent());

        this.toolkit = toolkit;
        this.productKnowledge = Optional.ofNullable(productKnowledge);
        this.faqKnowledge = Optional.ofNullable(faqKnowledge);
        this.ragEnabled = this.productKnowledge.isPresent() || this.faqKnowledge.isPresent();

        String ragInfo = ragEnabled ?
            String.format(", RAG已启用(产品库:%s, FAQ库:%s)",
                productKnowledge != null ? "是" : "否",
                faqKnowledge != null ? "是" : "否") : ", RAG未启用";

        log.info("客服Agent初始化完成，记忆类型: {}, 已注册3个工具：TimeTool、CalculatorTool、CustomerServiceTool{}",
                memory.getClass().getSimpleName(), ragInfo);
    }

    /**
     * 创建默认工具包
     *
     * @return 工具包
     */
    private static Toolkit createDefaultToolkit() {
        Toolkit toolkit = new Toolkit();

        // 注册客服相关工具
        toolkit.registerTool(new TimeTool());
        toolkit.registerTool(new CalculatorTool());
        toolkit.registerTool(new CustomerServiceTool());

        return toolkit;
    }

    @Override
    public Toolkit getToolkit() {
        return toolkit;
    }

    /**
     * 增强的聊天方法，支持ReAct模式和RAG检索
     *
     * @param userMessage 用户消息
     * @return Agent回复
     */
    @Override
    public String chat(String userMessage) {
        log.info("客服Agent收到用户消息: {}", userMessage);

        // 记录对话开始时间
        long startTime = System.currentTimeMillis();

        try {
            // 如果启用了RAG，先检索相关知识
            String enhancedMessage = userMessage;
            if (ragEnabled) {
                enhancedMessage = enhanceMessageWithRAG(userMessage);
            }

            // 调用父类的chat方法
            String response = super.chat(enhancedMessage);

            // 记录响应时间
            long responseTime = System.currentTimeMillis() - startTime;
            log.info("客服Agent回复完成，耗时: {}ms", responseTime);

            return response;

        } catch (Exception e) {
            log.error("客服Agent处理消息时发生错误: {}", e.getMessage(), e);
            return generateFriendlyErrorMessage(userMessage);
        }
    }

    /**
     * 使用RAG增强用户消息
     *
     * @param userMessage 原始用户消息
     * @return 增强后的消息（包含检索到的知识）
     */
    private String enhanceMessageWithRAG(String userMessage) {
        try {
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
                    for (int i = 0; i < products.size(); i++) {
                        Document doc = products.get(i);
                        context.append(String.format("%d. %s (相似度: %.2f)\n",
                            i + 1, doc.getMetadata().getContentText(), doc.getScore()));
                    }
                }
            }

            // 检索FAQ知识
            if (faqKnowledge.isPresent()) {
                List<Document> faqs = faqKnowledge.get()
                    .retrieve(userMessage, RetrieveConfig.builder()
                        .limit(3)
                        .scoreThreshold(0.6)
                        .build())
                    .block();

                if (faqs != null && !faqs.isEmpty()) {
                    context.append("\n常见问题:\n");
                    for (int i = 0; i < faqs.size(); i++) {
                        Document doc = faqs.get(i);
                        context.append(String.format("%d. %s (相似度: %.2f)\n",
                            i + 1, doc.getMetadata().getContentText(), doc.getScore()));
                    }
                }
            }

            context.append("\n[/知识库参考信息]\n");

            String enhanced = userMessage + context.toString();
            log.debug("RAG增强: 添加了{}字符的知识上下文", context.length());
            return enhanced;

        } catch (Exception e) {
            log.warn("RAG增强失败，使用原始消息: {}", e.getMessage());
            return userMessage;
        }
    }

    /**
     * 生成友好的错误消息
     *
     * @param userMessage 原始用户消息
     * @return 友好的错误消息
     */
    private String generateFriendlyErrorMessage(String userMessage) {
        return "抱歉，处理您的请求时遇到了一些问题。请稍后再试，或者重新描述您的问题。\n\n" +
               "如果您需要紧急帮助，可以直接联系人工客服。感谢您的理解！";
    }

    /**
     * 批量处理客服问题
     *
     * @param userMessages 用户消息列表
     * @return 回复列表
     */
    public List<String> batchChat(List<String> userMessages) {
        List<String> responses = new ArrayList<>();

        for (String message : userMessages) {
            try {
                String response = chat(message);
                responses.add(response);
            } catch (Exception e) {
                log.error("批量处理消息失败: {}", message, e);
                responses.add("抱歉，处理这条消息时出现错误。");
            }
        }

        return responses;
    }

    /**
     * 获取客服Agent的工具和记忆统计信息
     *
     * @return 统计信息
     */
    public String getStatistics() {
        int toolCount = toolkit != null ? toolkit.getToolNames().size() : 0;
        Memory memory = getMemory();
        int memorySize = memory != null ? memory.getMessages().size() : 0;
        String memoryType = memory != null ? memory.getClass().getSimpleName() : "Unknown";

        StringBuilder stats = new StringBuilder();
        stats.append("客服Agent统计:\n");
        stats.append(String.format("- 注册工具数: %d\n", toolCount));
        stats.append(String.format("- 记忆类型: %s\n", memoryType));
        stats.append(String.format("- 当前记忆数: %d\n", memorySize));
        stats.append("- 记忆策略: 短期记忆（会话内）\n");
        stats.append(String.format("- RAG状态: %s\n", ragEnabled ? "已启用" : "未启用"));

        if (ragEnabled) {
            if (productKnowledge.isPresent()) {
                stats.append(String.format("- 产品知识库: %s\n",
                    productKnowledge.get().getStatistics()));
            }
            if (faqKnowledge.isPresent()) {
                stats.append(String.format("- FAQ知识库: %s\n",
                    faqKnowledge.get().getStatistics()));
            }
        }

        return stats.toString();
    }

    /**
     * 重置客服会话
     */
    public void resetSession() {
        clearMemory();
        log.info("客服Agent会话已重置");
    }

    /**
     * 搜索客服历史记录
     *
     * <p>使用关键词检索功能搜索历史对话。</p>
     *
     * @param keyword 关键词
     * @return 匹配的历史消息数量
     */
    public int searchHistory(String keyword) {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        int count = 0;
        for (io.agentscope.core.message.Msg msg : messages) {
            if (msg.getTextContent() != null &&
                    msg.getTextContent().toLowerCase().contains(keyword.toLowerCase())) {
                count++;
            }
        }

        log.info("搜索关键词[{}]: 找到{}条匹配", keyword, count);
        return count;
    }

    /**
     * 获取最近的客服对话
     *
     * <p>用于快速了解最近的对话上下文。</p>
     *
     * @param count 消息数量
     * @return 最近的对话列表
     */
    public List<String> getRecentConversations(int count) {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        List<String> recent = new ArrayList<>();
        int fromIndex = Math.max(0, messages.size() - count);

        for (int i = fromIndex; i < messages.size(); i++) {
            io.agentscope.core.message.Msg msg = messages.get(i);
            recent.add(msg.getTextContent());
        }

        log.debug("获取最近{}条对话", recent.size());
        return recent;
    }

    /**
     * 压缩客服记忆
     *
     * <p>当记忆过长时，压缩记忆以保持响应速度。</p>
     */
    public void compressMemory() {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        // 客服Agent使用滑动窗口策略，保留最近30条消息
        int windowSize = 30;
        if (messages.size() > windowSize) {
            int fromIndex = messages.size() - windowSize;

            // 清空并重新添加
            memory.clear();
            for (int i = fromIndex; i < messages.size(); i++) {
                memory.addMessage(messages.get(i));
            }

            log.info("客服记忆压缩完成: {}条 -> {}条消息",
                    messages.size(), windowSize);
        }
    }

    /**
     * 获取客服会话时长
     *
     * @return 会话时长（秒）
     */
    public long getSessionDuration() {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        if (messages.isEmpty()) {
            return 0;
        }

        // 获取第一条和最后一条消息的时间
        Instant firstTime = extractMessageTime(messages.get(0));
        Instant lastTime = extractMessageTime(messages.get(messages.size() - 1));

        return java.time.Duration.between(firstTime, lastTime).getSeconds();
    }

    /**
     * 提取消息时间
     */
    private Instant extractMessageTime(io.agentscope.core.message.Msg msg) {
        try {
            if (msg.getMetadata() != null) {
                Object timeObj = msg.getMetadata().get("timestamp");
                if (timeObj instanceof Instant) {
                    return (Instant) timeObj;
                } else if (timeObj instanceof Long) {
                    return Instant.ofEpochMilli((Long) timeObj);
                } else if (timeObj instanceof String) {
                    return Instant.parse((String) timeObj);
                }
            }
        } catch (Exception e) {
            log.debug("提取消息时间失败: {}", e.getMessage());
        }
        return Instant.now();
    }
}
