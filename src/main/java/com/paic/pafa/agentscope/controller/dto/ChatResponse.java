package com.paic.pafa.agentscope.controller.dto;

import com.paic.pafa.agentscope.agents.BaseAgent;
import io.agentscope.core.message.Msg;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 聊天响应DTO
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    /**
     * Agent回复内容
     */
    private String reply;

    /**
     * 会话ID
     */
    private String sessionId;

    /**
     * Agent类型
     */
    private String agentType;

    /**
     * Agent名称
     */
    private String agentName;

    /**
     * 对话历史（可选）
     */
    private List<MessageRecord> history;

    /**
     * 时间戳
     */
    private Long timestamp;

    /**
     * 是否成功
     */
    private Boolean success;

    /**
     * 错误信息（如果有）
     */
    private String error;

    /**
     * Builder方法
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder类
     */
    public static class Builder {
        private String reply;
        private String sessionId;
        private String agentType;
        private String agentName;
        private List<MessageRecord> history;
        private Long timestamp;
        private Boolean success;
        private String error;

        public Builder reply(String reply) {
            this.reply = reply;
            return this;
        }

        public Builder sessionId(String sessionId) {
            this.sessionId = sessionId;
            return this;
        }

        public Builder agentType(String agentType) {
            this.agentType = agentType;
            return this;
        }

        public Builder agentName(String agentName) {
            this.agentName = agentName;
            return this;
        }

        public Builder history(List<MessageRecord> history) {
            this.history = history;
            return this;
        }

        public Builder timestamp(Long timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder success(Boolean success) {
            this.success = success;
            return this;
        }

        public Builder error(String error) {
            this.error = error;
            return this;
        }

        public ChatResponse build() {
            ChatResponse response = new ChatResponse();
            response.reply = this.reply;
            response.sessionId = this.sessionId;
            response.agentType = this.agentType;
            response.agentName = this.agentName;
            response.history = this.history;
            response.timestamp = this.timestamp;
            response.success = this.success;
            response.error = this.error;
            return response;
        }
    }

    /**
     * 消息记录内部类
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MessageRecord {
        private String role;
        private String content;
        private String name;

        public static Builder builder() {
            return new Builder();
        }

        public static class Builder {
            private String role;
            private String content;
            private String name;

            public Builder role(String role) {
                this.role = role;
                return this;
            }

            public Builder content(String content) {
                this.content = content;
                return this;
            }

            public Builder name(String name) {
                this.name = name;
                return this;
            }

            public MessageRecord build() {
                MessageRecord record = new MessageRecord();
                record.role = this.role;
                record.content = this.content;
                record.name = this.name;
                return record;
            }
        }
    }

    /**
     * 创建成功响应
     */
    public static ChatResponse success(String reply, String sessionId, String agentType,
                                      String agentName, List<Msg> history) {
        List<MessageRecord> historyRecords = history.stream()
            .map((Msg msg) -> (MessageRecord) MessageRecord.builder()
                .role(msg.getRole() != null ? msg.getRole().name() : null)
                .content(msg.getTextContent())
                .name(msg.getName())
                .build())
            .collect(Collectors.toList());

        return ChatResponse.builder()
            .reply(reply)
            .sessionId(sessionId)
            .agentType(agentType)
            .agentName(agentName)
            .history(historyRecords)
            .timestamp(System.currentTimeMillis())
            .success(true)
            .build();
    }

    /**
     * 创建错误响应
     */
    public static ChatResponse error(String error) {
        return ChatResponse.builder()
            .error(error)
            .timestamp(System.currentTimeMillis())
            .success(false)
            .build();
    }
}
