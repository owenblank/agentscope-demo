package com.paic.pafa.agentscope.tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 计算器工具
 *
 * <p>提供基本的数学运算功能，包括加减乘除和幂运算。</p>
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 */

public class CalculatorTool {
private static final Logger log = LoggerFactory.getLogger(CalculatorTool.class);

    /**
     * 加法运算
     *
     * @param a 第一个数
     * @param b 第二个数
     * @return 两数之和
     */
    public double add(double a, double b) {
        log.debug("执行加法: {} + {}", a, b);
        return a + b;
    }

    /**
     * 减法运算
     *
     * @param a 被减数
     * @param b 减数
     * @return 两数之差
     */
    public double subtract(double a, double b) {
        log.debug("执行减法: {} - {}", a, b);
        return a - b;
    }

    /**
     * 乘法运算
     *
     * @param a 第一个乘数
     * @param b 第二个乘数
     * @return 两数之积
     */
    public double multiply(double a, double b) {
        log.debug("执行乘法: {} × {}", a, b);
        return a * b;
    }

    /**
     * 除法运算
     *
     * @param a 被除数
     * @param b 除数
     * @return 两数之商
     * @throws ArithmeticException 当除数为0时抛出异常
     */
    public double divide(double a, double b) {
        if (b == 0) {
            log.error("除数不能为0");
            throw new ArithmeticException("除数不能为0");
        }
        log.debug("执行除法: {} ÷ {}", a, b);
        return a / b;
    }

    /**
     * 幂运算
     *
     * @param base 底数
     * @param exponent 指数
     * @return 幂运算结果
     */
    public double power(double base, double exponent) {
        log.debug("执行幂运算: {} ^ {}", base, exponent);
        return Math.pow(base, exponent);
    }

    /**
     * 平方根
     *
     * @param a 数值
     * @return 平方根
     * @throws IllegalArgumentException 当数值为负数时抛出异常
     */
    public double sqrt(double a) {
        if (a < 0) {
            log.error("不能对负数求平方根: {}", a);
            throw new IllegalArgumentException("不能对负数求平方根");
        }
        log.debug("执行平方根: √{}", a);
        return Math.sqrt(a);
    }

    /**
     * 计算表达式（简单实现）
     *
     * @param expression 数学表达式（如"2+3*4"）
     * @return 计算结果
     */
    public String calculate(String expression) {
        try {
            // 使用JavaScript引擎进行表达式计算（简单实现）
            // 注意：生产环境中应该使用更安全的表达式解析器
            log.debug("计算表达式: {}", expression);

            // 这里是一个简化的实现
            // 实际项目中应该使用专门的表达式解析库
            return "表达式计算功能（需要集成表达式解析库）: " + expression;

        } catch (Exception e) {
            log.error("计算表达式失败: {}", expression, e);
            return "计算失败: " + e.getMessage();
        }
    }
}
