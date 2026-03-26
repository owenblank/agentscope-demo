package com.paic.pafa.agentscope.model;

import com.paic.pafa.agentscope.config.ModelConfig;
import io.agentscope.core.model.Model;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import reactor.core.publisher.Flux;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ModelFactory测试类
 *
 * <p>测试模型工厂的创建、缓存、自定义模型注册等功能。</p>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@DisplayName("ModelFactory测试")
class ModelFactoryTest {

    private ModelConfig modelConfig;
    private ModelFactory modelFactory;

    @BeforeEach
    void setUp() {
        // 创建测试配置
        modelConfig = new ModelConfig();
        modelConfig.setDefaultProvider("dashscope");

        // 配置DashScope提供商
        ModelConfig.ProviderConfig dashscopeConfig = new ModelConfig.ProviderConfig();
        dashscopeConfig.setEnabled(true);
        dashscopeConfig.setApiKey("test-api-key");
        dashscopeConfig.setModel("qwen-max");
        dashscopeConfig.setTemperature(0.7);
        dashscopeConfig.setMaxTokens(2000);
        dashscopeConfig.setType("dashscope");

        modelConfig.getProviders().put("dashscope", dashscopeConfig);

        // 创建模型工厂
        modelFactory = new ModelFactory(modelConfig);
    }

    /**
     * 创建一个简单的模拟Model实现
     */
    private Model createMockModel(String modelName) {
        return new io.agentscope.core.model.DashScopeChatModel.Builder()
                .modelName(modelName)
                .apiKey("test-key")
                .build();
    }

    @Test
    @DisplayName("创建默认提供商模型")
    void testCreateDefaultModel() {
        assertNotNull(modelFactory, "ModelFactory应该被成功创建");
        assertEquals("dashscope", modelConfig.getDefaultProvider());
    }

    @Test
    @DisplayName("获取支持的提供商列表")
    void testGetSupportedProviders() {
        String providers = modelFactory.getSupportedProviders();
        assertNotNull(providers);
        assertTrue(providers.contains("dashscope"));
        assertTrue(providers.contains("openai"));
        assertTrue(providers.contains("claude"));
    }

    @Test
    @DisplayName("检查提供商可用性")
    void testIsProviderAvailable() {
        assertTrue(modelFactory.isProviderAvailable("dashscope"));
        assertTrue(modelFactory.isProviderAvailable("openai"));
        assertTrue(modelFactory.isProviderAvailable("claude"));
        assertFalse(modelFactory.isProviderAvailable("unknown"));
    }

    @Test
    @DisplayName("注册自定义模型提供商")
    void testRegisterCustomModelProvider() {
        // 注册自定义模型提供商
        modelFactory.registerModelProvider("custom",
            (config) -> {
                // 返回一个模拟的Model实现
                return createMockModel(config.getModel());
            });

        // 验证自定义提供商已注册
        assertTrue(modelFactory.isProviderAvailable("custom"));
        String providers = modelFactory.getSupportedProviders();
        assertTrue(providers.contains("custom"));
    }

    @Test
    @DisplayName("取消注册自定义模型提供商")
    void testUnregisterModelProvider() {
        // 注册自定义模型提供商
        modelFactory.registerModelProvider("temp",
            (config) -> createMockModel("temp-model"));

        // 验证已注册
        assertTrue(modelFactory.isProviderAvailable("temp"));

        // 取消注册
        boolean result = modelFactory.unregisterModelProvider("temp");

        // 验证已取消注册
        assertTrue(result);
        assertFalse(modelFactory.isProviderAvailable("temp"));
    }

    @Test
    @DisplayName("获取配置信息")
    void testGetConfigInfo() {
        String configInfo = modelFactory.getConfigInfo();
        assertNotNull(configInfo);
        assertTrue(configInfo.contains("dashscope"));
        assertTrue(configInfo.contains("qwen-max"));
    }

    @Test
    @DisplayName("获取统计信息")
    void testGetStatistics() {
        String stats = modelFactory.getStatistics();
        assertNotNull(stats);
        assertTrue(stats.contains("dashscope"));
        assertTrue(stats.contains("1")); // 1个已配置提供商
    }

    @Test
    @DisplayName("清除缓存")
    void testClearCache() {
        // 清除缓存不应该抛出异常
        assertDoesNotThrow(() -> modelFactory.clearCache());
    }

    @Test
    @DisplayName("清除指定提供商的缓存")
    void testClearProviderCache() {
        // 清除指定提供商缓存不应该抛出异常
        assertDoesNotThrow(() -> modelFactory.clearCache("dashscope"));
    }

    @Test
    @DisplayName("配置验证 - 有效配置")
    void testValidConfig() {
        ModelConfig.ProviderConfig config = new ModelConfig.ProviderConfig();
        config.setEnabled(true);
        config.setApiKey("test-key");
        config.setModel("test-model");

        assertTrue(config.isValid());
    }

    @Test
    @DisplayName("配置验证 - 无效配置")
    void testInvalidConfig() {
        ModelConfig.ProviderConfig config = new ModelConfig.ProviderConfig();
        config.setEnabled(true);
        // 缺少apiKey和model

        assertFalse(config.isValid());
    }

    @Test
    @DisplayName("配置验证 - 未启用配置视为有效")
    void testDisabledConfigIsValid() {
        ModelConfig.ProviderConfig config = new ModelConfig.ProviderConfig();
        config.setEnabled(false);
        // 未启用的配置即使缺少参数也视为有效

        assertTrue(config.isValid());
    }

    @Test
    @DisplayName("提供商配置toString方法")
    void testProviderConfigToString() {
        ModelConfig.ProviderConfig config = new ModelConfig.ProviderConfig();
        config.setEnabled(true);
        config.setApiKey("secret-key");
        config.setModel("test-model");

        String str = config.toString();
        assertNotNull(str);
        assertTrue(str.contains("***")); // apiKey应该被掩码
        assertTrue(str.contains("test-model"));
    }

    @Test
    @DisplayName("多提供商配置")
    void testMultipleProviders() {
        // 添加OpenAI配置
        ModelConfig.ProviderConfig openaiConfig = new ModelConfig.ProviderConfig();
        openaiConfig.setEnabled(false);
        openaiConfig.setApiKey("openai-key");
        openaiConfig.setModel("gpt-4");
        openaiConfig.setType("openai");

        modelConfig.getProviders().put("openai", openaiConfig);

        // 验证配置
        assertEquals(2, modelConfig.getProviders().size());
        assertNotNull(modelConfig.getProviderConfig("openai"));
        assertFalse(modelConfig.isProviderEnabled("openai"));
        assertTrue(modelConfig.isProviderEnabled("dashscope"));
    }

    @Test
    @DisplayName("默认提供商配置获取")
    void testGetDefaultProviderConfig() {
        ModelConfig.ProviderConfig config = modelConfig.getDefaultProviderConfig();
        assertNotNull(config);
        assertEquals("qwen-max", config.getModel());
        assertTrue(config.isEnabled());
    }

    @Test
    @DisplayName("不存在的提供商配置")
    void testGetNonExistentProviderConfig() {
        ModelConfig.ProviderConfig config = modelConfig.getProviderConfig("nonexistent");
        assertNull(config);
    }
}