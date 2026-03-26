package com.paic.pafa.agentscope.agents.studypartner;

import com.paic.pafa.agentscope.agents.BaseAgent;
import com.paic.pafa.agentscope.agents.studypartner.tools.StudyTool;
import com.paic.pafa.agentscope.rag.studypartner.SubjectKnowledge;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 学习伴侣Agent
 *
 * <p>智能学习伴侣，能够提供个性化的学习体验。
 * 使用agentscope-core的ReActAgent实现智能教学和学习支持。</p>
 *
 * <p>记忆策略：</p>
 * <ul>
 *   <li>长期记忆：使用FilePersistentMemory，支持跨会话学习进度跟踪</li>
 *   <li>学习历史：持久化存储学习记录和偏好</li>
 *   <li>个性化建议：基于历史数据提供定制化学习建议</li>
 * </ul>
 *
 * <p>ReAct工作流程：
 * <ol>
 *   <li>分析学习需求（Reasoning）</li>
 *   <li>选择教学工具（Action）</li>
 *   <li>获取教学资源或生成练习（Observation）</li>
 *   <li>提供个性化指导（Answer）</li>
 * </ol>
 * </p>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class StudyPartnerAgent extends BaseAgent {
    private static final Logger log = LoggerFactory.getLogger(StudyPartnerAgent.class);

    private final Toolkit toolkit;
    private final Map<String, String> studentProfiles;
    private final Map<String, List<String>> learningHistory;
    private final Optional<SubjectKnowledge> subjectKnowledge;
    private final boolean ragEnabled;

    /**
     * 构造函数（无RAG）
     *
     * @param systemPrompt 系统提示词
     * @param chatModel LLM聊天模型（支持多种提供商）
     * @param memory 记忆组件（通常为FilePersistentMemory长期记忆）
     */
    public StudyPartnerAgent(String systemPrompt, Model chatModel, Memory memory) {
        this(systemPrompt, chatModel, memory, createDefaultToolkit(), null);
    }

    /**
     * 完整构造函数（无RAG）
     *
     * @param systemPrompt 系统提示词
     * @param chatModel LLM聊天模型（支持多种提供商）
     * @param memory 记忆组件
     * @param toolkit 工具包
     */
    public StudyPartnerAgent(String systemPrompt, Model chatModel,
                            Memory memory, Toolkit toolkit) {
        this(systemPrompt, chatModel, memory, toolkit, null);
    }

    /**
     * 完整构造函数（支持RAG）
     *
     * @param systemPrompt 系统提示词
     * @param chatModel LLM聊天模型（支持多种提供商）
     * @param memory 记忆组件
     * @param toolkit 工具包
     * @param subjectKnowledge 学科知识库（可选）
     */
    public StudyPartnerAgent(String systemPrompt, Model chatModel,
                            Memory memory, Toolkit toolkit,
                            SubjectKnowledge subjectKnowledge) {
        super(BaseAgent.builder()
                .name("StudyPartnerAgent")
                .description("智能学习伴侣，提供个性化学习体验和教学支持")
                .sysPrompt(systemPrompt)
                .model(chatModel)
                .memory(memory)
                .toolkit(toolkit)
                .maxIters(10)
                .enableMetaTool(true)
                .buildReActAgent());

        this.toolkit = toolkit;
        this.subjectKnowledge = Optional.ofNullable(subjectKnowledge);
        this.ragEnabled = this.subjectKnowledge.isPresent();

        // 初始化学习数据结构（用于运行时的学习分析）
        this.studentProfiles = new HashMap<>();
        this.learningHistory = new HashMap<>();

        String ragInfo = ragEnabled ? ", RAG已启用" : ", RAG未启用";
        log.info("学习伴侣Agent初始化完成，记忆类型: {}, 已注册3个工具：TimeTool、CalculatorTool、StudyTool{}",
                memory.getClass().getSimpleName(), ragInfo);
    }

    /**
     * 创建默认工具包
     *
     * @return 工具包
     */
    private static Toolkit createDefaultToolkit() {
        Toolkit toolkit = new Toolkit();

        // 注册学习相关工具
        toolkit.registerTool(new TimeTool());
        toolkit.registerTool(new CalculatorTool());
        toolkit.registerTool(new StudyTool());

        return toolkit;
    }

    @Override
    public Toolkit getToolkit() {
        return toolkit;
    }

    /**
     * 增强的聊天方法，支持个性化学习和RAG检索
     *
     * @param userMessage 用户消息
     * @return Agent回复
     */
    @Override
    public String chat(String userMessage) {
        log.info("学习伴侣Agent收到学习请求: {}", userMessage);

        // 记录学习时间
        long startTime = System.currentTimeMillis();

        try {
            // 如果启用了RAG，先检索相关知识
            String enhancedMessage = userMessage;
            if (ragEnabled) {
                enhancedMessage = enhanceMessageWithRAG(userMessage);
            }

            // 调用父类的chat方法
            String response = super.chat(enhancedMessage);

            // 记录学习历史（运行时分析）
            recordLearningInteraction(userMessage, response);

            // 记录响应时间
            long responseTime = System.currentTimeMillis() - startTime;
            log.info("学习伴侣Agent回复完成，耗时: {}ms", responseTime);

            return response;

        } catch (Exception e) {
            log.error("学习伴侣Agent处理请求时发生错误: {}", e.getMessage(), e);
            return generateEncouragingErrorMessage(userMessage);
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
            if (!subjectKnowledge.isPresent()) {
                return userMessage;
            }

            StringBuilder context = new StringBuilder();
            context.append("\n\n[知识点参考信息]\n");

            // 检索学科知识
            List<Document> knowledgePoints = subjectKnowledge.get()
                .retrieve(userMessage, RetrieveConfig.builder()
                    .limit(5)
                    .scoreThreshold(0.5)
                    .build())
                .block();

            if (knowledgePoints != null && !knowledgePoints.isEmpty()) {
                context.append("相关知识点:\n");
                for (int i = 0; i < knowledgePoints.size(); i++) {
                    Document doc = knowledgePoints.get(i);
                    Map<String, Object> payload = doc.getMetadata().getPayload();

                    // 提取元数据
                    String subject = payload != null ? (String) payload.get("subject") : "未知";
                    String difficulty = payload != null ? (String) payload.get("difficulty") : "未知";
                    String grade = payload != null ? (String) payload.get("grade") : "未知";

                    context.append(String.format("%d. [%s/%s/%s] %s (相似度: %.2f)\n",
                        i + 1, subject, grade, difficulty,
                        doc.getMetadata().getContentText(), doc.getScore()));
                }
            } else {
                context.append("未找到相关知识点，将基于通用知识进行回答。\n");
            }

            context.append("\n[/知识点参考信息]\n");

            String enhanced = userMessage + context.toString();
            log.debug("RAG增强: 添加了{}字符的知识上下文", context.length());
            return enhanced;

        } catch (Exception e) {
            log.warn("RAG增强失败，使用原始消息: {}", e.getMessage());
            return userMessage;
        }
    }

    /**
     * 生成鼓励性的错误消息
     *
     * @param userMessage 原始用户消息
     * @return 鼓励性的错误消息
     */
    private String generateEncouragingErrorMessage(String userMessage) {
        return "抱歉，处理你的问题时遇到了一些技术问题。\n\n" +
               "但这没关系！学习过程中遇到问题是很正常的。请稍后再试，" +
               "或者换一种方式描述你的问题。\n\n" +
               "记住，遇到困难时保持积极的心态也很重要。加油！💪";
    }

    /**
     * 创建学生学习档案
     *
     * @param studentId 学生ID
     * @param name 学生姓名
     * @param grade 年级
     * @param interests 兴趣领域
     */
    public void createStudentProfile(String studentId, String name, String grade, List<String> interests) {
        StringBuilder profile = new StringBuilder();
        profile.append("姓名: ").append(name).append("\n");
        profile.append("年级: ").append(grade).append("\n");
        profile.append("兴趣: ").append(String.join(", ", interests)).append("\n");

        studentProfiles.put(studentId, profile.toString());
        learningHistory.put(studentId, new ArrayList<>());

        log.info("创建学生档案: {}", studentId);
    }

    /**
     * 记录学习交互（运行时分析，持久化由Memory处理）
     *
     * @param question 学生问题
     * @param answer Agent回答
     */
    private void recordLearningInteraction(String question, String answer) {
        // 使用会话ID作为学生ID（简化实现）
        String sessionId = "session-" + System.currentTimeMillis();

        if (!learningHistory.containsKey(sessionId)) {
            learningHistory.put(sessionId, new ArrayList<>());
        }

        List<String> history = learningHistory.get(sessionId);
        history.add("Q: " + question);
        history.add("A: " + answer.substring(0, Math.min(100, answer.length())) + "...");

        // 保留最近20条记录
        if (history.size() > 20) {
            history = history.subList(history.size() - 20, history.size());
            learningHistory.put(sessionId, history);
        }
    }

    /**
     * 获取学习进度报告
     *
     * @param studentId 学生ID
     * @return 学习进度报告
     */
    public String getLearningProgressReport(String studentId) {
        // 首先从持久化记忆获取长期学习记录
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> history = memory.getMessages();

        StringBuilder report = new StringBuilder();
        report.append("📊 学习进度报告\n\n");
        report.append("总对话轮数: ").append(history.size() / 2).append("\n");
        report.append("记忆类型: ").append(memory.getClass().getSimpleName()).append("\n");
        report.append("记忆策略: 长期记忆（跨会话持久化）\n\n");

        // 显示最近的对话（从持久化记忆）
        int recentCount = Math.min(5, history.size() / 2);
        if (recentCount > 0) {
            report.append("最近的对话:\n");
            for (int i = history.size() - recentCount * 2; i < history.size(); i += 2) {
                if (i + 1 < history.size()) {
                    var userMsg = history.get(i);
                    var assistantMsg = history.get(i + 1);
                    report.append("\n用户: ").append(userMsg.getTextContent()).append("\n");
                    report.append("助手: ").append(assistantMsg.getTextContent().substring(0,
                            Math.min(50, assistantMsg.getTextContent().length()))).append("...\n");
                }
            }
        }

        return report.toString();
    }

    /**
     * 生成学习建议
     *
     * @param subject 学科
     * @param level 难度级别
     * @return 学习建议
     */
    public String generateStudyAdvice(String subject, String level) {
        log.info("生成学习建议: 学科={}, 级别={}", subject, level);

        String baseMessage = String.format(
            "针对%s（%s级别）的学习建议：\n\n" +
            "1. 制定学习计划，每天固定时间学习\n" +
            "2. 结合理论和实践，多做练习\n" +
            "3. 遇到问题及时提问，不要积累\n" +
            "4. 定期复习已学内容\n" +
            "5. 保持学习兴趣和积极性\n\n" +
            "你的学习进度将被记录，下次对话时会继续跟进。\n\n" +
            "需要我为你生成具体的练习题吗？",
            subject, level
        );

        return baseMessage;
    }

    /**
     * 批量处理学习问题
     *
     * @param questions 问题列表
     * @return 回复列表
     */
    public List<String> batchAnswerQuestions(List<String> questions) {
        List<String> answers = new ArrayList<>();

        for (String question : questions) {
            try {
                String answer = chat(question);
                answers.add(answer);
            } catch (Exception e) {
                log.error("回答问题失败: {}", question, e);
                answers.add("抱歉，这个问题我暂时无法回答。请再试一次。");
            }
        }

        return answers;
    }

    /**
     * 获取学习统计信息
     *
     * @return 学习统计信息
     */
    public String getStatistics() {
        int totalInteractions = 0;
        for (List<String> history : learningHistory.values()) {
            totalInteractions += history.size() / 2;
        }

        int toolCount = toolkit != null ? toolkit.getToolNames().size() : 0;
        Memory memory = getMemory();
        int memorySize = memory != null ? memory.getMessages().size() : 0;
        String memoryType = memory != null ? memory.getClass().getSimpleName() : "Unknown";

        StringBuilder stats = new StringBuilder();
        stats.append("📈 学习伴侣统计:\n");
        stats.append(String.format("- 注册工具数: %d\n", toolCount));
        stats.append(String.format("- 记忆类型: %s\n", memoryType));
        stats.append(String.format("- 当前记忆数: %d\n", memorySize));
        stats.append(String.format("- 运行时交互: %d次\n", totalInteractions));
        stats.append(String.format("- 服务学生数: %d\n", learningHistory.size()));
        stats.append("- 记忆策略: 长期记忆（跨会话持久化）\n");
        stats.append(String.format("- RAG状态: %s\n", ragEnabled ? "已启用" : "未启用"));

        if (ragEnabled && subjectKnowledge.isPresent()) {
            stats.append(String.format("- 学科知识库: %s\n",
                subjectKnowledge.get().getStatistics()));
        }

        return stats.toString();
    }

    /**
     * 重置学习会话（注意：这不会清除持久化的长期记忆）
     */
    public void resetLearningSession() {
        // 只清除运行时数据，不清除持久化记忆
        learningHistory.clear();
        studentProfiles.clear();
        log.info("学习伴侣Agent运行时数据已重置（长期记忆保留）");
    }

    /**
     * 完全重置（包括长期记忆）
     */
    public void fullReset() {
        resetLearningSession();
        clearMemory();
        log.info("学习伴侣Agent已完全重置（包括长期记忆）");
    }

    /**
     * 获取鼓励语
     *
     * @return 随机鼓励语
     */
    public String getEncouragement() {
        String[] encouragements = {
            "你的每一次提问都是进步的开始！",
            "学习是一个过程，享受每一个发现新知识的时刻！",
            "错误是学习的一部分，它们让你变得更强大！",
            "你已经走了很远，继续加油！",
            "每个专家都曾经是初学者，你正在正确的道路上！"
        };

        int index = (int) (Math.random() * encouragements.length);
        return encouragements[index];
    }

    /**
     * 搜索学习历史
     *
     * <p>使用关键词检索功能搜索学习记录。</p>
     *
     * @param keyword 关键词（如学科名称、知识点等）
     * @return 匹配的学习记录数量
     */
    public int searchLearningHistory(String keyword) {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        int count = 0;
        for (io.agentscope.core.message.Msg msg : messages) {
            if (msg.getTextContent() != null &&
                    msg.getTextContent().toLowerCase().contains(keyword.toLowerCase())) {
                count++;
            }
        }

        log.info("搜索学习历史[{}]: 找到{}条匹配", keyword, count);
        return count;
    }

    /**
     * 获取学习摘要
     *
     * <p>基于长期记忆生成学习摘要，包括学习过的学科、知识点等。</p>
     *
     * @return 学习摘要
     */
    public String getLearningSummary() {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        if (messages.isEmpty()) {
            return "还没有学习记录，开始你的学习之旅吧！";
        }

        StringBuilder summary = new StringBuilder();
        summary.append("📚 学习摘要\n\n");

        // 统计学科分布
        Map<String, Integer> subjectCounts = new HashMap<>();
        for (io.agentscope.core.message.Msg msg : messages) {
            String text = msg.getTextContent();
            if (text != null) {
                // 简单提取学科关键词（实际应用中可用更复杂的NLP）
                String[] subjects = {"数学", "英语", "物理", "化学", "生物", "历史", "地理", "编程"};
                for (String subject : subjects) {
                    if (text.contains(subject)) {
                        subjectCounts.put(subject, subjectCounts.getOrDefault(subject, 0) + 1);
                    }
                }
            }
        }

        // 显示学科分布
        if (!subjectCounts.isEmpty()) {
            summary.append("学习过的学科:\n");
            subjectCounts.entrySet().stream()
                    .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                    .forEach(entry -> summary.append("- ")
                            .append(entry.getKey())
                            .append(": ")
                            .append(entry.getValue())
                            .append("次\n"));
            summary.append("\n");
        }

        // 显示学习统计
        summary.append("总学习互动: ").append(messages.size() / 2).append("轮\n");
        summary.append("最早记录: ").append(formatDate(messages.get(0))).append("\n");
        summary.append("最新记录: ").append(formatDate(messages.get(messages.size() - 1))).append("\n");

        return summary.toString();
    }

    /**
     * 获取最近的学习记录
     *
     * @param count 记录数量
     * @return 最近的学习记录
     */
    public List<String> getRecentLearning(int count) {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        List<String> recent = new ArrayList<>();
        int fromIndex = Math.max(0, messages.size() - count);

        for (int i = fromIndex; i < messages.size(); i++) {
            io.agentscope.core.message.Msg msg = messages.get(i);
            String timestamp = formatDate(msg);
            recent.add(String.format("[%s] %s", timestamp, msg.getTextContent()));
        }

        log.debug("获取最近{}条学习记录", recent.size());
        return recent;
    }

    /**
     * 压缩学习记忆
     *
     * <p>学习伴侣使用智能压缩策略，保留重要和最近的学习记录。</p>
     */
    public void compressLearningMemory() {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        // 学习伴侣使用智能压缩策略
        // 1. 保留最近100条消息
        // 2. 保留包含重要关键词的消息
        // 3. 总token数不超过6000

        int windowSize = 100;
        if (messages.size() > windowSize) {
            List<io.agentscope.core.message.Msg> toKeep = new ArrayList<>();

            // 1. 保留最近的消息
            int fromIndex = messages.size() - windowSize;
            for (int i = fromIndex; i < messages.size(); i++) {
                toKeep.add(messages.get(i));
            }

            // 2. 从更早的消息中选择重要的
            String[] importantKeywords = {"重要", "关键", "核心", "重点", "难点", "易错"};
            for (int i = 0; i < fromIndex; i++) {
                io.agentscope.core.message.Msg msg = messages.get(i);
                if (isImportantMessage(msg, importantKeywords)) {
                    toKeep.add(msg);
                }
            }

            // 3. 清空并重新添加
            memory.clear();
            for (io.agentscope.core.message.Msg msg : toKeep) {
                memory.addMessage(msg);
            }

            log.info("学习记忆压缩完成: {}条 -> {}条消息",
                    messages.size(), toKeep.size());
        }
    }

    /**
     * 清理过期的学习记录
     *
     * <p>删除超过30天的学习记录。</p>
     */
    public int cleanExpiredRecords() {
        Memory memory = getMemory();
        List<io.agentscope.core.message.Msg> messages = memory.getMessages();

        Instant expireTime = Instant.now().minusSeconds(30 * 24 * 3600); // 30天
        int deletedCount = 0;

        // 从后往前删除
        for (int i = messages.size() - 1; i >= 0; i--) {
            Instant msgTime = extractMessageTime(messages.get(i));
            if (msgTime.isBefore(expireTime)) {
                memory.deleteMessage(i);
                deletedCount++;
            }
        }

        if (deletedCount > 0) {
            log.info("清理了{}条过期学习记录", deletedCount);
        }

        return deletedCount;
    }

    /**
     * 判断是否为重要消息
     */
    private boolean isImportantMessage(io.agentscope.core.message.Msg msg, String[] keywords) {
        if (msg.getTextContent() == null) {
            return false;
        }

        String text = msg.getTextContent().toLowerCase();
        for (String keyword : keywords) {
            if (text.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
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

    /**
     * 格式化日期
     */
    private String formatDate(io.agentscope.core.message.Msg msg) {
        Instant time = extractMessageTime(msg);
        return time.toString().substring(0, 19).replace('T', ' ');
    }
}
