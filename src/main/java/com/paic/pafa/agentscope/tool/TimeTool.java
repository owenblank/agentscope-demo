package com.paic.pafa.agentscope.tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.TimeZone;

/**
 * 时间工具
 *
 * <p>提供当前时间查询功能，支持不同时区和格式。</p>
 *
 * @author AgentScope Demo Team
 * @version 1.0.0
 */

public class TimeTool {
private static final Logger log = LoggerFactory.getLogger(TimeTool.class);

    /**
     * 获取当前时间
     *
     * @param timeZone 时区ID（如"Asia/Shanghai"），可选，默认为系统时区
     * @param format 时间格式（如"yyyy-MM-dd HH:mm:ss"），可选，默认为"yyyy-MM-dd HH:mm:ss"
     * @return 格式化的当前时间字符串
     */
    public String getCurrentTime(String timeZone, String format) {
        try {
            // 使用默认值处理null或空字符串
            String timeZoneId = (timeZone == null || timeZone.trim().isEmpty())
                ? TimeZone.getDefault().getID()
                : timeZone;

            String formatStr = (format == null || format.trim().isEmpty())
                ? "yyyy-MM-dd HH:mm:ss"
                : format;

            // 获取当前时间
            LocalDateTime now = LocalDateTime.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(formatStr);
            String currentTime = now.format(formatter);

            log.debug("获取当前时间: {}, 时区: {}", currentTime, timeZoneId);

            return String.format("当前时间: %s (时区: %s)", currentTime, timeZoneId);

        } catch (Exception e) {
            log.error("获取当前时间失败", e);
            return "获取时间失败: " + e.getMessage();
        }
    }

    /**
     * 获取当前日期
     *
     * @return 当前日期字符串（格式：yyyy-MM-dd）
     */
    public String getCurrentDate() {
        LocalDateTime now = LocalDateTime.now();
        return now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    /**
     * 获取当前时间戳
     *
     * @return Unix时间戳（毫秒）
     */
    public long getCurrentTimestamp() {
        return System.currentTimeMillis();
    }

    /**
     * 获取时区信息
     *
     * @return 系统默认时区信息
     */
    public String getTimezoneInfo() {
        TimeZone tz = TimeZone.getDefault();
        return String.format(
            "时区ID: %s, 显示名称: %s, UTC偏移: %d小时",
            tz.getID(),
            tz.getDisplayName(),
            tz.getRawOffset() / (1000 * 60 * 60)
        );
    }
}
