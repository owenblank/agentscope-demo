package com.paic.pafa.agentscope.agents.customerservice.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// import io.agentscope.core.tool.AgentTool;
// import io.agentscope.core.tool.ToolParam;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 客服工具
 *
 * <p>提供客服相关的功能，如订单查询、产品信息查询、售后服务等。</p>
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 */

public class CustomerServiceTool {
private static final Logger log = LoggerFactory.getLogger(CustomerServiceTool.class);

    // 模拟订单数据库
    private final Map<String, OrderInfo> orderDatabase = new HashMap<>();

    // 模拟产品数据库
    private final Map<String, ProductInfo> productDatabase = new HashMap<>();

    public CustomerServiceTool() {
        // 初始化模拟数据
        initMockData();
    }

    /**
     * 查询订单信息
     *
     * @param orderId 订单号
     * @return 订单信息
     */
    // @AgentTool(name = "query_order")
    public String queryOrder(
        // @ToolParam(description = "订单号，如ORD-2024-001")
        String orderId
    ) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return "请提供订单号";
        }

        log.debug("查询订单: {}", orderId);

        OrderInfo order = orderDatabase.get(orderId);
        if (order == null) {
            return String.format("未找到订单: %s，请确认订单号是否正确", orderId);
        }

        return String.format(
            "【订单信息】\n" +
            "订单号: %s\n" +
            "产品: %s\n" +
            "数量: %d\n" +
            "金额: ¥%.2f\n" +
            "状态: %s\n" +
            "下单时间: %s\n" +
            "预计送达: %s",
            order.orderId,
            order.productName,
            order.quantity,
            order.amount,
            order.status,
            order.orderTime,
            order.estimatedDelivery
        );
    }

    /**
     * 查询产品信息
     *
     * @param productId 产品ID
     * @return 产品信息
     */
    // @AgentTool(name = "query_product")
    public String queryProduct(
        // @ToolParam(description = "产品ID，如PROD-001")
        String productId
    ) {
        if (productId == null || productId.trim().isEmpty()) {
            return "请提供产品ID";
        }

        log.debug("查询产品: {}", productId);

        ProductInfo product = productDatabase.get(productId);
        if (product == null) {
            return String.format("未找到产品: %s", productId);
        }

        return String.format(
            "【产品信息】\n" +
            "产品ID: %s\n" +
            "产品名称: %s\n" +
            "价格: ¥%.2f\n" +
            "库存: %d\n" +
            "描述: %s\n" +
            "评分: %.1f/5.0",
            product.productId,
            product.productName,
            product.price,
            product.stock,
            product.description,
            product.rating
        );
    }

    /**
     * 查询退换货政策
     *
     * @param productType 产品类型（如"电子产品"、"服装"）
     * @return 退换货政策
     */
    // @AgentTool(name = "query_return_policy")
    public String queryReturnPolicy(
        // @ToolParam(description = "产品类型，如电子产品、服装、书籍等")
        String productType
    ) {
        if (productType == null || productType.trim().isEmpty()) {
            return "请提供产品类型";
        }

        log.debug("查询退换货政策: {}", productType);

        String policy = switch (productType.toLowerCase()) {
            case "电子产品" -> "电子产品支持7天无理由退货，15天换货。需保证产品包装完好，配件齐全。";
            case "服装" -> "服装支持15天无理由退货，30天换货。需保证未洗涤、未穿着，吊牌完整。";
            case "书籍" -> "书籍支持7天无理由退货（不拆封），不支持换货。";
            default -> "一般商品支持7天无理由退货，具体政策请参考商品页面说明。";
        };

        return String.format("【%s退换货政策】\n%s", productType, policy);
    }

    /**
     * 创建售后工单
     *
     * @param orderId 订单号
     * @param issueType 问题类型（如"质量问题"、"物流问题"、"其他"）
     * @param description 问题描述
     * @return 工单信息
     */
    // @AgentTool(name = "create_support_ticket")
    public String createSupportTicket(
        // @ToolParam(description = "订单号")
        String orderId,

        // @ToolParam(description = "问题类型，如质量问题、物流问题、其他")
        String issueType,

        // @ToolParam(description = "详细的问题描述")
        String description
    ) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return "请提供订单号";
        }

        String ticketId = "TKT-" + System.currentTimeMillis();
        log.info("创建售后工单: {}, 订单: {}, 类型: {}", ticketId, orderId, issueType);

        return String.format(
            "【售后工单已创建】\n" +
            "工单号: %s\n" +
            "关联订单: %s\n" +
            "问题类型: %s\n" +
            "问题描述: %s\n" +
            "客服将在24小时内与您联系",
            ticketId, orderId, issueType, description
        );
    }

    /**
     * 查询物流信息
     *
     * @param orderId 订单号
     * @return 物流信息
     */
    // @AgentTool(name = "query_logistics")
    public String queryLogistics(
        // @ToolParam(description = "订单号")
        String orderId
    ) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return "请提供订单号";
        }

        log.debug("查询物流: {}", orderId);

        OrderInfo order = orderDatabase.get(orderId);
        if (order == null) {
            return String.format("未找到订单: %s", orderId);
        }

        if (!"已发货".equals(order.status) && !"运输中".equals(order.status)) {
            return String.format("订单%s尚未发货", orderId);
        }

        // 模拟物流信息
        return String.format(
            "【物流信息】\n" +
            "订单号: %s\n" +
            "物流公司: 顺丰速运\n" +
            "物流单号: SF%s\n" +
            "最新状态: 已到达%s转运中心\n" +
            "预计送达: %s",
            orderId, orderId.substring(4), "北京", order.estimatedDelivery
        );
    }

    /**
     * 初始化模拟数据
     */
    private void initMockData() {
        // 模拟订单数据
        orderDatabase.put("ORD-2024-001", new OrderInfo(
            "ORD-2024-001",
            "无线蓝牙耳机",
            1,
            299.00,
            "已发货",
            "2024-03-15 10:30",
            "2024-03-18"
        ));

        orderDatabase.put("ORD-2024-002", new OrderInfo(
            "ORD-2024-002",
            "智能手表",
            2,
            1598.00,
            "运输中",
            "2024-03-14 15:20",
            "2024-03-17"
        ));

        orderDatabase.put("ORD-2024-003", new OrderInfo(
            "ORD-2024-003",
            "便携充电宝",
            1,
            129.00,
            "已完成",
            "2024-03-10 09:15",
            "2024-03-12"
        ));

        // 模拟产品数据
        productDatabase.put("PROD-001", new ProductInfo(
            "PROD-001",
            "无线蓝牙耳机",
            299.00,
            500,
            "高品质音质，主动降噪，30小时续航",
            4.5
        ));

        productDatabase.put("PROD-002", new ProductInfo(
            "PROD-002",
            "智能手表",
            799.00,
            300,
            "健康监测，运动模式，长续航",
            4.7
        ));
    }

    /**
     * 订单信息内部类
     */
    private static class OrderInfo {
        String orderId;
        String productName;
        int quantity;
        double amount;
        String status;
        String orderTime;
        String estimatedDelivery;

        OrderInfo(String orderId, String productName, int quantity,
                  double amount, String status, String orderTime, String estimatedDelivery) {
            this.orderId = orderId;
            this.productName = productName;
            this.quantity = quantity;
            this.amount = amount;
            this.status = status;
            this.orderTime = orderTime;
            this.estimatedDelivery = estimatedDelivery;
        }
    }

    /**
     * 产品信息内部类
     */
    private static class ProductInfo {
        String productId;
        String productName;
        double price;
        int stock;
        String description;
        double rating;

        ProductInfo(String productId, String productName, double price,
                   int stock, String description, double rating) {
            this.productId = productId;
            this.productName = productName;
            this.price = price;
            this.stock = stock;
            this.description = description;
            this.rating = rating;
        }
    }
}
