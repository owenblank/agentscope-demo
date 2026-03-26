package com.paic.pafa.agentscope.config;

import com.paic.pafa.agentscope.model.ModelFactory;
import io.agentscope.core.model.Model;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AgentScope配置类
 *
 * <p>负责配置DashScope模型和加载应用程序配置属性。</p>
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 */
@Configuration
@EnableConfigurationProperties({AgentScopeConfig.AgentProperties.class, ModelConfig.class})
public class AgentScopeConfig {

    /**
     * DashScope配置属性
     */
    public static class DashScopeProperties {
        private String apiKey;
        private String model = "qwen-max";
        private Double temperature = 0.7;
        private Integer maxTokens = 2000;

        public String getApiKey() { return apiKey; }
        public void setApiKey(String apiKey) { this.apiKey = apiKey; }
        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public Double getTemperature() { return temperature; }
        public void setTemperature(Double temperature) { this.temperature = temperature; }
        public Integer getMaxTokens() { return maxTokens; }
        public void setMaxTokens(Integer maxTokens) { this.maxTokens = maxTokens; }
    }

    /**
     * Agent配置属性
     */
    @ConfigurationProperties(prefix = "agentscope.agent")
    public static class AgentProperties {
        private MemoryConfig memory = new MemoryConfig();
        private ToolsConfig tools = new ToolsConfig();
        private McpConfig mcp = new McpConfig();
        private RagConfig rag = new RagConfig();
        private DashScopeProperties dashScope = new DashScopeProperties();

        public MemoryConfig getMemory() { return memory; }
        public void setMemory(MemoryConfig memory) { this.memory = memory; }
        public ToolsConfig getTools() { return tools; }
        public void setTools(ToolsConfig tools) { this.tools = tools; }
        public McpConfig getMcp() { return mcp; }
        public void setMcp(McpConfig mcp) { this.mcp = mcp; }
        public RagConfig getRag() { return rag; }
        public void setRag(RagConfig rag) { this.rag = rag; }
        public DashScopeProperties getDashScope() { return dashScope; }
        public void setDashScope(DashScopeProperties dashScope) { this.dashScope = dashScope; }

        public static class MemoryConfig {
            private int maxMessages = 100;
            private String storagePath = "./data/memory";

            public int getMaxMessages() { return maxMessages; }
            public void setMaxMessages(int maxMessages) { this.maxMessages = maxMessages; }
            public String getStoragePath() { return storagePath; }
            public void setStoragePath(String storagePath) { this.storagePath = storagePath; }
        }

        public static class ToolsConfig {
            private boolean timeEnabled = true;
            private boolean calculatorEnabled = true;
            private boolean weatherEnabled = true;
            private boolean customerServiceEnabled = true;
            private boolean studyEnabled = true;

            public boolean isTimeEnabled() { return timeEnabled; }
            public void setTimeEnabled(boolean timeEnabled) { this.timeEnabled = timeEnabled; }
            public boolean isCalculatorEnabled() { return calculatorEnabled; }
            public void setCalculatorEnabled(boolean calculatorEnabled) { this.calculatorEnabled = calculatorEnabled; }
            public boolean isWeatherEnabled() { return weatherEnabled; }
            public void setWeatherEnabled(boolean weatherEnabled) { this.weatherEnabled = weatherEnabled; }
            public boolean isCustomerServiceEnabled() { return customerServiceEnabled; }
            public void setCustomerServiceEnabled(boolean customerServiceEnabled) { this.customerServiceEnabled = customerServiceEnabled; }
            public boolean isStudyEnabled() { return studyEnabled; }
            public void setStudyEnabled(boolean studyEnabled) { this.studyEnabled = studyEnabled; }
        }

        /**
         * MCP配置
         */
        public static class McpConfig {
            private boolean enabled = false;
            private CustomerServiceMcpConfig customerService = new CustomerServiceMcpConfig();
            private StudyPartnerMcpConfig studyPartner = new StudyPartnerMcpConfig();

            public boolean isEnabled() { return enabled; }
            public void setEnabled(boolean enabled) { this.enabled = enabled; }
            public CustomerServiceMcpConfig getCustomerService() { return customerService; }
            public void setCustomerService(CustomerServiceMcpConfig customerService) { this.customerService = customerService; }
            public StudyPartnerMcpConfig getStudyPartner() { return studyPartner; }
            public void setStudyPartner(StudyPartnerMcpConfig studyPartner) { this.studyPartner = studyPartner; }

            /**
             * 客服MCP配置
             */
            public static class CustomerServiceMcpConfig {
                private String serverUrl = "http://localhost:3000/mcp";
                private String transportType = "http";
                private int timeout = 5000;

                public String getServerUrl() { return serverUrl; }
                public void setServerUrl(String serverUrl) { this.serverUrl = serverUrl; }
                public String getTransportType() { return transportType; }
                public void setTransportType(String transportType) { this.transportType = transportType; }
                public int getTimeout() { return timeout; }
                public void setTimeout(int timeout) { this.timeout = timeout; }
            }

            /**
             * 学习伴侣MCP配置
             */
            public static class StudyPartnerMcpConfig {
                private String serverUrl = "http://localhost:3001/mcp";
                private String transportType = "http";
                private int timeout = 5000;

                public String getServerUrl() { return serverUrl; }
                public void setServerUrl(String serverUrl) { this.serverUrl = serverUrl; }
                public String getTransportType() { return transportType; }
                public void setTransportType(String transportType) { this.transportType = transportType; }
                public int getTimeout() { return timeout; }
                public void setTimeout(int timeout) { this.timeout = timeout; }
            }
        }

        /**
         * RAG配置
         */
        public static class RagConfig {
            private boolean enabled = false;
            private EmbeddingConfig embedding = new EmbeddingConfig();
            private CustomerServiceRagConfig customerService = new CustomerServiceRagConfig();
            private StudyPartnerRagConfig studyPartner = new StudyPartnerRagConfig();

            public boolean isEnabled() { return enabled; }
            public void setEnabled(boolean enabled) { this.enabled = enabled; }
            public EmbeddingConfig getEmbedding() { return embedding; }
            public void setEmbedding(EmbeddingConfig embedding) { this.embedding = embedding; }
            public CustomerServiceRagConfig getCustomerService() { return customerService; }
            public void setCustomerService(CustomerServiceRagConfig customerService) { this.customerService = customerService; }
            public StudyPartnerRagConfig getStudyPartner() { return studyPartner; }
            public void setStudyPartner(StudyPartnerRagConfig studyPartner) { this.studyPartner = studyPartner; }

            /**
             * 嵌入服务配置
             */
            public static class EmbeddingConfig {
                private String provider = "dashscope";
                private String model = "text-embedding-v2";

                public String getProvider() { return provider; }
                public void setProvider(String provider) { this.provider = provider; }
                public String getModel() { return model; }
                public void setModel(String model) { this.model = model; }
            }

            /**
             * 客服RAG配置
             */
            public static class CustomerServiceRagConfig {
                private String productKbPath = "./data/kb/customer-service/products.json";
                private String faqKbPath = "./data/kb/customer-service/faq.json";
                private RetrievalConfig retrieval = new RetrievalConfig();

                public String getProductKbPath() { return productKbPath; }
                public void setProductKbPath(String productKbPath) { this.productKbPath = productKbPath; }
                public String getFaqKbPath() { return faqKbPath; }
                public void setFaqKbPath(String faqKbPath) { this.faqKbPath = faqKbPath; }
                public RetrievalConfig getRetrieval() { return retrieval; }
                public void setRetrieval(RetrievalConfig retrieval) { this.retrieval = retrieval; }
            }

            /**
             * 学习伴侣RAG配置
             */
            public static class StudyPartnerRagConfig {
                private String subjectKbPath = "./data/kb/study-partner";
                private RetrievalConfig retrieval = new RetrievalConfig();

                public String getSubjectKbPath() { return subjectKbPath; }
                public void setSubjectKbPath(String subjectKbPath) { this.subjectKbPath = subjectKbPath; }
                public RetrievalConfig getRetrieval() { return retrieval; }
                public void setRetrieval(RetrievalConfig retrieval) { this.retrieval = retrieval; }
            }

            /**
             * 检索配置
             */
            public static class RetrievalConfig {
                private int limit = 5;
                private double scoreThreshold = 0.6;

                public int getLimit() { return limit; }
                public void setLimit(int limit) { this.limit = limit; }
                public double getScoreThreshold() { return scoreThreshold; }
                public void setScoreThreshold(double scoreThreshold) { this.scoreThreshold = scoreThreshold; }
            }
        }
    }

    /**
     * 创建模型配置Bean
     *
     * @return 模型配置
     */
    @Bean
    public ModelConfig modelConfig() {
        return new ModelConfig();
    }

    /**
     * 创建模型工厂Bean
     *
     * @param modelConfig 模型配置
     * @return 模型工厂实例
     */
    @Bean
    public ModelFactory modelFactory(ModelConfig modelConfig) {
        return new ModelFactory(modelConfig);
    }

    /**
     * 创建LLM模型Bean（使用ModelFactory）
     *
     * <p>根据配置文件中的llm.default-provider创建对应的模型实例。</p>
     * <p>支持DashScope、OpenAI、Claude等提供商，以及自定义模型。</p>
     *
     * @param modelFactory 模型工厂
     * @return LLM模型实例
     */
    @Bean
    public Model chatModel(ModelFactory modelFactory) {
        return modelFactory.createModel();
    }

    /**
     * 创建DashScope聊天模型Bean（向后兼容）
     *
     * @deprecated 使用 {@link #chatModel(ModelFactory)} 代替
     * @param properties DashScope配置属性
     * @return DashScope聊天模型实例
     */
    @Bean
    @Deprecated
    public io.agentscope.core.model.DashScopeChatModel dashScopeChatModel(DashScopeProperties properties) {
        return io.agentscope.core.model.DashScopeChatModel.builder()
                .apiKey(properties.getApiKey())
                .modelName(properties.getModel())
                .build();
    }

    /**
     * 创建DashScope配置属性Bean
     *
     * @return DashScope配置属性
     */
    @Bean
    @ConfigurationProperties(prefix = "dashscope")
    public DashScopeProperties dashScopeProperties() {
        return new DashScopeProperties();
    }
}
