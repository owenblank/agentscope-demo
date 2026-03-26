package com.paic.pafa.agentscope.controller.dto;

/**
 * 聊天请求DTO
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 */
public class ChatRequest {

    /**
     * Agent类型（customer-service 或 study-partner）
     */
    private String agentType;

    /**
     * 用户消息
     */
    private String message;

    /**
     * 会话ID（可选，用于保持多轮对话上下文）
     */
    private String sessionId;

    /**
     * 是否清空历史记录（可选，默认false）
     */
    private Boolean clearHistory;

    // Getters and Setters
    public String getAgentType() {
        return agentType;
    }

    public void setAgentType(String agentType) {
        this.agentType = agentType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Boolean getClearHistory() {
        return clearHistory;
    }

    public void setClearHistory(Boolean clearHistory) {
        this.clearHistory = clearHistory;
    }

    // Builder
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String agentType;
        private String message;
        private String sessionId;
        private Boolean clearHistory;

        public Builder agentType(String agentType) {
            this.agentType = agentType;
            return this;
        }

        public Builder message(String message) {
            this.message = message;
            return this;
        }

        public Builder sessionId(String sessionId) {
            this.sessionId = sessionId;
            return this;
        }

        public Builder clearHistory(Boolean clearHistory) {
            this.clearHistory = clearHistory;
            return this;
        }

        public ChatRequest build() {
            ChatRequest request = new ChatRequest();
            request.agentType = this.agentType;
            request.message = this.message;
            request.sessionId = this.sessionId;
            request.clearHistory = this.clearHistory;
            return request;
        }
    }
}
