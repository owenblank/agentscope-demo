package com.paic.pafa.agentscope.tool;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * WeatherTool单元测试
 */
class WeatherToolTest {

    private WeatherTool weatherTool;

    @BeforeEach
    void setUp() {
        weatherTool = new WeatherTool();
    }

    @Test
    void testGetWeather() {
        String result = weatherTool.getWeather("北京", 3);

        assertNotNull(result);
        assertTrue(result.contains("北京"));
        assertTrue(result.contains("天气预报"));
    }

    @Test
    void testGetWeatherWithNullCity() {
        String result = weatherTool.getWeather(null, 3);

        assertEquals("请提供城市名称", result);
    }

    @Test
    void testGetWeatherWithEmptyCity() {
        String result = weatherTool.getWeather("", 3);

        assertEquals("请提供城市名称", result);
    }

    @Test
    void testGetWeatherWithZeroDays() {
        String result = weatherTool.getWeather("上海", 0);

        assertNotNull(result);
        assertTrue(result.contains("上海"));
    }

    @Test
    void testGetWeatherWithExceedDays() {
        String result = weatherTool.getWeather("广州", 10);

        assertNotNull(result);
        // 应该限制在7天
        assertTrue(result.contains("广州"));
    }

    @Test
    void testGetTemperature() {
        String result = weatherTool.getTemperature("深圳");

        assertNotNull(result);
        assertTrue(result.contains("深圳"));
        assertTrue(result.contains("当前温度"));
        assertTrue(result.contains("℃"));
    }

    @Test
    void testGetTemperatureWithNullCity() {
        String result = weatherTool.getTemperature(null);

        assertEquals("请提供城市名称", result);
    }

    @Test
    void testGetTemperatureWithEmptyCity() {
        String result = weatherTool.getTemperature("");

        assertEquals("请提供城市名称", result);
    }

    @Test
    void testGetAirQuality() {
        String result = weatherTool.getAirQuality("成都");

        assertNotNull(result);
        assertTrue(result.contains("成都"));
        assertTrue(result.contains("空气质量指数"));
        assertTrue(result.contains("AQI"));
    }

    @Test
    void testGetAirQualityWithNullCity() {
        String result = weatherTool.getAirQuality(null);

        assertEquals("请提供城市名称", result);
    }

    @Test
    void testGetWeatherAlert() {
        String result = weatherTool.getWeatherAlert("杭州");

        assertNotNull(result);
        assertTrue(result.contains("杭州"));
        // 可能包含预警信息或无预警信息
    }

    @Test
    void testGetWeatherAlertWithNullCity() {
        String result = weatherTool.getWeatherAlert(null);

        assertEquals("请提供城市名称", result);
    }

    @Test
    void testWeatherFormatConsistency() {
        String result = weatherTool.getWeather("北京", 3);

        // 验证格式包含必要的元素（使用更灵活的验证）
        assertTrue(result.contains("【"), "天气信息应该包含开始括号");
        assertTrue(result.contains("】"), "天气信息应该包含结束括号");
        assertTrue(result.contains("℃") || result.contains("°C"), "天气信息应该包含温度符号");
        assertTrue(result.contains("风力") || result.contains("风级"), "天气信息应该包含风力信息");

        // 验证包含城市名称
        assertTrue(result.contains("北京"), "天气信息应该包含城市名称");

        // 验证包含天数信息
        assertTrue(result.contains("今天") || result.contains("明天"), "天气信息应该包含天数标识");
    }

    @Test
    void testMultipleCityQueries() {
        String[] cities = {"北京", "上海", "广州", "深圳", "成都"};

        for (String city : cities) {
            String result = weatherTool.getWeather(city, 1);
            assertNotNull(result);
            assertTrue(result.contains(city));
        }
    }

    @Test
    void testGetWeatherReturnsValidData() {
        String result = weatherTool.getWeather("北京", 1);

        // 验证返回的数据格式合理
        assertTrue(result.length() > 0);
        assertTrue(result.contains("今天"));
    }

    @Test
    void testGetAirQualityReturnsValidLevel() {
        String result = weatherTool.getAirQuality("北京");

        // 验证空气质量等级
        assertTrue(result.contains("优") ||
                   result.contains("良") ||
                   result.contains("轻度污染") ||
                   result.contains("中度污染") ||
                   result.contains("重度污染"));
    }
}
