package com.paic.pafa.agentscope.agents.studypartner.tools;

import com.paic.pafa.agentscope.agents.studypartner.tools.StudyTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * 学习伴侣MCP工具
 *
 * <p>通过MCP协议连接外部学习服务，提供知识查询、练习题生成等功能。
 * 当MCP服务不可用时，自动降级到本地StudyTool。</p>
 *
 * <p>MCP (Model Context Protocol) 工具设计：</p>
 * <ul>
 *   <li>优先使用MCP远程服务调用</li>
 *   <li>MCP失败时自动降级到本地工具</li>
 *   <li>支持配置开关控制</li>
 *   <li>与现有StudyTool保持一致的接口</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class McpStudyPartnerTool {
    private static final Logger log = LoggerFactory.getLogger(McpStudyPartnerTool.class);

    private final StudyTool localTool;
    private final String serverUrl;
    private final boolean enabled;
    private final int timeout;

    /**
     * 构造函数
     *
     * @param serverUrl MCP服务器URL
     * @param enabled 是否启用MCP
     * @param timeout 超时时间（毫秒）
     */
    public McpStudyPartnerTool(String serverUrl, boolean enabled, int timeout) {
        this.serverUrl = serverUrl;
        this.enabled = enabled;
        this.timeout = timeout;
        this.localTool = new StudyTool();

        log.info("学习伴侣MCP工具初始化: serverUrl={}, enabled={}, timeout={}ms",
                serverUrl, enabled, timeout);
    }

    /**
     * 默认构造函数（MCP禁用，仅使用本地工具）
     */
    public McpStudyPartnerTool() {
        this("http://localhost:3001/mcp", false, 5000);
    }

    /**
     * 查询知识点
     *
     * @param topic 知识主题
     * @return 知识点解释
     */
    public String queryKnowledge(String topic) {
        if (topic == null || topic.trim().isEmpty()) {
            return "请提供要查询的知识主题";
        }

        log.debug("查询知识点: {}", topic);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                String result = callMcpService("query_knowledge", Map.of("topic", topic));
                if (result != null) {
                    log.info("MCP服务查询知识点成功: {}", topic);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务查询知识点失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.queryKnowledge(topic);
    }

    /**
     * 获取学习建议
     *
     * @param subject 学科
     * @param level 学习难度
     * @return 学习建议
     */
    public String getStudySuggestion(String subject, String level) {
        if (subject == null || subject.trim().isEmpty()) {
            return "请提供学科名称";
        }

        log.debug("获取学习建议: {}, 级别: {}", subject, level);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                Map<String, Object> params = Map.of(
                        "subject", subject,
                        "level", level != null ? level : "中级"
                );
                String result = callMcpService("get_study_suggestion", params);
                if (result != null) {
                    log.info("MCP服务获取学习建议成功: {}", subject);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务获取学习建议失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.getStudySuggestion(subject, level);
    }

    /**
     * 生成练习题
     *
     * @param subject 学科
     * @param topic 主题
     * @param count 题目数量
     * @return 练习题
     */
    public String generateExercise(String subject, String topic, Integer count) {
        if (subject == null || subject.trim().isEmpty()) {
            return "请提供学科名称";
        }

        int questionCount = (count == null || count < 1 || count > 10) ? 3 : count;

        log.debug("生成练习题: {}, 主题: {}, 数量: {}", subject, topic, questionCount);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                Map<String, Object> params = Map.of(
                        "subject", subject,
                        "topic", topic != null ? topic : "综合",
                        "count", questionCount
                );
                String result = callMcpService("generate_exercise", params);
                if (result != null) {
                    log.info("MCP服务生成练习题成功: {}", subject);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务生成练习题失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.generateExercise(subject, topic, count);
    }

    /**
     * 检查答案
     *
     * @param question 题目
     * @param answer 用户答案
     * @return 评价和正确答案
     */
    public String checkAnswer(String question, String answer) {
        if (question == null || answer == null) {
            return "请提供题目和答案";
        }

        log.debug("检查答案");

        // 尝试使用MCP服务
        if (enabled) {
            try {
                Map<String, Object> params = Map.of(
                        "question", question,
                        "answer", answer
                );
                String result = callMcpService("check_answer", params);
                if (result != null) {
                    log.info("MCP服务检查答案成功");
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务检查答案失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.checkAnswer(question, answer);
    }

    /**
     * 记录学习进度
     *
     * @param sessionId 会话ID
     * @param subject 学科
     * @param topic 主题
     * @param mastery 掌握程度（1-5分）
     * @return 记录结果
     */
    public String recordProgress(String sessionId, String subject, String topic, Integer mastery) {
        if (sessionId == null || subject == null) {
            return "缺少必要参数";
        }

        int masteryLevel = (mastery == null || mastery < 1 || mastery > 5) ? 3 : mastery;

        log.debug("记录学习进度: {} - {} - {} - {}分", sessionId, subject, topic, masteryLevel);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                Map<String, Object> params = Map.of(
                        "sessionId", sessionId,
                        "subject", subject,
                        "topic", topic != null ? topic : "",
                        "mastery", masteryLevel
                );
                String result = callMcpService("record_progress", params);
                if (result != null) {
                    log.info("MCP服务记录学习进度成功: {}", subject);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务记录学习进度失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.recordProgress(sessionId, subject, topic, mastery);
    }

    /**
     * 获取学习资源推荐
     *
     * @param subject 学科
     * @return 学习资源推荐
     */
    public String getLearningResources(String subject) {
        if (subject == null || subject.trim().isEmpty()) {
            return "请提供学科名称";
        }

        log.debug("获取学习资源: {}", subject);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                String result = callMcpService("get_learning_resources", Map.of("subject", subject));
                if (result != null) {
                    log.info("MCP服务获取学习资源成功: {}", subject);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务获取学习资源失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.getLearningResources(subject);
    }

    /**
     * 调用MCP服务（模拟实现）
     *
     * <p>实际实现中，这里应该使用agentscope-core的MCP客户端组件。</p>
     * <p>当前版本为模拟实现，返回null触发降级到本地工具。</p>
     *
     * @param method 方法名
     * @param params 参数
     * @return MCP服务返回结果，失败返回null
     */
    private String callMcpService(String method, Map<String, Object> params) {
        log.debug("模拟调用MCP服务: {} -> {}", serverUrl, method);

        // TODO: 实际实现时，这里应该使用agentscope-core的MCP客户端
        // 例如：
        // McpClient client = McpClientBuilder.create(serverUrl).build();
        // return client.call(method, params);

        // 当前模拟实现：返回null触发降级
        log.debug("MCP服务暂未实际实现，返回null以触发降级");
        return null;
    }

    /**
     * 检查MCP服务是否可用
     *
     * @return 是否可用
     */
    public boolean isMcpAvailable() {
        if (!enabled) {
            return false;
        }

        try {
            // 尝试调用健康检查接口
            return callMcpService("health_check", Map.of()) != null;
        } catch (Exception e) {
            log.debug("MCP服务健康检查失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取MCP配置信息
     *
     * @return 配置信息字符串
     */
    public String getMcpInfo() {
        return String.format(
                "学习伴侣MCP工具配置:\n" +
                "- 服务器URL: %s\n" +
                "- 启用状态: %s\n" +
                "- 超时时间: %dms\n" +
                "- 服务可用: %s\n" +
                "- 降级策略: %s",
                serverUrl,
                enabled ? "已启用" : "已禁用",
                timeout,
                isMcpAvailable() ? "是" : "否",
                enabled ? "MCP失败时自动降级到本地工具" : "仅使用本地工具"
        );
    }
}
