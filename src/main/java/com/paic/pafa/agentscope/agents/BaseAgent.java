package com.paic.pafa.agentscope.agents;

import io.agentscope.core.ReActAgent;
import io.agentscope.core.memory.Memory;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;
import io.agentscope.core.model.Model;
import io.agentscope.core.tool.Toolkit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

/**
 * ReAct Agent基础实现
 *
 * <p>包装agentscope-core的ReActAgent，提供简化的使用方式。
 * 支持工具调用、记忆管理和ReAct循环。</p>
 *
 * <p>Memory使用策略：</p>
 * <ul>
 *   <li>调用前：从memory获取历史消息</li>
 *   <li>调用后：将对话保存到memory</li>
 *   <li>支持：短期记忆(InMemoryMemory)和长期记忆(FilePersistentMemory)</li>
 * </ul>
 *
 * <p>ReAct循环：
 * <ol>
 *   <li>Thought: 分析当前情况，思考下一步行动</li>
 *   <li>Action: 选择并执行合适的工具</li>
 *   <li>Observation: 观察工具执行结果</li>
 *   <li>Answer: 基于观察结果生成最终回答</li>
 * </ol>
 * </p>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class BaseAgent {
    private static final Logger log = LoggerFactory.getLogger(BaseAgent.class);

    protected final ReActAgent reactAgent;

    /**
     * 受保护的构造函数
     *
     * @param reactAgent ReActAgent实例
     */
    protected BaseAgent(ReActAgent reactAgent) {
        this.reactAgent = reactAgent;
        log.info("初始化BaseAgent: {}, 记忆类型: {}",
            reactAgent.getName(),
            reactAgent.getMemory() != null ? reactAgent.getMemory().getClass().getSimpleName() : "无");
    }

    /**
     * 调用Agent，支持memory管理
     *
     * @param userMessage 用户消息
     * @return Agent回复
     */
    public String chat(String userMessage) {
        log.info("{} 收到消息: {}", reactAgent.getName(), userMessage);

        try {
            // 1. 获取memory组件
            Memory memory = reactAgent.getMemory();

            // 2. 构建完整的消息列表（历史消息 + 当前消息）
            List<Msg> messages = buildMessagesWithMemory(userMessage, memory);

            // 3. 调用ReActAgent
            Msg result = reactAgent.call(messages).block();

            // 4. 保存对话到memory
            if (memory != null && result != null) {
                saveConversationToMemory(userMessage, result, memory);
            }

            if (result != null) {
                String response = result.getTextContent();
                log.info("{} 回复完成, 当前memory大小: {}",
                    reactAgent.getName(),
                    memory != null ? memory.getMessages().size() : 0);
                return response;
            }

            return "抱歉，我没有生成有效的回复。";

        } catch (Exception e) {
            log.error("{} 处理消息时发生错误: {}", reactAgent.getName(), e.getMessage(), e);
            return "抱歉，处理您的请求时出现了错误：" + e.getMessage();
        }
    }

    /**
     * 构建包含历史消息的消息列表
     *
     * @param userMessage 当前用户消息
     * @param memory 记忆组件
     * @return 完整的消息列表
     */
    protected List<Msg> buildMessagesWithMemory(String userMessage, Memory memory) {
        List<Msg> messages = new ArrayList<>();

        // 添加系统提示词
        String sysPrompt = reactAgent.getSysPrompt();
        if (sysPrompt != null && !sysPrompt.isEmpty()) {
            messages.add(Msg.builder()
                .role(MsgRole.SYSTEM)
                .textContent(sysPrompt)
                .build());
        }

        // 添加历史消息（如果memory可用）
        if (memory != null) {
            List<Msg> history = memory.getMessages();

            // 限制历史消息数量，避免超过上下文窗口
            int maxHistory = Math.min(20, history.size());
            int startIndex = Math.max(0, history.size() - maxHistory);

            for (int i = startIndex; i < history.size(); i++) {
                messages.add(history.get(i));
            }

            log.debug("{} 加载了 {} 条历史消息", reactAgent.getName(), maxHistory);
        }

        // 添加当前用户消息
        messages.add(Msg.builder()
            .role(MsgRole.USER)
            .textContent(userMessage)
            .build());

        return messages;
    }

    /**
     * 保存对话到memory
     *
     * @param userMessage 用户消息
     * @param agentReply Agent回复
     * @param memory 记忆组件
     */
    protected void saveConversationToMemory(String userMessage, Msg agentReply, Memory memory) {
        try {
            // 保存用户消息
            Msg userMsg = Msg.builder()
                .role(MsgRole.USER)
                .textContent(userMessage)
                .build();
            memory.addMessage(userMsg);

            // 保存Agent回复
            memory.addMessage(agentReply);

            log.debug("{} 对话已保存到memory, 当前大小: {}",
                reactAgent.getName(), memory.getMessages().size());

        } catch (Exception e) {
            log.warn("{} 保存对话到memory失败: {}", reactAgent.getName(), e.getMessage());
        }
    }

    /**
     * 获取Agent名称
     *
     * @return Agent名称
     */
    public String getName() {
        return reactAgent.getName();
    }

    /**
     * 获取系统提示词
     *
     * @return 系统提示词
     */
    public String getSystemPrompt() {
        return reactAgent.getSysPrompt();
    }

    /**
     * 清除记忆
     */
    public void clearMemory() {
        Memory memory = reactAgent.getMemory();
        if (memory != null) {
            int sizeBefore = memory.getMessages().size();
            memory.clear();
            log.info("{} 记忆已清除, 删除了 {} 条消息", reactAgent.getName(), sizeBefore);
        }
    }

    /**
     * 获取历史记录
     *
     * @return 历史消息列表
     */
    public List<Msg> getHistory() {
        Memory memory = reactAgent.getMemory();
        if (memory != null) {
            return new ArrayList<>(memory.getMessages());
        }
        return List.of();
    }

    /**
     * 获取记忆组件
     *
     * @return 记忆组件
     */
    public Memory getMemory() {
        return reactAgent.getMemory();
    }

    /**
     * 获取工具包
     *
     * @return 工具包
     */
    public Toolkit getToolkit() {
        // ReActAgent没有直接的getToolkit方法
        // 子类可以重写此方法返回自己的toolkit引用
        return null;
    }

    /**
     * 创建Builder
     *
     * @return Builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Builder类
     */
    public static class Builder {
        private final ReActAgent.Builder reactBuilder;

        public Builder() {
            this.reactBuilder = ReActAgent.builder();
        }

        public Builder name(String name) {
            reactBuilder.name(name);
            return this;
        }

        public Builder description(String description) {
            reactBuilder.description(description);
            return this;
        }

        public Builder sysPrompt(String sysPrompt) {
            reactBuilder.sysPrompt(sysPrompt);
            return this;
        }

        public Builder model(Model model) {
            reactBuilder.model(model);
            return this;
        }

        public Builder toolkit(Toolkit toolkit) {
            reactBuilder.toolkit(toolkit);
            return this;
        }

        public Builder memory(Memory memory) {
            reactBuilder.memory(memory);
            return this;
        }

        public Builder maxIters(int maxIters) {
            reactBuilder.maxIters(maxIters);
            return this;
        }

        public Builder enableMetaTool(boolean enable) {
            reactBuilder.enableMetaTool(enable);
            return this;
        }

        /**
         * 构建ReActAgent
         *
         * @return ReActAgent实例
         */
        public ReActAgent buildReActAgent() {
            return reactBuilder.build();
        }
    }
}
