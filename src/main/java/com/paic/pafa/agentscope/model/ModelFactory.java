package com.paic.pafa.agentscope.model;

import com.paic.pafa.agentscope.config.ModelConfig;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.model.Model;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

/**
 * 模型工厂类
 *
 * <p>负责创建不同类型的Model实例，支持多种LLM提供商。
 * 实现配置驱动的模型选择和自定义模型注册机制。</p>
 *
 * <p>支持的提供商：</p>
 * <ul>
 *   <li>DashScope: 阿里云通义千问</li>
 *   <li>OpenAI: GPT系列模型</li>
 *   <li>Claude: Anthropic系列模型</li>
 *   <li>自定义: 企业私部署模型（通过registerModelProvider注册）</li>
 * </ul>
 *
 * <p>使用示例：</p>
 * <pre>
 * // 使用默认提供商
 * Model model = modelFactory.createModel();
 *
 * // 使用指定提供商
 * Model model = modelFactory.createModel("openai");
 *
 * // 注册自定义模型
 * modelFactory.registerModelProvider("enterprise",
 *     (config) -> new EnterpriseChatModel(config));
 * </pre>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@Component
public class ModelFactory {

    private static final Logger log = LoggerFactory.getLogger(ModelFactory.class);

    /**
     * 模型配置
     */
    private final ModelConfig modelConfig;

    /**
     * 自定义模型提供商注册表
     */
    private final Map<String, Function<ModelConfig.ProviderConfig, Model>> customProviders = new ConcurrentHashMap<>();

    /**
     * 模型实例缓存（单例模式）
     */
    private final Map<String, Model> modelCache = new ConcurrentHashMap<>();

    /**
     * 构造函数
     *
     * @param modelConfig 模型配置
     */
    public ModelFactory(ModelConfig modelConfig) {
        this.modelConfig = modelConfig;
        log.info("ModelFactory初始化完成，默认提供商: {}", modelConfig.getDefaultProvider());
    }

    /**
     * 创建默认提供商的模型实例
     *
     * @return 模型实例
     * @throws IllegalStateException 如果配置无效
     */
    public Model createModel() {
        return createModel(modelConfig.getDefaultProvider());
    }

    /**
     * 创建指定提供商的模型实例
     *
     * @param provider 提供商名称
     * @return 模型实例
     * @throws IllegalStateException 如果配置无效或提供商不支持
     */
    public Model createModel(String provider) {
        // 检查缓存
        if (modelCache.containsKey(provider)) {
            log.debug("从缓存获取模型实例: {}", provider);
            return modelCache.get(provider);
        }

        log.info("创建模型实例: {}", provider);

        // 获取提供商配置
        ModelConfig.ProviderConfig config = modelConfig.getProviderConfig(provider);
        if (config == null) {
            throw new IllegalStateException("提供商 '" + provider + "' 未配置");
        }

        if (!config.isEnabled()) {
            throw new IllegalStateException("提供商 '" + provider + "' 未启用");
        }

        if (!config.isValid()) {
            throw new IllegalStateException("提供商 '" + provider + "' 配置无效: " + config);
        }

        // 创建模型实例
        Model model = createModelInstance(provider, config);

        // 缓存模型实例
        modelCache.put(provider, model);

        log.info("模型实例创建成功: {} (模型: {}, 类型: {})",
                provider, config.getModel(), model.getClass().getSimpleName());

        return model;
    }

    /**
     * 创建模型实例（内部方法）
     *
     * @param provider 提供商名称
     * @param config 提供商配置
     * @return 模型实例
     */
    private Model createModelInstance(String provider, ModelConfig.ProviderConfig config) {
        // 优先检查自定义提供商
        if (customProviders.containsKey(provider)) {
            log.debug("使用自定义提供商: {}", provider);
            return customProviders.get(provider).apply(config);
        }

        // 根据提供商类型创建模型
        return switch (provider.toLowerCase()) {
            case "dashscope" -> createDashScopeModel(config);
            case "openai" -> createOpenAIModel(config);
            case "claude" -> createClaudeModel(config);
            default -> throw new IllegalStateException(
                    "不支持的提供商: " + provider + "。支持的提供商: " +
                    getSupportedProviders());
        };
    }

    /**
     * 创建DashScope模型
     *
     * @param config 提供商配置
     * @return DashScope模型实例
     */
    private Model createDashScopeModel(ModelConfig.ProviderConfig config) {
        log.debug("创建DashScope模型: {}", config.getModel());

        return DashScopeChatModel.builder()
                .apiKey(config.getApiKey())
                .modelName(config.getModel())
                .build();
    }

    /**
     * 创建OpenAI模型
     *
     * @param config 提供商配置
     * @return OpenAI模型实例
     */
    private Model createOpenAIModel(ModelConfig.ProviderConfig config) {
        log.debug("创建OpenAI模型: {}", config.getModel());

        // TODO: 实现OpenAI模型创建
        // 目前agentscope-core可能不直接支持OpenAI，需要使用适配器或反射
        throw new UnsupportedOperationException(
                "OpenAI模型暂未实现，请使用DashScope或注册自定义模型提供商");
    }

    /**
     * 创建Claude模型
     *
     * @param config 提供商配置
     * @return Claude模型实例
     */
    private Model createClaudeModel(ModelConfig.ProviderConfig config) {
        log.debug("创建Claude模型: {}", config.getModel());

        // TODO: 实现Claude模型创建
        // 目前agentscope-core可能不直接支持Claude，需要使用适配器或反射
        throw new UnsupportedOperationException(
                "Claude模型暂未实现，请使用DashScope或注册自定义模型提供商");
    }

    /**
     * 注册自定义模型提供商
     *
     * <p>允许注册企业私部署模型或其他自定义模型实现。</p>
     *
     * <p>使用示例：</p>
     * <pre>
     * modelFactory.registerModelProvider("enterprise",
     *     (config) -> {
     *         return new EnterpriseChatModel(
     *             config.getBaseUrl(),
     *             config.getApiKey(),
     *             config.getModel()
     *         );
     *     });
     * </pre>
     *
     * @param providerName 提供商名称
     * @param modelCreator 模型创建函数
     */
    public void registerModelProvider(String providerName,
                                     Function<ModelConfig.ProviderConfig, Model> modelCreator) {
        log.info("注册自定义模型提供商: {}", providerName);
        customProviders.put(providerName, modelCreator);

        // 清除缓存，强制下次使用新的提供商
        modelCache.remove(providerName);
    }

    /**
     * 取消注册自定义模型提供商
     *
     * @param providerName 提供商名称
     * @return 是否成功取消注册
     */
    public boolean unregisterModelProvider(String providerName) {
        log.info("取消注册自定义模型提供商: {}", providerName);
        modelCache.remove(providerName);
        return customProviders.remove(providerName) != null;
    }

    /**
     * 清除模型缓存
     *
     * <p>强制下次创建新的模型实例。</p>
     */
    public void clearCache() {
        log.info("清除模型缓存");
        modelCache.clear();
    }

    /**
     * 清除指定提供商的缓存
     *
     * @param provider 提供商名称
     */
    public void clearCache(String provider) {
        log.debug("清除模型缓存: {}", provider);
        modelCache.remove(provider);
    }

    /**
     * 获取支持的提供商列表
     *
     * @return 提供商列表
     */
    public String getSupportedProviders() {
        StringBuilder providers = new StringBuilder();
        providers.append("dashscope, openai, claude");

        // 添加自定义提供商
        if (!customProviders.isEmpty()) {
            providers.append(", 自定义: ");
            providers.append(String.join(", ", customProviders.keySet()));
        }

        return providers.toString();
    }

    /**
     * 检查提供商是否可用
     *
     * @param provider 提供商名称
     * @return 是否可用
     */
    public boolean isProviderAvailable(String provider) {
        if (customProviders.containsKey(provider)) {
            return true;
        }

        return switch (provider.toLowerCase()) {
            case "dashscope", "openai", "claude" -> true;
            default -> false;
        };
    }

    /**
     * 获取模型配置信息
     *
     * @return 配置信息字符串
     */
    public String getConfigInfo() {
        StringBuilder info = new StringBuilder();
        info.append("模型配置信息:\n");
        info.append(String.format("- 默认提供商: %s\n", modelConfig.getDefaultProvider()));
        info.append("- 已配置的提供商:\n");

        for (Map.Entry<String, ModelConfig.ProviderConfig> entry : modelConfig.getProviders().entrySet()) {
            ModelConfig.ProviderConfig config = entry.getValue();
            info.append(String.format("  * %s: %s, 模型=%s, 启用=%s\n",
                    entry.getKey(),
                    config.getType() != null ? config.getType() : "默认",
                    config.getModel(),
                    config.isEnabled()));
        }

        info.append(String.format("- 自定义提供商: %d个\n", customProviders.size()));
        info.append(String.format("- 缓存模型: %d个\n", modelCache.size()));

        return info.toString();
    }

    /**
     * 获取当前使用的模型统计
     *
     * @return 统计信息
     */
    public String getStatistics() {
        return String.format(
                "ModelFactory统计:\n" +
                "- 默认提供商: %s\n" +
                "- 已配置提供商: %d\n" +
                "- 自定义提供商: %d\n" +
                "- 缓存模型: %d\n" +
                "- 支持的提供商: %s",
                modelConfig.getDefaultProvider(),
                modelConfig.getProviders().size(),
                customProviders.size(),
                modelCache.size(),
                getSupportedProviders()
        );
    }
}