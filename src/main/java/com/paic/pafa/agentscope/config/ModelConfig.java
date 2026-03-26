package com.paic.pafa.agentscope.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一模型配置类
 *
 * <p>支持多种LLM提供商配置，包括DashScope、OpenAI、Claude等。
 * 通过配置文件决定使用哪种模型，实现灵活的模型切换。</p>
 *
 * <p>配置示例：</p>
 * <pre>
 * llm:
 *   default-provider: dashscope
 *   providers:
 *     dashscope:
 *       enabled: true
 *       api-key: ${DASHSCOPE_API_KEY}
 *       model: qwen-max
 *       temperature: 0.7
 *       max-tokens: 2000
 *     openai:
 *       enabled: false
 *       api-key: ${OPENAI_API_KEY}
 *       model: gpt-4
 *       temperature: 0.7
 *       max-tokens: 2000
 *       base-url: https://api.openai.com/v1
 * </pre>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@Component
@ConfigurationProperties(prefix = "llm")
public class ModelConfig {

    /**
     * 默认使用的模型提供商
     */
    private String defaultProvider = "dashscope";

    /**
     * 各个提供商的配置
     */
    private Map<String, ProviderConfig> providers = new HashMap<>();

    public String getDefaultProvider() {
        return defaultProvider;
    }

    public void setDefaultProvider(String defaultProvider) {
        this.defaultProvider = defaultProvider;
    }

    public Map<String, ProviderConfig> getProviders() {
        return providers;
    }

    public void setProviders(Map<String, ProviderConfig> providers) {
        this.providers = providers;
    }

    /**
     * 获取指定提供商的配置
     *
     * @param provider 提供商名称
     * @return 提供商配置，如果不存在则返回null
     */
    public ProviderConfig getProviderConfig(String provider) {
        return providers.get(provider);
    }

    /**
     * 获取默认提供商的配置
     *
     * @return 默认提供商配置
     * @throws IllegalStateException 如果默认提供商未配置
     */
    public ProviderConfig getDefaultProviderConfig() {
        ProviderConfig config = providers.get(defaultProvider);
        if (config == null) {
            throw new IllegalStateException("默认提供商 '" + defaultProvider + "' 未配置");
        }
        return config;
    }

    /**
     * 检查提供商是否已启用
     *
     * @param provider 提供商名称
     * @return 是否已启用
     */
    public boolean isProviderEnabled(String provider) {
        ProviderConfig config = providers.get(provider);
        return config != null && config.isEnabled();
    }

    /**
     * 提供商配置
     */
    public static class ProviderConfig {
        /**
         * 是否启用该提供商
         */
        private boolean enabled = false;

        /**
         * API密钥
         */
        private String apiKey;

        /**
         * 模型名称
         */
        private String model;

        /**
         * 温度参数（0-1）
         */
        private Double temperature = 0.7;

        /**
         * 最大token数
         */
        private Integer maxTokens = 2000;

        /**
         * API基础URL（可选，用于自定义endpoint）
         */
        private String baseUrl;

        /**
         * 提供商类型（dashscope, openai, claude, openai-compatible等）
         */
        private String type;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public Double getTemperature() {
            return temperature;
        }

        public void setTemperature(Double temperature) {
            this.temperature = temperature;
        }

        public Integer getMaxTokens() {
            return maxTokens;
        }

        public void setMaxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        /**
         * 验证配置是否有效
         *
         * @return 是否有效
         */
        public boolean isValid() {
            if (!enabled) {
                return true; // 未启用的配置视为有效
            }
            return apiKey != null && !apiKey.trim().isEmpty() &&
                   model != null && !model.trim().isEmpty();
        }

        @Override
        public String toString() {
            return "ProviderConfig{" +
                    "enabled=" + enabled +
                    ", apiKey='" + (apiKey != null ? "***" : "null") + '\'' +
                    ", model='" + model + '\'' +
                    ", temperature=" + temperature +
                    ", maxTokens=" + maxTokens +
                    ", baseUrl='" + baseUrl + '\'' +
                    ", type='" + type + '\'' +
                    '}';
        }
    }
}