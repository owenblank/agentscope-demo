package com.paic.pafa.agentscope.agents.customerservice.tools;

import com.paic.pafa.agentscope.agents.customerservice.tools.CustomerServiceTool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * 客服MCP工具
 *
 * <p>通过MCP协议连接外部客服服务，提供订单查询、产品咨询等功能。
 * 当MCP服务不可用时，自动降级到本地CustomerServiceTool。</p>
 *
 * <p>MCP (Model Context Protocol) 工具设计：</p>
 * <ul>
 *   <li>优先使用MCP远程服务调用</li>
 *   <li>MCP失败时自动降级到本地工具</li>
 *   <li>支持配置开关控制</li>
 *   <li>与现有CustomerServiceTool保持一致的接口</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public class McpCustomerServiceTool {
    private static final Logger log = LoggerFactory.getLogger(McpCustomerServiceTool.class);

    private final CustomerServiceTool localTool;
    private final String serverUrl;
    private final boolean enabled;
    private final int timeout;

    /**
     * 构造函数
     *
     * @param serverUrl MCP服务器URL
     * @param enabled 是否启用MCP
     * @param timeout 超时时间（毫秒）
     */
    public McpCustomerServiceTool(String serverUrl, boolean enabled, int timeout) {
        this.serverUrl = serverUrl;
        this.enabled = enabled;
        this.timeout = timeout;
        this.localTool = new CustomerServiceTool();

        log.info("客服MCP工具初始化: serverUrl={}, enabled={}, timeout={}ms",
                serverUrl, enabled, timeout);
    }

    /**
     * 默认构造函数（MCP禁用，仅使用本地工具）
     */
    public McpCustomerServiceTool() {
        this("http://localhost:3000/mcp", false, 5000);
    }

    /**
     * 查询订单信息
     *
     * @param orderId 订单号
     * @return 订单信息
     */
    public String queryOrder(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return "请提供订单号";
        }

        log.debug("查询订单: {}", orderId);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                String result = callMcpService("query_order", Map.of("orderId", orderId));
                if (result != null) {
                    log.info("MCP服务查询订单成功: {}", orderId);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务查询订单失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.queryOrder(orderId);
    }

    /**
     * 查询产品信息
     *
     * @param productId 产品ID
     * @return 产品信息
     */
    public String queryProduct(String productId) {
        if (productId == null || productId.trim().isEmpty()) {
            return "请提供产品ID";
        }

        log.debug("查询产品: {}", productId);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                String result = callMcpService("query_product", Map.of("productId", productId));
                if (result != null) {
                    log.info("MCP服务查询产品成功: {}", productId);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务查询产品失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.queryProduct(productId);
    }

    /**
     * 查询退换货政策
     *
     * @param productType 产品类型
     * @return 退换货政策
     */
    public String queryReturnPolicy(String productType) {
        if (productType == null || productType.trim().isEmpty()) {
            return "请提供产品类型";
        }

        log.debug("查询退换货政策: {}", productType);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                String result = callMcpService("query_return_policy",
                        Map.of("productType", productType));
                if (result != null) {
                    log.info("MCP服务查询退换货政策成功: {}", productType);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务查询退换货政策失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.queryReturnPolicy(productType);
    }

    /**
     * 创建售后工单
     *
     * @param orderId 订单号
     * @param issueType 问题类型
     * @param description 问题描述
     * @return 工单信息
     */
    public String createSupportTicket(String orderId, String issueType, String description) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return "请提供订单号";
        }

        log.debug("创建售后工单: {}, 类型: {}", orderId, issueType);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                Map<String, Object> params = Map.of(
                        "orderId", orderId,
                        "issueType", issueType,
                        "description", description
                );
                String result = callMcpService("create_support_ticket", params);
                if (result != null) {
                    log.info("MCP服务创建售后工单成功: {}", orderId);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务创建售后工单失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.createSupportTicket(orderId, issueType, description);
    }

    /**
     * 查询物流信息
     *
     * @param orderId 订单号
     * @return 物流信息
     */
    public String queryLogistics(String orderId) {
        if (orderId == null || orderId.trim().isEmpty()) {
            return "请提供订单号";
        }

        log.debug("查询物流: {}", orderId);

        // 尝试使用MCP服务
        if (enabled) {
            try {
                String result = callMcpService("query_logistics", Map.of("orderId", orderId));
                if (result != null) {
                    log.info("MCP服务查询物流成功: {}", orderId);
                    return result;
                }
            } catch (Exception e) {
                log.warn("MCP服务查询物流失败，降级到本地工具: {}", e.getMessage());
            }
        }

        // 降级到本地工具
        return localTool.queryLogistics(orderId);
    }

    /**
     * 调用MCP服务（模拟实现）
     *
     * <p>实际实现中，这里应该使用agentscope-core的MCP客户端组件。</p>
     * <p>当前版本为模拟实现，返回null触发降级到本地工具。</p>
     *
     * @param method 方法名
     * @param params 参数
     * @return MCP服务返回结果，失败返回null
     */
    private String callMcpService(String method, Map<String, Object> params) {
        log.debug("模拟调用MCP服务: {} -> {}", serverUrl, method);

        // TODO: 实际实现时，这里应该使用agentscope-core的MCP客户端
        // 例如：
        // McpClient client = McpClientBuilder.create(serverUrl).build();
        // return client.call(method, params);

        // 当前模拟实现：返回null触发降级
        log.debug("MCP服务暂未实际实现，返回null以触发降级");
        return null;
    }

    /**
     * 检查MCP服务是否可用
     *
     * @return 是否可用
     */
    public boolean isMcpAvailable() {
        if (!enabled) {
            return false;
        }

        try {
            // 尝试调用健康检查接口
            return callMcpService("health_check", Map.of()) != null;
        } catch (Exception e) {
            log.debug("MCP服务健康检查失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 获取MCP配置信息
     *
     * @return 配置信息字符串
     */
    public String getMcpInfo() {
        return String.format(
                "客服MCP工具配置:\n" +
                "- 服务器URL: %s\n" +
                "- 启用状态: %s\n" +
                "- 超时时间: %dms\n" +
                "- 服务可用: %s\n" +
                "- 降级策略: %s",
                serverUrl,
                enabled ? "已启用" : "已禁用",
                timeout,
                isMcpAvailable() ? "是" : "否",
                enabled ? "MCP失败时自动降级到本地工具" : "仅使用本地工具"
        );
    }
}
