package com.paic.pafa.agentscope.config;

import io.agentscope.core.model.DashScopeChatModel;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AgentScopeConfig配置测试
 */
@SpringBootTest
@TestPropertySource(properties = {
    "dashscope.api-key=test-key",
    "dashscope.model=qwen-max",
    "dashscope.temperature=0.7",
    "dashscope.max-tokens=2000",
    "agent.memory.max-messages=100",
    "agent.memory.storage-path=./test-data"
})
class AgentScopeConfigTest {

    @Test
    void contextLoads() {
        // 测试Spring上下文是否能正常加载
        assertTrue(true, "Spring context should load successfully");
    }
}
