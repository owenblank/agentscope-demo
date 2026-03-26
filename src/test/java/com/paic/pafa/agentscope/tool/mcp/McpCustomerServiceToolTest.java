package com.paic.pafa.agentscope.tool.mcp;

import com.paic.pafa.agentscope.agents.customerservice.tools.McpCustomerServiceTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 客服MCP工具测试类
 *
 * <p>测试McpCustomerServiceTool的功能，包括：</p>
 * <ul>
 *   <li>MCP工具初始化</li>
 *   <li>订单查询功能</li>
 *   <li>产品信息查询</li>
 *   <li>退换货政策查询</li>
 *   <li>售后工单创建</li>
 *   <li>物流信息查询</li>
 *   <li>MCP降级策略</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
@DisplayName("客服MCP工具测试")
class McpCustomerServiceToolTest {

    private McpCustomerServiceTool mcpToolEnabled;
    private McpCustomerServiceTool mcpToolDisabled;

    @BeforeEach
    void setUp() {
        // 创建启用了MCP的工具（但实际上MCP服务不可用，会降级到本地工具）
        mcpToolEnabled = new McpCustomerServiceTool(
                "http://localhost:3000/mcp",
                true,
                5000
        );

        // 创建禁用了MCP的工具（直接使用本地工具）
        mcpToolDisabled = new McpCustomerServiceTool();
    }

    @Test
    @DisplayName("测试MCP工具初始化")
    void testMcpToolInitialization() {
        assertNotNull(mcpToolEnabled, "MCP工具应该成功初始化");
        assertNotNull(mcpToolDisabled, "本地工具应该成功初始化");

        // 验证MCP配置信息
        String mcpInfo = mcpToolEnabled.getMcpInfo();
        assertTrue(mcpInfo.contains("客服MCP工具配置"), "应该包含配置信息");
        assertTrue(mcpInfo.contains("已启用"), "应该显示已启用状态");

        String localInfo = mcpToolDisabled.getMcpInfo();
        assertTrue(localInfo.contains("已禁用"), "应该显示已禁用状态");
    }

    @Test
    @DisplayName("测试查询订单信息")
    void testQueryOrder() {
        // 测试存在的订单
        String result1 = mcpToolEnabled.queryOrder("ORD-2024-001");
        assertNotNull(result1, "查询结果不应该为null");
        assertTrue(result1.contains("ORD-2024-001"), "应该包含订单号");
        assertTrue(result1.contains("无线蓝牙耳机"), "应该包含产品名称");

        // 测试不存在的订单
        String result2 = mcpToolEnabled.queryOrder("ORD-9999-999");
        assertNotNull(result2, "查询结果不应该为null");
        assertTrue(result2.contains("未找到"), "应该提示未找到订单");

        // 测试空订单号
        String result3 = mcpToolEnabled.queryOrder("");
        assertNotNull(result3, "查询结果不应该为null");
        assertTrue(result3.contains("请提供订单号"), "应该提示提供订单号");

        // 测试本地工具
        String result4 = mcpToolDisabled.queryOrder("ORD-2024-001");
        assertNotNull(result4, "本地工具查询结果不应该为null");
        assertTrue(result4.contains("ORD-2024-001"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试查询产品信息")
    void testQueryProduct() {
        // 测试存在的产品
        String result1 = mcpToolEnabled.queryProduct("PROD-001");
        assertNotNull(result1, "查询结果不应该为null");
        assertTrue(result1.contains("PROD-001"), "应该包含产品ID");
        assertTrue(result1.contains("无线蓝牙耳机"), "应该包含产品名称");
        assertTrue(result1.contains("299.00"), "应该包含价格");

        // 测试不存在的产品
        String result2 = mcpToolEnabled.queryProduct("PROD-999");
        assertNotNull(result2, "查询结果不应该为null");
        assertTrue(result2.contains("未找到"), "应该提示未找到产品");

        // 测试空产品ID
        String result3 = mcpToolEnabled.queryProduct("");
        assertNotNull(result3, "查询结果不应该为null");
        assertTrue(result3.contains("请提供产品ID"), "应该提示提供产品ID");

        // 测试本地工具
        String result4 = mcpToolDisabled.queryProduct("PROD-001");
        assertNotNull(result4, "本地工具查询结果不应该为null");
        assertTrue(result4.contains("PROD-001"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试查询退换货政策")
    void testQueryReturnPolicy() {
        // 测试电子产品
        String result1 = mcpToolEnabled.queryReturnPolicy("电子产品");
        assertNotNull(result1, "查询结果不应该为null");
        assertTrue(result1.contains("7天无理由退货"), "应该包含退货政策");
        assertTrue(result1.contains("15天换货"), "应该包含换货政策");

        // 测试服装
        String result2 = mcpToolEnabled.queryReturnPolicy("服装");
        assertNotNull(result2, "查询结果不应该为null");
        assertTrue(result2.contains("15天无理由退货"), "应该包含退货政策");
        assertTrue(result2.contains("30天换货"), "应该包含换货政策");

        // 测试书籍
        String result3 = mcpToolEnabled.queryReturnPolicy("书籍");
        assertNotNull(result3, "查询结果不应该为null");
        assertTrue(result3.contains("7天无理由退货"), "应该包含退货政策");
        assertTrue(result3.contains("不支持换货"), "应该说明不支持换货");

        // 测试其他产品类型
        String result4 = mcpToolEnabled.queryReturnPolicy("其他");
        assertNotNull(result4, "查询结果不应该为null");
        assertTrue(result4.contains("一般商品"), "应该返回一般商品政策");

        // 测试本地工具
        String result5 = mcpToolDisabled.queryReturnPolicy("电子产品");
        assertNotNull(result5, "本地工具查询结果不应该为null");
        assertTrue(result5.contains("退换货政策"), "本地工具应该返回正确结果");
    }

    @Test
    @DisplayName("测试创建售后工单")
    void testCreateSupportTicket() {
        // 测试创建正常工单
        String result1 = mcpToolEnabled.createSupportTicket(
                "ORD-2024-001",
                "质量问题",
                "产品收到后发现有损坏"
        );
        assertNotNull(result1, "工单创建结果不应该为null");
        assertTrue(result1.contains("售后工单已创建"), "应该提示工单已创建");
        assertTrue(result1.contains("TKT-"), "应该包含工单号");
        assertTrue(result1.contains("ORD-2024-001"), "应该包含订单号");
        assertTrue(result1.contains("质量问题"), "应该包含问题类型");

        // 测试空订单号
        String result2 = mcpToolEnabled.createSupportTicket("", "质量问题", "描述");
        assertNotNull(result2, "工单创建结果不应该为null");
        assertTrue(result2.contains("请提供订单号"), "应该提示提供订单号");

        // 测试本地工具
        String result3 = mcpToolDisabled.createSupportTicket(
                "ORD-2024-002",
                "物流问题",
                "物流信息长时间未更新"
        );
        assertNotNull(result3, "本地工具工单创建结果不应该为null");
        assertTrue(result3.contains("售后工单已创建"), "本地工具应该创建工单");
    }

    @Test
    @DisplayName("测试查询物流信息")
    void testQueryLogistics() {
        // 测试已发货订单的物流
        String result1 = mcpToolEnabled.queryLogistics("ORD-2024-001");
        assertNotNull(result1, "物流查询结果不应该为null");
        assertTrue(result1.contains("物流信息"), "应该包含物流信息标题");
        assertTrue(result1.contains("顺丰速运"), "应该包含物流公司");
        assertTrue(result1.contains("SF"), "应该包含物流单号");

        // 测试未发货订单
        String result2 = mcpToolEnabled.queryLogistics("ORD-2024-003");
        assertNotNull(result2, "物流查询结果不应该为null");
        assertTrue(result2.contains("尚未发货"), "应该提示尚未发货");

        // 测试不存在的订单
        String result3 = mcpToolEnabled.queryLogistics("ORD-9999-999");
        assertNotNull(result3, "物流查询结果不应该为null");
        assertTrue(result3.contains("未找到订单"), "应该提示未找到订单");

        // 测试本地工具
        String result4 = mcpToolDisabled.queryLogistics("ORD-2024-001");
        assertNotNull(result4, "本地工具物流查询结果不应该为null");
        assertTrue(result4.contains("物流信息"), "本地工具应该返回物流信息");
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

        String result1 = mcpToolEnabled.queryOrder("ORD-2024-001");
        assertNotNull(result1, "降级后应该返回本地工具的结果");
        assertTrue(result1.contains("ORD-2024-001"), "降级后应该包含正确的订单信息");

        String result2 = mcpToolEnabled.queryProduct("PROD-001");
        assertNotNull(result2, "降级后应该返回本地工具的结果");
        assertTrue(result2.contains("PROD-001"), "降级后应该包含正确的产品信息");
    }

    @Test
    @DisplayName("测试边界条件和异常情况")
    void testEdgeCasesAndExceptions() {
        // 测试null参数
        assertDoesNotThrow(() -> mcpToolEnabled.queryOrder(null));
        assertDoesNotThrow(() -> mcpToolEnabled.queryProduct(null));
        assertDoesNotThrow(() -> mcpToolEnabled.queryReturnPolicy(null));
        assertDoesNotThrow(() -> mcpToolEnabled.createSupportTicket(null, null, null));
        assertDoesNotThrow(() -> mcpToolEnabled.queryLogistics(null));

        // 测试空字符串参数
        assertDoesNotThrow(() -> mcpToolEnabled.queryOrder(""));
        assertDoesNotThrow(() -> mcpToolEnabled.queryProduct(""));
        assertDoesNotThrow(() -> mcpToolEnabled.queryReturnPolicy(""));
        assertDoesNotThrow(() -> mcpToolEnabled.createSupportTicket("", "", ""));
        assertDoesNotThrow(() -> mcpToolEnabled.queryLogistics(""));

        // 测试特殊字符
        String specialChars = "!@#$%^&*()_+-=[]{}|;':\",./<>?";
        assertDoesNotThrow(() -> mcpToolEnabled.queryOrder(specialChars));
        assertDoesNotThrow(() -> mcpToolEnabled.queryProduct(specialChars));
    }

    @Test
    @DisplayName("测试MCP配置信息获取")
    void testGetMcpInfo() {
        String info1 = mcpToolEnabled.getMcpInfo();
        assertNotNull(info1, "MCP配置信息不应该为null");
        assertTrue(info1.contains("客服MCP工具配置"), "应该包含配置标题");
        assertTrue(info1.contains("服务器URL"), "应该包含服务器URL");
        assertTrue(info1.contains("启用状态"), "应该包含启用状态");
        assertTrue(info1.contains("超时时间"), "应该包含超时时间");
        assertTrue(info1.contains("降级策略"), "应该包含降级策略说明");

        String info2 = mcpToolDisabled.getMcpInfo();
        assertNotNull(info2, "本地工具配置信息不应该为null");
        assertTrue(info2.contains("已禁用"), "应该显示禁用状态");
    }
}
