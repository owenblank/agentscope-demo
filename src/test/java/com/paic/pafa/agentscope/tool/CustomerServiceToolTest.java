package com.paic.pafa.agentscope.tool;

import com.paic.pafa.agentscope.agents.customerservice.tools.CustomerServiceTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CustomerServiceTool单元测试
 */
class CustomerServiceToolTest {

    private CustomerServiceTool tool;

    @BeforeEach
    void setUp() {
        tool = new CustomerServiceTool();
    }

    @Test
    void testQueryOrderExisting() {
        String result = tool.queryOrder("ORD-2024-001");

        assertNotNull(result);
        assertTrue(result.contains("订单号"));
        assertTrue(result.contains("ORD-2024-001"));
        assertTrue(result.contains("状态"));
    }

    @Test
    void testQueryOrderNonExisting() {
        String result = tool.queryOrder("ORD-999999");

        assertNotNull(result);
        assertTrue(result.contains("未找到订单"));
        assertTrue(result.contains("ORD-999999"));
    }

    @Test
    void testQueryOrderWithNull() {
        String result = tool.queryOrder(null);

        assertEquals("请提供订单号", result);
    }

    @Test
    void testQueryOrderWithEmpty() {
        String result = tool.queryOrder("");

        assertEquals("请提供订单号", result);
    }

    @Test
    void testQueryOrderFormat() {
        String result = tool.queryOrder("ORD-2024-001");

        // 验证返回格式包含必要字段
        assertTrue(result.contains("订单号"));
        assertTrue(result.contains("产品"));
        assertTrue(result.contains("金额"));
        assertTrue(result.contains("状态"));
    }

    @Test
    void testQueryProductExisting() {
        String result = tool.queryProduct("PROD-001");

        assertNotNull(result);
        assertTrue(result.contains("产品ID"));
        assertTrue(result.contains("PROD-001"));
        assertTrue(result.contains("价格"));
    }

    @Test
    void testQueryProductNonExisting() {
        String result = tool.queryProduct("PROD-999999");

        assertNotNull(result);
        assertTrue(result.contains("未找到产品"));
    }

    @Test
    void testQueryProductWithNull() {
        String result = tool.queryProduct(null);

        assertEquals("请提供产品ID", result);
    }

    @Test
    void testQueryProductFormat() {
        String result = tool.queryProduct("PROD-001");

        // 验证返回格式包含必要字段
        assertTrue(result.contains("产品ID") || result.contains("产品"));
        assertTrue(result.contains("价格"));
        assertTrue(result.contains("库存"));
    }

    @Test
    void testQueryLogisticsExistingOrder() {
        String result = tool.queryLogistics("ORD-2024-001");

        assertNotNull(result);
        assertTrue(result.contains("物流"));
    }

    @Test
    void testQueryLogisticsNonExistingOrder() {
        String result = tool.queryLogistics("ORD-999999");

        assertNotNull(result);
        assertTrue(result.contains("未找到订单"));
    }

    @Test
    void testQueryLogisticsWithNull() {
        String result = tool.queryLogistics(null);

        assertEquals("请提供订单号", result);
    }

    @Test
    void testQueryReturnPolicyElectronics() {
        String result = tool.queryReturnPolicy("电子产品");

        assertNotNull(result);
        assertTrue(result.contains("退换货政策"));
        assertTrue(result.contains("7天") || result.contains("15天"));
    }

    @Test
    void testQueryReturnPolicyClothing() {
        String result = tool.queryReturnPolicy("服装");

        assertNotNull(result);
        assertTrue(result.contains("退换货政策"));
    }

    @Test
    void testQueryReturnPolicyBooks() {
        String result = tool.queryReturnPolicy("书籍");

        assertNotNull(result);
        assertTrue(result.contains("退换货政策"));
    }

    @Test
    void testQueryReturnPolicyWithNull() {
        String result = tool.queryReturnPolicy(null);

        assertEquals("请提供产品类型", result);
    }

    @Test
    void testQueryReturnPolicyWithUnknownType() {
        String result = tool.queryReturnPolicy("未知类型");

        assertNotNull(result);
        assertTrue(result.contains("退换货政策"));
    }

    @Test
    void testCreateSupportTicket() {
        String result = tool.createSupportTicket(
            "ORD-2024-001",
            "质量问题",
            "产品有缺陷"
        );

        assertNotNull(result);
        assertTrue(result.contains("售后工单"));
        assertTrue(result.contains("已创建"));
        assertTrue(result.contains("TKT-"));
    }

    @Test
    void testCreateSupportTicketWithNullOrderId() {
        String result = tool.createSupportTicket(
            null,
            "质量问题",
            "产品有缺陷"
        );

        assertEquals("请提供订单号", result);
    }

    @Test
    void testCreateSupportTicketFormat() {
        String result = tool.createSupportTicket(
            "ORD-2024-001",
            "质量问题",
            "产品有缺陷"
        );

        // 验证返回格式包含必要信息
        assertTrue(result.contains("工单号"));
        assertTrue(result.contains("关联订单"));
        assertTrue(result.contains("问题类型"));
    }

    @Test
    void testQueryOrderDetails() {
        String result = tool.queryOrder("ORD-2024-001");

        // 验证订单详情的完整性
        assertTrue(result.contains("ORD-2024-001"));
        assertTrue(result.contains("产品") || result.contains("金额"));
    }

    @Test
    void testQueryProductDetails() {
        String result = tool.queryProduct("PROD-001");

        // 验证产品详情的完整性
        assertTrue(result.contains("PROD-001"));
        assertTrue(result.contains("价格"));
        assertTrue(result.contains("库存"));
    }

    @Test
    void testMultipleQueries() {
        // 查询多个订单
        String result1 = tool.queryOrder("ORD-2024-001");
        String result2 = tool.queryOrder("ORD-2024-002");
        String result3 = tool.queryOrder("ORD-2024-003");

        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);

        // 验证每个结果都包含对应的订单号
        assertTrue(result1.contains("ORD-2024-001"));
        assertTrue(result2.contains("ORD-2024-002"));
        assertTrue(result3.contains("ORD-2024-003"));
    }

    @Test
    void testQueryProductWithDifferentIds() {
        // 查询多个产品
        String result1 = tool.queryProduct("PROD-001");
        String result2 = tool.queryProduct("PROD-002");

        assertNotNull(result1);
        assertNotNull(result2);

        assertTrue(result1.contains("PROD-001"));
        assertTrue(result2.contains("PROD-002"));
    }
}
