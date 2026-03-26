package com.paic.pafa.agentscope.tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

// import io.agentscope.core.tool.AgentTool;
// import io.agentscope.core.tool.ToolParam;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * 天气工具
 *
 * <p>提供天气查询功能。这是一个模拟实现，实际项目中应该集成真实的天气API。</p>
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 */

public class WeatherTool {
private static final Logger log = LoggerFactory.getLogger(WeatherTool.class);

    private final Random random = new Random();

    /**
     * 查询天气
     *
     * @param city 城市名称
     * @param days 查询天数（1-7天），默认1天
     * @return 天气信息
     */
    // @AgentTool(name = "get_weather")
    public String getWeather(
        // @ToolParam(description = "城市名称，如北京、上海、广州")
        String city,

        // @ToolParam(description = "查询天数，1-7天，默认为1天")
        Integer days
    ) {
        if (city == null || city.trim().isEmpty()) {
            return "请提供城市名称";
        }

        int queryDays = (days == null || days < 1 || days > 7) ? 1 : days;

        log.debug("查询{}天气，天数: {}", city, queryDays);

        // 模拟天气数据
        StringBuilder result = new StringBuilder();
        result.append(String.format("【%s天气预报】\n", city));

        for (int i = 0; i < queryDays; i++) {
            String dayInfo = generateDayWeather(city, i);
            result.append(dayInfo).append("\n");
        }

        return result.toString();
    }

    /**
     * 获取当前温度
     *
     * @param city 城市名称
     * @return 当前温度
     */
    // @AgentTool(name = "get_temperature")
    public String getTemperature(
        // @ToolParam(description = "城市名称")
        String city
    ) {
        if (city == null || city.trim().isEmpty()) {
            return "请提供城市名称";
        }

        // 模拟温度数据
        int temp = 15 + random.nextInt(20);
        log.debug("查询{}当前温度: {}℃", city, temp);

        return String.format("%s当前温度: %d℃", city, temp);
    }

    /**
     * 获取空气质量
     *
     * @param city 城市名称
     * @return 空气质量信息
     */
    // @AgentTool(name = "get_air_quality")
    public String getAirQuality(
        // @ToolParam(description = "城市名称")
        String city
    ) {
        if (city == null || city.trim().isEmpty()) {
            return "请提供城市名称";
        }

        // 模拟空气质量数据
        String[] aqiLevels = {"优", "良", "轻度污染", "中度污染", "重度污染"};
        int aqiIndex = random.nextInt(aqiLevels.length);
        int aqiValue = 20 + random.nextInt(150);

        log.debug("查询{}空气质量: AQI {}, {}", city, aqiValue, aqiLevels[aqiIndex]);

        return String.format("%s空气质量指数(AQI): %d, 等级: %s", city, aqiValue, aqiLevels[aqiIndex]);
    }

    /**
     * 生成单日天气信息（模拟）
     *
     * @param city 城市名称
     * @param dayOffset 天数偏移（0表示今天）
     * @return 天气信息字符串
     */
    private String generateDayWeather(String city, int dayOffset) {
        String[] weatherTypes = {"晴", "多云", "阴", "小雨", "中雨"};
        String weather = weatherTypes[random.nextInt(weatherTypes.length)];

        int highTemp = 20 + random.nextInt(15);
        int lowTemp = highTemp - 5 - random.nextInt(8);
        int humidity = 40 + random.nextInt(50);
        int windLevel = 1 + random.nextInt(5);

        String dayLabel = dayOffset == 0 ? "今天" : dayOffset == 1 ? "明天" : dayOffset + "天后";

        return String.format("%s: %s, %d℃~%d℃, 湿度%d%%, 风力%d级",
            dayLabel, weather, lowTemp, highTemp, humidity, windLevel);
    }

    /**
     * 获取天气预警信息
     *
     * @param city 城市名称
     * @return 天气预警信息
     */
    // @AgentTool(name = "get_weather_alert")
    public String getWeatherAlert(
        // @ToolParam(description = "城市名称")
        String city
    ) {
        if (city == null || city.trim().isEmpty()) {
            return "请提供城市名称";
        }

        // 大部分情况下没有预警
        if (random.nextDouble() > 0.3) {
            return String.format("%s当前无天气预警", city);
        }

        // 模拟预警信息
        String[] alertTypes = {"暴雨蓝色预警", "高温黄色预警", "大风蓝色预警", "寒潮蓝色预警"};
        String alert = alertTypes[random.nextInt(alertTypes.length)];

        log.debug("查询{}天气预警: {}", city, alert);

        return String.format("【天气预警】%s发布%s", city, alert);
    }
}
