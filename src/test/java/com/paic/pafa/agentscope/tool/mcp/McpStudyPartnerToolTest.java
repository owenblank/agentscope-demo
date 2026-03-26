package com.paic.pafa.agentscope.tool.mcp;

import com.paic.pafa.agentscope.agents.studypartner.tools.McpStudyPartnerTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 学习伴侣MCP工具测试类
 *
 * <p>测试McpStudyPartnerTool的功能，包括：</p>
 * <ul>
 *   <li>MCP工具初始化</li>
 *   <li>知识点查询</li>
 *   <li>学习建议获取</li>
 *   <li>练习题生成</li>
 *   <li>答案检查</li>
 *   <li>学习进度记录</li>
 *   <li>学习资源推荐</li>
 *   <li>MCP降级策略</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@DisplayName("学习伴侣MCP工具测试")
class McpStudyPartnerToolTest {

    private McpStudyPartnerTool mcpToolEnabled;
    private McpStudyPartnerTool mcpToolDisabled;

    @BeforeEach
    void setUp() {
        // 创建启用了MCP的工具（但实际上MCP服务不可用，会降级到本地工具）
        mcpToolEnabled = new McpStudyPartnerTool(
                "http://localhost:3001/mcp",
                true,
                5000
        );

        // 创建禁用了MCP的工具（直接使用本地工具）
        mcpToolDisabled = new McpStudyPartnerTool();
    }

    @Test
    @DisplayName("测试MCP工具初始化")
    void testMcpToolInitialization() {
        assertNotNull(mcpToolEnabled, "MCP工具应该成功初始化");
        assertNotNull(mcpToolDisabled, "本地工具应该成功初始化");

        // 验证MCP配置信息
        String mcpInfo = mcpToolEnabled.getMcpInfo();
        assertTrue(mcpInfo.contains("学习伴侣MCP工具配置"), "应该包含配置信息");
        assertTrue(mcpInfo.contains("已启用"), "应该显示已启用状态");

        String localInfo = mcpToolDisabled.getMcpInfo();
        assertTrue(localInfo.contains("已禁用"), "应该显示已禁用状态");
    }

    @Test
    @DisplayName("测试查询知识点")
    void testQueryKnowledge() {
        // 测试存在的知识点
        String result1 = mcpToolEnabled.queryKnowledge("机器学习");
        assertNotNull(result1, "查询结果不应该为null");
        assertTrue(result1.contains("机器学习"), "应该包含知识点名称");
        assertTrue(result1.contains("人工智能"), "应该包含相关内容");

        String result2 = mcpToolEnabled.queryKnowledge("牛顿定律");
        assertNotNull(result2, "查询结果不应该为null");
        assertTrue(result2.contains("牛顿定律"), "应该包含知识点名称");
        assertTrue(result2.contains("经典力学"), "应该包含相关内容");

        // 测试不存在的知识点
        String result3 = mcpToolEnabled.queryKnowledge("不存在的知识点");
        assertNotNull(result3, "查询结果不应该为null");
        assertTrue(result3.contains("暂无"), "应该提示暂无相关内容");

        // 测试空参数
        String result4 = mcpToolEnabled.queryKnowledge("");
        assertNotNull(result4, "查询结果不应该为null");
        assertTrue(result4.contains("请提供"), "应该提示提供知识主题");

        // 测试本地工具
        String result5 = mcpToolDisabled.queryKnowledge("机器学习");
        assertNotNull(result5, "本地工具查询结果不应该为null");
        assertTrue(result5.contains("机器学习"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试获取学习建议")
    void testGetStudySuggestion() {
        // 测试数学学习建议
        String result1 = mcpToolEnabled.getStudySuggestion("数学", "初级");
        assertNotNull(result1, "学习建议不应该为null");
        assertTrue(result1.contains("数学"), "应该包含学科名称");
        assertTrue(result1.contains("初级"), "应该包含难度级别");
        assertTrue(result1.contains("学习建议"), "应该包含建议内容");

        // 测试英语学习建议
        String result2 = mcpToolEnabled.getStudySuggestion("英语", "中级");
        assertNotNull(result2, "学习建议不应该为null");
        assertTrue(result2.contains("英语"), "应该包含学科名称");
        assertTrue(result2.contains("中级"), "应该包含难度级别");

        // 测试空难度级别（应该使用默认值）
        String result3 = mcpToolEnabled.getStudySuggestion("物理", null);
        assertNotNull(result3, "学习建议不应该为null");
        assertTrue(result3.contains("物理"), "应该包含学科名称");

        // 测试空学科名称
        String result4 = mcpToolEnabled.getStudySuggestion("", "高级");
        assertNotNull(result4, "学习建议不应该为null");
        assertTrue(result4.contains("请提供"), "应该提示提供学科名称");

        // 测试本地工具
        String result5 = mcpToolDisabled.getStudySuggestion("数学", "初级");
        assertNotNull(result5, "本地工具学习建议不应该为null");
        assertTrue(result5.contains("数学"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试生成练习题")
    void testGenerateExercise() {
        // 测试生成数学练习题
        String result1 = mcpToolEnabled.generateExercise("数学", "一元二次方程", 3);
        assertNotNull(result1, "练习题不应该为null");
        assertTrue(result1.contains("数学"), "应该包含学科名称");
        assertTrue(result1.contains("练习题"), "应该包含练习题标题");
        assertTrue(result1.contains("1."), "应该包含题目编号");

        // 测试题目数量边界
        String result2 = mcpToolEnabled.generateExercise("英语", "时态", 0);
        assertNotNull(result2, "练习题不应该为null");
        // 题目数量为0时应该使用默认值3

        String result3 = mcpToolEnabled.generateExercise("物理", "牛顿定律", 15);
        assertNotNull(result3, "练习题不应该为null");
        // 题目数量超过10时应该限制为10

        // 测试空主题
        String result4 = mcpToolEnabled.generateExercise("化学", null, 5);
        assertNotNull(result4, "练习题不应该为null");
        assertTrue(result4.contains("综合"), "空主题应该显示为综合");

        // 测试空学科名称
        String result5 = mcpToolEnabled.generateExercise("", "主题", 3);
        assertNotNull(result5, "练习题不应该为null");
        assertTrue(result5.contains("请提供"), "应该提示提供学科名称");

        // 测试本地工具
        String result6 = mcpToolDisabled.generateExercise("数学", "方程", 3);
        assertNotNull(result6, "本地工具练习题不应该为null");
        assertTrue(result6.contains("数学"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试检查答案")
    void testCheckAnswer() {
        // 测试正常答案检查
        String result1 = mcpToolEnabled.checkAnswer("1+1等于几？", "2");
        assertNotNull(result1, "答案检查结果不应该为null");
        assertTrue(result1.contains("答案检查"), "应该包含答案检查标题");
        assertTrue(result1.contains("1+1等于几？"), "应该包含题目");
        assertTrue(result1.contains("2"), "应该包含用户答案");

        // 测试空参数
        String result2 = mcpToolEnabled.checkAnswer(null, "答案");
        assertNotNull(result2, "答案检查结果不应该为null");
        assertTrue(result2.contains("请提供"), "应该提示提供题目和答案");

        String result3 = mcpToolEnabled.checkAnswer("题目", null);
        assertNotNull(result3, "答案检查结果不应该为null");
        assertTrue(result3.contains("请提供"), "应该提示提供题目和答案");

        // 测试本地工具
        String result4 = mcpToolDisabled.checkAnswer("题目内容", "答案内容");
        assertNotNull(result4, "本地工具答案检查结果不应该为null");
        assertTrue(result4.contains("答案检查"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试记录学习进度")
    void testRecordProgress() {
        // 测试正常进度记录
        String result1 = mcpToolEnabled.recordProgress("session-123", "数学", "代数", 4);
        assertNotNull(result1, "进度记录结果不应该为null");
        assertTrue(result1.contains("已记录学习进度"), "应该提示已记录");
        assertTrue(result1.contains("数学"), "应该包含学科名称");
        assertTrue(result1.contains("代数"), "应该包含学习主题");
        assertTrue(result1.contains("4/5"), "应该包含掌握程度");

        // 测试掌握程度边界
        String result2 = mcpToolEnabled.recordProgress("session-456", "英语", "语法", 0);
        assertNotNull(result2, "进度记录结果不应该为null");
        // 掌握程度小于1时应该使用默认值3

        String result3 = mcpToolEnabled.recordProgress("session-789", "物理", "力学", 6);
        assertNotNull(result3, "进度记录结果不应该为null");
        // 掌握程度大于5时应该限制为5

        // 测试空参数
        String result4 = mcpToolEnabled.recordProgress(null, "化学", "有机", 3);
        assertNotNull(result4, "进度记录结果不应该为null");
        assertTrue(result4.contains("缺少必要参数"), "应该提示缺少参数");

        // 测试本地工具
        String result5 = mcpToolDisabled.recordProgress("session-abc", "生物", "细胞", 5);
        assertNotNull(result5, "本地工具进度记录结果不应该为null");
        assertTrue(result5.contains("已记录"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试获取学习资源推荐")
    void testGetLearningResources() {
        // 测试数学资源推荐
        String result1 = mcpToolEnabled.getLearningResources("数学");
        assertNotNull(result1, "资源推荐不应该为null");
        assertTrue(result1.contains("数学"), "应该包含学科名称");
        assertTrue(result1.contains("学习资源推荐"), "应该包含推荐标题");
        assertTrue(result1.contains("推荐书籍"), "应该包含书籍推荐");
        assertTrue(result1.contains("在线课程"), "应该包含课程推荐");

        // 测试其他学科
        String result2 = mcpToolEnabled.getLearningResources("编程");
        assertNotNull(result2, "资源推荐不应该为null");
        assertTrue(result2.contains("编程"), "应该包含学科名称");

        // 测试空学科名称
        String result3 = mcpToolEnabled.getLearningResources("");
        assertNotNull(result3, "资源推荐不应该为null");
        assertTrue(result3.contains("请提供"), "应该提示提供学科名称");

        // 测试本地工具
        String result4 = mcpToolDisabled.getLearningResources("英语");
        assertNotNull(result4, "本地工具资源推荐不应该为null");
        assertTrue(result4.contains("英语"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试MCP服务可用性检查")
    void testMcpAvailability() {
        // 由于MCP服务实际不可用，isMcpAvailable应该返回false
        boolean available1 = mcpToolEnabled.isMcpAvailable();
        assertFalse(available1, "MCP服务应该不可用（模拟实现）");

        // 禁用的MCP工具应该返回false
        boolean available2 = mcpToolDisabled.isMcpAvailable();
        assertFalse(available2, "禁用的MCP工具应该返回不可用");
    }

    @Test
    @DisplayName("测试MCP降级策略")
    void testMcpFallbackStrategy() {
        // 当MCP服务不可用时，应该自动降级到本地工具
        // 这里通过验证查询结果来确认降级策略正常工作

        String result1 = mcpToolEnabled.queryKnowledge("机器学习");
        assertNotNull(result1, "降级后应该返回本地工具的结果");
        assertTrue(result1.contains("机器学习"), "降级后应该包含正确的知识点信息");

        String result2 = mcpToolEnabled.getStudySuggestion("数学", "初级");
        assertNotNull(result2, "降级后应该返回本地工具的结果");
        assertTrue(result2.contains("数学"), "降级后应该包含正确的学科信息");
    }

    @Test
    @DisplayName("测试边界条件和异常情况")
    void testEdgeCasesAndExceptions() {
        // 测试null参数
        assertDoesNotThrow(() -> mcpToolEnabled.queryKnowledge(null));
        assertDoesNotThrow(() -> mcpToolEnabled.getStudySuggestion(null, null));
        assertDoesNotThrow(() -> mcpToolEnabled.generateExercise(null, null, null));
        assertDoesNotThrow(() -> mcpToolEnabled.checkAnswer(null, null));
        assertDoesNotThrow(() -> mcpToolEnabled.recordProgress(null, null, null, null));
        assertDoesNotThrow(() -> mcpToolEnabled.getLearningResources(null));

        // 测试空字符串参数
        assertDoesNotThrow(() -> mcpToolEnabled.queryKnowledge(""));
        assertDoesNotThrow(() -> mcpToolEnabled.getStudySuggestion("", ""));
        assertDoesNotThrow(() -> mcpToolEnabled.generateExercise("", "", 0));
        assertDoesNotThrow(() -> mcpToolEnabled.checkAnswer("", ""));
        assertDoesNotThrow(() -> mcpToolEnabled.recordProgress("", "", "", 0));
        assertDoesNotThrow(() -> mcpToolEnabled.getLearningResources(""));

        // 测试特殊字符
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
        assertDoesNotThrow(() -> mcpToolEnabled.queryKnowledge(specialChars));
        assertDoesNotThrow(() -> mcpToolEnabled.getStudySuggestion(specialChars, specialChars));
        assertDoesNotThrow(() -> mcpToolEnabled.generateExercise(specialChars, specialChars, 3));
    }

    @Test
    @DisplayName("测试MCP配置信息获取")
    void testGetMcpInfo() {
        String info1 = mcpToolEnabled.getMcpInfo();
        assertNotNull(info1, "MCP配置信息不应该为null");
        assertTrue(info1.contains("学习伴侣MCP工具配置"), "应该包含配置标题");
        assertTrue(info1.contains("服务器URL"), "应该包含服务器URL");
        assertTrue(info1.contains("启用状态"), "应该包含启用状态");
        assertTrue(info1.contains("超时时间"), "应该包含超时时间");
        assertTrue(info1.contains("降级策略"), "应该包含降级策略说明");

        String info2 = mcpToolDisabled.getMcpInfo();
        assertNotNull(info2, "本地工具配置信息不应该为null");
        assertTrue(info2.contains("已禁用"), "应该显示禁用状态");
    }
}
