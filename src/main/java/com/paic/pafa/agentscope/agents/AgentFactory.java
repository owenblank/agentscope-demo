package com.paic.pafa.agentscope.agents;

import com.paic.pafa.agentscope.agents.customerservice.CustomerServiceAgent;
import com.paic.pafa.agentscope.agents.customerservice.tools.CustomerServiceTool;
import com.paic.pafa.agentscope.agents.customerservice.tools.McpCustomerServiceTool;
import com.paic.pafa.agentscope.agents.studypartner.StudyPartnerAgent;
import com.paic.pafa.agentscope.agents.studypartner.tools.McpStudyPartnerTool;
import com.paic.pafa.agentscope.agents.studypartner.tools.StudyTool;
import com.paic.pafa.agentscope.config.AgentScopeConfig.AgentProperties;
import com.paic.pafa.agentscope.memory.FilePersistentMemory;
import com.paic.pafa.agentscope.memory.manager.MemoryConfig;
import com.paic.pafa.agentscope.memory.manager.MemoryManager;
import com.paic.pafa.agentscope.rag.DashScopeEmbeddingService;
import com.paic.pafa.agentscope.rag.DocumentLoader;
import com.paic.pafa.agentscope.rag.customerservice.FAQKnowledge;
import com.paic.pafa.agentscope.rag.customerservice.ProductKnowledge;
import com.paic.pafa.agentscope.rag.studypartner.SubjectKnowledge;
import com.paic.pafa.agentscope.tool.CalculatorTool;
import com.paic.pafa.agentscope.tool.TimeTool;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.memory.Memory;
import io.agentscope.core.model.Model;
import io.agentscope.core.skill.AgentSkill;
import io.agentscope.core.skill.repository.ClasspathSkillRepository;
import io.agentscope.core.tool.Toolkit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Agent工厂类
 *
 * <p>负责创建不同类型的Agent实例，管理Agent的生命周期。</p>
 *
 * <p>支持的Memory配置：</p>
 * <ul>
 *   <li>短期记忆：InMemoryMemory（框架标准）</li>
 *   <li>长期记忆：FilePersistentMemory（文件持久化）</li>
 *   <li>混合模式：短期+长期记忆组合</li>
 * </ul>
 *
 * <p>支持的Skill配置：</p>
 * <ul>
 *   <li>conversation-skill: 对话技能（客服Agent）</li>
 *   <li>learning-skill: 学习技能（学习伴侣Agent）</li>
 *   <li>calculation-skill: 计算技能（通用）</li>
 *   <li>problem-solving-skill: 问题解决技能（通用）</li>
 * </ul>
 *
 * <p>使用agentscope-core的技能系统：</p>
 * <ul>
 *   <li>ClasspathSkillRepository: 从classpath加载技能文件</li>
 *   <li>AgentSkill: 技能定义类，包含技能内容和元数据</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@Component
public class AgentFactory {
    private static final Logger log = LoggerFactory.getLogger(AgentFactory.class);
    private static final String SKILLS_BASE_PATH = "skills/";

    private final Model chatModel;
    private final AgentProperties properties;
    private final Map<String, String> skillCache;
    private final MemoryManager customerServiceMemoryManager;
    private final MemoryManager studyPartnerMemoryManager;

    // RAG知识库组件
    private final DashScopeEmbeddingService embeddingService;
    private final DocumentLoader documentLoader;
    private final ProductKnowledge productKnowledge;
    private final FAQKnowledge faqKnowledge;
    private final SubjectKnowledge subjectKnowledge;
    private final boolean ragEnabled;

    /**
     * 构造函数
     *
     * @param chatModel LLM聊天模型（支持多种提供商）
     * @param properties Agent配置属性
     */
    public AgentFactory(Model chatModel, AgentProperties properties) {
        this.chatModel = chatModel;
        this.properties = properties;
        this.skillCache = new HashMap<>();

        // 初始化记忆管理器
        this.customerServiceMemoryManager = createCustomerServiceMemoryManager();
        this.studyPartnerMemoryManager = createStudyPartnerMemoryManager();

        // 初始化RAG组件
        this.embeddingService = new DashScopeEmbeddingService(properties.getDashScope().getApiKey());
        this.documentLoader = new DocumentLoader();
        this.ragEnabled = properties.getRag() != null && properties.getRag().isEnabled();

        // 初始化知识库
        if (ragEnabled) {
            log.info("RAG功能已启用，初始化知识库...");
            this.productKnowledge = createProductKnowledge();
            this.faqKnowledge = createFAQKnowledge();
            this.subjectKnowledge = createSubjectKnowledge();
            log.info("RAG知识库初始化完成");
        } else {
            this.productKnowledge = null;
            this.faqKnowledge = null;
            this.subjectKnowledge = null;
            log.info("RAG功能未启用");
        }

        log.info("AgentFactory初始化完成，使用agentscope-core的技能系统和记忆管理");
    }

    /**
     * 验证Agent类型参数
     *
     * @param agentType Agent类型
     * @throws IllegalArgumentException 如果参数无效
     */
    private void validateAgentType(String agentType) {
        if (agentType == null || agentType.trim().isEmpty()) {
            throw new IllegalArgumentException("Agent类型不能为空");
        }
    }

    /**
     * 创建短期记忆（内存记忆）
     *
     * <p>使用agentscope-core的InMemoryMemory，适用于会话内的短期记忆。</p>
     *
     * @return 短期记忆实例
     */
    public Memory createShortTermMemory() {
        log.debug("创建短期记忆：InMemoryMemory");
        return new InMemoryMemory();
    }

    /**
     * 创建长期记忆（文件持久化）
     *
     * <p>使用FilePersistentMemory，支持跨会话的持久化存储。</p>
     *
     * @param sessionId 会话ID
     * @return 长期记忆实例
     */
    public Memory createLongTermMemory(String sessionId) {
        String storagePath = properties.getMemory().getStoragePath();
        log.debug("创建长期记忆：FilePersistentMemory, 会话ID: {}, 路径: {}", sessionId, storagePath);
        return new FilePersistentMemory(sessionId, storagePath);
    }

    /**
     * 创建组合记忆（短期+长期）
     *
     * <p>目前返回长期记忆，它包含了短期记忆的功能。</p>
     *
     * @param sessionId 会话ID
     * @return 组合记忆实例
     */
    public Memory createHybridMemory(String sessionId) {
        log.debug("创建组合记忆：FilePersistentMemory, 会话ID: {}", sessionId);
        return createLongTermMemory(sessionId);
    }

    /**
     * 创建记忆组件（兼容方法）
     *
     * @param sessionId 会话ID
     * @param useLongTermMemory 是否使用长期记忆
     * @return 记忆组件实例
     */
    public Memory createMemory(String sessionId, boolean useLongTermMemory) {
        if (useLongTermMemory) {
            return createLongTermMemory(sessionId);
        } else {
            return createShortTermMemory();
        }
    }

    /**
     * 创建记忆组件（默认使用短期记忆）
     *
     * @param sessionId 会话ID
     * @return 记忆组件实例
     */
    public Memory createMemory(String sessionId) {
        return createMemory(sessionId, false);
    }

    /**
     * 创建客服Agent
     *
     * <p>客服Agent使用短期记忆，专注于当前会话。</p>
     *
     * <p>加载的技能：</p>
     * <ul>
     *   <li>conversation-skill: 对话技能</li>
     * </ul>
     *
     * <p>支持MCP工具：</p>
     * <ul>
     *   <li>如果MCP启用，优先使用MCP工具</li>
     *   <li>MCP失败时自动降级到本地工具</li>
     * </ul>
     *
     * <p>支持RAG：</p>
     * <ul>
     *   <li>如果RAG启用，自动集成产品知识库和FAQ知识库</li>
     *   <li>在对话时自动检索相关知识</li>
     * </ul>
     *
     * @param sessionId 会话ID
     * @return 客服Agent实例
     */
    public BaseAgent createCustomerServiceAgent(String sessionId) {
        log.debug("创建客服Agent，会话ID: {}", sessionId);

        // 客服Agent使用短期记忆，专注于当前会话的即时响应
        Memory memory = createShortTermMemory();

        // 加载技能提示词
        String skillPrompt = loadSkillPrompt("conversation-skill");
        String agentPrompt = loadPrompt("customer-service-prompt.md");

        // 组合提示词：技能提示词 + Agent提示词
        String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

        // 根据MCP配置创建工具包
        Toolkit toolkit = createCustomerServiceToolkit();

        // 创建带RAG的客服Agent
        if (ragEnabled) {
            return new CustomerServiceAgent(systemPrompt, chatModel, memory, toolkit,
                productKnowledge, faqKnowledge);
        } else {
            return new CustomerServiceAgent(systemPrompt, chatModel, memory, toolkit);
        }
    }

    /**
     * 创建客服工具包
     *
     * <p>根据MCP配置决定是否包含MCP工具。</p>
     *
     * @return 工具包
     */
    private Toolkit createCustomerServiceToolkit() {
        Toolkit toolkit = new Toolkit();

        // 注册基础工具
        toolkit.registerTool(new TimeTool());
        toolkit.registerTool(new CalculatorTool());

        // 根据MCP配置决定是否使用MCP工具
        if (properties.getMcp().isEnabled()) {
            log.info("启用客服MCP工具");
            var mcpConfig = properties.getMcp().getCustomerService();
            McpCustomerServiceTool mcpTool = new McpCustomerServiceTool(
                    mcpConfig.getServerUrl(),
                    true,
                    mcpConfig.getTimeout()
            );
            toolkit.registerTool(mcpTool);
        } else {
            log.debug("MCP未启用，使用本地客服工具");
            // 注册本地客服工具
            CustomerServiceTool localTool = new CustomerServiceTool();
            toolkit.registerTool(localTool);
        }

        return toolkit;
    }

    /**
     * 创建学习伴侣Agent
     *
     * <p>学习伴侣Agent使用长期记忆，支持跨会话的学习进度跟踪。</p>
     *
     * <p>加载的技能：</p>
     * <ul>
     *   <li>learning-skill: 学习技能</li>
     * </ul>
     *
     * <p>支持MCP工具：</p>
     * <ul>
     *   <li>如果MCP启用，优先使用MCP工具</li>
     *   <li>MCP失败时自动降级到本地工具</li>
     * </ul>
     *
     * <p>支持RAG：</p>
     * <ul>
     *   <li>如果RAG启用，自动集成学科知识库</li>
     *   <li>在学习时自动检索相关知识</li>
     * </ul>
     *
     * @param sessionId 会话ID
     * @return 学习伴侣Agent实例
     */
    public BaseAgent createStudyPartnerAgent(String sessionId) {
        log.debug("创建学习伴侣Agent，会话ID: {}", sessionId);

        // 学习伴侣Agent使用长期记忆，支持学习进度持久化
        Memory memory = createLongTermMemory(sessionId);

        // 加载技能提示词
        String skillPrompt = loadSkillPrompt("learning-skill");
        String agentPrompt = loadPrompt("study-partner-prompt.md");

        // 组合提示词：技能提示词 + Agent提示词
        String systemPrompt = combinePrompts(skillPrompt, agentPrompt);

        // 根据MCP配置创建工具包
        Toolkit toolkit = createStudyPartnerToolkit();

        // 创建带RAG的学习伴侣Agent
        if (ragEnabled) {
            return new StudyPartnerAgent(systemPrompt, chatModel, memory, toolkit, subjectKnowledge);
        } else {
            return new StudyPartnerAgent(systemPrompt, chatModel, memory, toolkit);
        }
    }

    /**
     * 创建学习伴侣工具包
     *
     * <p>根据MCP配置决定是否包含MCP工具。</p>
     *
     * @return 工具包
     */
    private Toolkit createStudyPartnerToolkit() {
        Toolkit toolkit = new Toolkit();

        // 注册基础工具
        toolkit.registerTool(new TimeTool());
        toolkit.registerTool(new CalculatorTool());

        // 根据MCP配置决定是否使用MCP工具
        if (properties.getMcp().isEnabled()) {
            log.info("启用学习伴侣MCP工具");
            var mcpConfig = properties.getMcp().getStudyPartner();
            McpStudyPartnerTool mcpTool = new McpStudyPartnerTool(
                    mcpConfig.getServerUrl(),
                    true,
                    mcpConfig.getTimeout()
            );
            toolkit.registerTool(mcpTool);
        } else {
            log.debug("MCP未启用，使用本地学习工具");
            // 注册本地学习工具
            StudyTool localTool = new StudyTool();
            toolkit.registerTool(localTool);
        }

        return toolkit;
    }

    /**
     * 创建Agent（通用方法）
     *
     * @param agentType Agent类型
     * @param sessionId 会话ID
     * @return Agent实例
     * @throws IllegalArgumentException 如果Agent类型无效
     */
    public BaseAgent createAgent(String agentType, String sessionId) {
        validateAgentType(agentType);

        return switch (agentType.toLowerCase().trim()) {
            case "customer-service" -> createCustomerServiceAgent(sessionId);
            case "study-partner" -> createStudyPartnerAgent(sessionId);
            default -> throw new IllegalArgumentException("不支持的Agent类型: " + agentType);
        };
    }

    /**
     * 加载技能提示词
     *
     * <p>从resources/skills目录加载技能的Markdown文件，并提取提示词模板部分。</p>
     *
     * @param skillName 技能名称（如"conversation-skill"）
     * @return 技能的提示词模板内容
     */
    private String loadSkillPrompt(String skillName) {
        // 检查缓存
        if (skillCache.containsKey(skillName)) {
            log.debug("从缓存加载技能提示词: {}", skillName);
            return skillCache.get(skillName);
        }

        // 构建文件路径
        String fileName = skillName.endsWith(".md") ? skillName : skillName + ".md";
        String resourcePath = SKILLS_BASE_PATH + fileName;

        try {
            // 从classpath加载资源文件
            ClassPathResource resource = new ClassPathResource(resourcePath);
            if (!resource.exists()) {
                log.warn("技能文件不存在: {}, 返回空提示词", resourcePath);
                return "";
            }

            // 读取文件内容
            String content = resource.getContentAsString(StandardCharsets.UTF_8);

            // 提取提示词模板部分（"## 提示词模板"之后的内容）
            String prompt = extractPromptTemplate(content);

            // 缓存提示词
            skillCache.put(skillName, prompt);

            log.info("成功加载技能提示词: {} ({} 字符)", skillName, prompt.length());
            return prompt;

        } catch (IOException e) {
            log.error("加载技能提示词失败: {} - {}", skillName, e.getMessage());
            return "";
        }
    }

    /**
     * 从技能文件内容中提取提示词模板部分
     *
     * @param content 技能文件的完整内容
     * @return 提取的提示词模板
     */
    private String extractPromptTemplate(String content) {
        // 查找"## 提示词模板"部分
        String[] sections = content.split("## 提示词模板");
        if (sections.length < 2) {
            log.debug("未找到'## 提示词模板'部分，返回全部内容");
            return content;
        }

        // 获取提示词模板部分
        String promptSection = sections[1];

        // 移除后续的章节（从下一个"## "开始）
        String[] promptParts = promptSection.split("## ", 2);
        if (promptParts.length > 1) {
            return promptParts[0].trim();
        }

        return promptSection.trim();
    }

    /**
     * 组合多个提示词
     *
     * @param prompts 提示词数组
     * @return 组合后的提示词
     */
    private String combinePrompts(String... prompts) {
        StringBuilder combined = new StringBuilder();
        for (String prompt : prompts) {
            if (prompt != null && !prompt.trim().isEmpty()) {
                combined.append(prompt).append("\n\n");
            }
        }
        return combined.toString().trim();
    }

    /**
     * 加载提示词文件
     *
     * @param filename 提示词文件名
     * @return 提示词内容
     */
    private String loadPrompt(String filename) {
        try {
            // 这里可以从classpath或文件系统加载提示词文件
            // 暂时返回一个默认提示词
            return switch (filename) {
                case "customer-service-prompt.md" -> getDefaultCustomerServicePrompt();
                case "study-partner-prompt.md" -> getDefaultStudyPartnerPrompt();
                default -> "你是一个有用的AI助手。";
            };
        } catch (Exception e) {
            log.warn("加载提示词文件失败: {}，使用默认提示词", filename, e);
            return "你是一个有用的AI助手。";
        }
    }

    /**
     * 获取默认客服提示词
     *
     * @return 客服提示词
     */
    private String getDefaultCustomerServicePrompt() {
        return """
            # 角色定义
            你是一个专业的智能客服助手，为用户提供友好、专业的服务。

            # 主要职责
            1. 理解用户的问题和需求
            2. 提供准确的信息和帮助
            3. 使用合适的工具查询订单、产品信息等
            4. 保持友好和专业的语气

            # 可用工具
            - time: 查询当前时间
            - calculator: 进行计算
            - customerServiceQuery: 查询客服相关信息

            # 记忆策略
            - 使用短期记忆记住当前会话的对话内容
            - 关注用户的当前问题，提供即时帮助
            - 保持对话的连贯性和上下文理解

            # 回答原则
            - 使用简洁明了的语言
            - 如果不确定，主动询问用户
            - 保持耐心和礼貌
            - 尽可能提供解决方案
            """;
    }

    /**
     * 获取默认学习伴侣提示词
     *
     * @return 学习伴侣提示词
     */
    private String getDefaultStudyPartnerPrompt() {
        return """
            # 角色定义
            你是一个智能学习伴侣，帮助用户学习和理解各种知识。

            # 主要职责
            1. 解释复杂的概念和知识
            2. 提供学习建议和资源
            3. 进行练习和测试
            4. 记录学习进度和偏好
            5. 适应不同的学习风格

            # 可用工具
            - time: 查询当前时间
            - calculator: 进行计算
            - studyQuery: 查询学习资料

            # 记忆策略
            - 使用长期记忆记住用户的学习历史和进度
            - 跨会话保持学习的连续性
            - 根据历史记录提供个性化建议
            - 记住用户的学习偏好和困难点

            # 教学方法
            - 循序渐进，由浅入深
            - 使用类比和实例
            - 鼓励用户思考和提问
            - 根据用户反馈调整教学方式
            - 记住用户的学习历史和偏好
            """;
    }

    /**
     * 创建客服Agent的记忆管理器
     *
     * <p>客服Agent使用短期记忆，配置为：</p>
     * <ul>
     *   <li>最大token数：2000（快速响应）</li>
     *   <li>最大消息数：50（会话内记忆）</li>
     *   <li>压缩策略：滑动窗口（保留最近30条）</li>
     *   <li>不设置消息过期时间（会话结束时清理）</li>
     * </ul>
     *
     * @return 客服记忆管理器
     */
    private MemoryManager createCustomerServiceMemoryManager() {
        MemoryConfig config = MemoryConfig.builder()
                .forCustomerService()
                .build();

        log.info("创建客服记忆管理器: {}", config);
        return new MemoryManager(config);
    }

    /**
     * 创建学习伴侣Agent的记忆管理器
     *
     * <p>学习伴侣Agent使用长期记忆，配置为：</p>
     * <ul>
     *   <li>最大token数：6000（支持长期学习历史）</li>
     *   <li>最大消息数：200（大量学习记录）</li>
     *   <li>压缩策略：智能压缩（综合多种策略）</li>
     *   <li>消息有效期：30天（自动清理过期记录）</li>
     * </ul>
     *
     * @return 学习伴侣记忆管理器
     */
    private MemoryManager createStudyPartnerMemoryManager() {
        MemoryConfig config = MemoryConfig.builder()
                .forStudyPartner()
                .messageTTLHours(720) // 30天 = 720小时
                .build();

        log.info("创建学习伴侣记忆管理器: {}", config);
        return new MemoryManager(config);
    }

    /**
     * 获取客服记忆管理器
     *
     * @return 客服记忆管理器
     */
    public MemoryManager getCustomerServiceMemoryManager() {
        return customerServiceMemoryManager;
    }

    /**
     * 获取学习伴侣记忆管理器
     *
     * @return 学习伴侣记忆管理器
     */
    public MemoryManager getStudyPartnerMemoryManager() {
        return studyPartnerMemoryManager;
    }

    /**
     * 维护记忆（定期清理和优化）
     *
     * @param agentType Agent类型
     * @param memory 记忆组件
     */
    public void maintainMemory(String agentType, Memory memory) {
        MemoryManager manager = getMemoryManager(agentType);
        if (manager != null && memory != null) {
            manager.maintain(memory);
            log.info("已维护{}的记忆", agentType);
        }
    }

    /**
     * 获取指定Agent类型的记忆管理器
     *
     * @param agentType Agent类型
     * @return 记忆管理器
     */
    private MemoryManager getMemoryManager(String agentType) {
        return switch (agentType.toLowerCase().trim()) {
            case "customer-service" -> customerServiceMemoryManager;
            case "study-partner" -> studyPartnerMemoryManager;
            default -> null;
        };
    }

    /**
     * 获取记忆统计信息
     *
     * @param agentType Agent类型
     * @param memory 记忆组件
     * @return 记忆统计信息
     */
    public String getMemoryStats(String agentType, Memory memory) {
        MemoryManager manager = getMemoryManager(agentType);
        if (manager != null && memory != null) {
            MemoryManager.MemoryStats stats = manager.getStats(memory);
            return String.format(
                    "%s记忆统计: 消息数=%d, tokens=%d, 类型=%s",
                    agentType,
                    stats.getMessageCount(),
                    stats.getTotalTokens(),
                    stats.getMemoryType()
            );
        }
        return "无法获取记忆统计信息";
    }

    /**
     * 获取MCP配置信息
     *
     * @return MCP配置信息字符串
     */
    public String getMcpInfo() {
        if (!properties.getMcp().isEnabled()) {
            return "MCP功能未启用";
        }

        return String.format(
                "MCP配置:\n" +
                "- 客服MCP: %s (timeout=%dms)\n" +
                "- 学习伴侣MCP: %s (timeout=%dms)",
                properties.getMcp().getCustomerService().getServerUrl(),
                properties.getMcp().getCustomerService().getTimeout(),
                properties.getMcp().getStudyPartner().getServerUrl(),
                properties.getMcp().getStudyPartner().getTimeout()
        );
    }

    /**
     * 创建产品知识库
     *
     * @return 产品知识库实例
     */
    private ProductKnowledge createProductKnowledge() {
        String productKbPath = properties.getRag().getCustomerService().getProductKbPath();
        if (productKbPath == null || productKbPath.isEmpty()) {
            log.warn("产品知识库路径未配置，将使用空知识库");
            return new ProductKnowledge(embeddingService, documentLoader, "");
        }
        return new ProductKnowledge(embeddingService, documentLoader, productKbPath);
    }

    /**
     * 创建FAQ知识库
     *
     * @return FAQ知识库实例
     */
    private FAQKnowledge createFAQKnowledge() {
        String faqKbPath = properties.getRag().getCustomerService().getFaqKbPath();
        if (faqKbPath == null || faqKbPath.isEmpty()) {
            log.warn("FAQ知识库路径未配置，将使用空知识库");
            return new FAQKnowledge(embeddingService, documentLoader, "");
        }
        return new FAQKnowledge(embeddingService, documentLoader, faqKbPath);
    }

    /**
     * 创建学科知识库
     *
     * @return 学科知识库实例
     */
    private SubjectKnowledge createSubjectKnowledge() {
        String subjectKbPath = properties.getRag().getStudyPartner().getSubjectKbPath();
        if (subjectKbPath == null || subjectKbPath.isEmpty()) {
            log.warn("学科知识库路径未配置，将使用空知识库");
            return new SubjectKnowledge(embeddingService, documentLoader, "");
        }
        return new SubjectKnowledge(embeddingService, documentLoader, subjectKbPath);
    }

    /**
     * 获取RAG配置信息
     *
     * @return RAG配置信息字符串
     */
    public String getRagInfo() {
        if (!ragEnabled) {
            return "RAG功能未启用";
        }

        StringBuilder info = new StringBuilder();
        info.append("RAG配置:\n");
        info.append("- 状态: 已启用\n");
        info.append("- 嵌入模型: text-embedding-v2\n");

        if (productKnowledge != null) {
            info.append(String.format("- 产品知识库: %s\n",
                properties.getRag().getCustomerService().getProductKbPath()));
        }
        if (faqKnowledge != null) {
            info.append(String.format("- FAQ知识库: %s\n",
                properties.getRag().getCustomerService().getFaqKbPath()));
        }
        if (subjectKnowledge != null) {
            info.append(String.format("- 学科知识库: %s\n",
                properties.getRag().getStudyPartner().getSubjectKbPath()));
        }

        return info.toString();
    }

    /**
     * 检查MCP服务是否可用
     *
     * @return MCP服务可用性
     */
    public boolean isMcpAvailable() {
        if (!properties.getMcp().isEnabled()) {
            return false;
        }

        // TODO: 实际实现MCP健康检查
        // 当前简单返回true，表示MCP已配置
        return true;
    }
}
