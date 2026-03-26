package com.paic.pafa.agentscope.tool;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CalculatorTool单元测试
 */
class CalculatorToolTest {

    private CalculatorTool calculator;

    @BeforeEach
    void setUp() {
        calculator = new CalculatorTool();
    }

    @Test
    void testAdd() {
        assertEquals(5.0, calculator.add(2, 3));
        assertEquals(-1.0, calculator.add(2, -3));
        assertEquals(0.0, calculator.add(0, 0), 0.001);
    }

    @Test
    void testSubtract() {
        assertEquals(2.0, calculator.subtract(5, 3));
        assertEquals(-2.0, calculator.subtract(3, 5));
        assertEquals(0.0, calculator.subtract(5, 5), 0.001);
    }

    @Test
    void testMultiply() {
        assertEquals(6.0, calculator.multiply(2, 3));
        assertEquals(-6.0, calculator.multiply(2, -3));
        assertEquals(0.0, calculator.multiply(5, 0), 0.001);
    }

    @Test
    void testDivide() {
        assertEquals(2.5, calculator.divide(5, 2));
        assertEquals(2.0, calculator.divide(4, 2));
    }

    @Test
    void testDivideByZero() {
        assertThrows(ArithmeticException.class, () -> calculator.divide(5, 0));
    }

    @Test
    void testPower() {
        assertEquals(8.0, calculator.power(2, 3));
        assertEquals(1.0, calculator.power(5, 0));
        assertEquals(0.25, calculator.power(2, -2));
    }

    @Test
    void testSqrt() {
        assertEquals(4.0, calculator.sqrt(16));
        assertEquals(2.0, calculator.sqrt(4));
        assertEquals(0.0, calculator.sqrt(0));
    }

    @Test
    void testSqrtNegative() {
        assertThrows(IllegalArgumentException.class, () -> calculator.sqrt(-4));
    }
}
