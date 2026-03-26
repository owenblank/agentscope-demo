package com.paic.pafa.agentscope.controller;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.paic.pafa.agentscope.agents.AgentFactory;
import com.paic.pafa.agentscope.agents.BaseAgent;
import com.paic.pafa.agentscope.controller.dto.ChatRequest;
import com.paic.pafa.agentscope.controller.dto.ChatResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Agent控制器
 *
 * <p>提供REST API接口供外部调用Agent服务。</p>
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 */

@RestController
@RequestMapping("/api/agents")
public class AgentController {
private static final Logger log = LoggerFactory.getLogger(AgentController.class);

    private final AgentFactory agentFactory;

    public AgentController(AgentFactory agentFactory) {
        this.agentFactory = agentFactory;
    }

    /**
     * 聊天接口
     *
     * @param request 聊天请求
     * @return 聊天响应
     */
    @PostMapping("/chat")
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        try {
            // 参数验证
            if (request.getAgentType() == null || request.getAgentType().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ChatResponse.error("agentType不能为空"));
            }

            if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(ChatResponse.error("message不能为空"));
            }

            // 生成或获取会话ID
            String sessionId = request.getSessionId();
            if (sessionId == null || sessionId.trim().isEmpty()) {
                sessionId = UUID.randomUUID().toString();
                log.debug("生成新的会话ID: {}", sessionId);
            }

            // 创建或获取Agent
            BaseAgent agent = agentFactory.createAgent(request.getAgentType(), sessionId);

            // 如果需要清空历史
            if (Boolean.TRUE.equals(request.getClearHistory())) {
                agent.clearMemory();
                log.debug("清空会话 {} 的历史记录", sessionId);
            }

            // 调用Agent进行对话
            long startTime = System.currentTimeMillis();
            String reply = agent.chat(request.getMessage());
            long duration = System.currentTimeMillis() - startTime;

            log.info("Agent {} 处理消息完成，耗时: {}ms", request.getAgentType(), duration);

            // 构建响应
            ChatResponse response = ChatResponse.success(
                reply,
                sessionId,
                request.getAgentType(),
                agent.getName(),
                agent.getHistory()
            );

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            log.error("不支持的Agent类型: {}", request.getAgentType(), e);
            return ResponseEntity.badRequest()
                .body(ChatResponse.error("不支持的Agent类型: " + request.getAgentType()));

        } catch (Exception e) {
            log.error("处理聊天请求时发生错误", e);
            return ResponseEntity.internalServerError()
                .body(ChatResponse.error("服务器错误: " + e.getMessage()));
        }
    }

    /**
     * 清空会话历史
     *
     * @param agentType Agent类型
     * @param sessionId 会话ID
     * @return 操作结果
     */
    @DeleteMapping("/history")
    public ResponseEntity<ChatResponse> clearHistory(
        @RequestParam String agentType,
        @RequestParam String sessionId
    ) {
        try {
            BaseAgent agent = agentFactory.createAgent(agentType, sessionId);
            agent.clearMemory();

            log.info("清空会话历史: agentType={}, sessionId={}", agentType, sessionId);

            return ResponseEntity.ok(
                ChatResponse.builder()
                    .sessionId(sessionId)
                    .agentType(agentType)
                    .agentName(agent.getName())
                    .reply("会话历史已清空")
                    .timestamp(System.currentTimeMillis())
                    .success(true)
                    .build()
            );

        } catch (Exception e) {
            log.error("清空会话历史时发生错误", e);
            return ResponseEntity.internalServerError()
                .body(ChatResponse.error("清空失败: " + e.getMessage()));
        }
    }

    /**
     * 获取支持的Agent类型列表
     *
     * @return Agent类型列表
     */
    @GetMapping("/types")
    public ResponseEntity<?> getAgentTypes() {
        return ResponseEntity.ok(new Object[]{
            new AgentTypeInfo("customer-service", "智能客服助手", "处理订单查询、产品咨询、售后支持"),
            new AgentTypeInfo("study-partner", "学习伴侣", "提供个性化学习体验，支持知识讲解和练习")
        });
    }

    /**
     * 健康检查接口
     *
     * @return 健康状态
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(new Object(){
            public final String status = "UP";
            public final String service = "AgentScope Demo";
            public final long timestamp = System.currentTimeMillis();
        });
    }

    /**
     * Agent类型信息
     */
    private record AgentTypeInfo(
        String type,
        String name,
        String description
    ) {}
}
