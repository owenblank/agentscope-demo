package com.paic.pafa.agentscope.tool;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * TimeTool单元测试
 */
class TimeToolTest {

    private TimeTool timeTool;

    @BeforeEach
    void setUp() {
        timeTool = new TimeTool();
    }

    @Test
    void testGetCurrentTime() {
        String result = timeTool.getCurrentTime(null, null);
        assertNotNull(result);
        assertTrue(result.contains("当前时间"));
    }

    @Test
    void testGetCurrentTimeWithFormat() {
        String result = timeTool.getCurrentTime("Asia/Shanghai", "yyyy-MM-dd");
        assertNotNull(result);
        assertTrue(result.contains("当前时间"));
    }

    @Test
    void testGetCurrentDate() {
        String result = timeTool.getCurrentDate();
        assertNotNull(result);
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2}"));
    }

    @Test
    void testGetCurrentTimestamp() {
        long timestamp = timeTool.getCurrentTimestamp();
        assertTrue(timestamp > 0);
        assertTrue(timestamp <= System.currentTimeMillis());
    }

    @Test
    void testGetTimezoneInfo() {
        String result = timeTool.getTimezoneInfo();
        assertNotNull(result);
        assertTrue(result.contains("时区ID"));
    }
}
