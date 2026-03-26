package com.paic.pafa.agentscope.memory.retriever;

import io.agentscope.core.message.Msg;
import io.agentscope.core.memory.Memory;

import java.time.Instant;
import java.util.List;
import java.util.function.Predicate;

/**
 * 记忆检索器接口
 *
 * <p>提供记忆检索和召回的核心能力，支持多种检索策略。</p>
 *
 * <p>主要功能：</p>
 * <ul>
 *   <li>关键词检索：根据关键词搜索消息</li>
 *   <li>时间范围检索：检索指定时间范围内的消息</li>
 *   <li>语义相似度检索：基于语义相似度检索消息</li>
 *   <li>正则表达式检索：使用正则表达式搜索</li>
 *   <li>自定义条件检索：支持自定义检索逻辑</li>
 * </ul>
 *
 * @author AgentScope Demo Team
 * @version 3.0.0
 */
public interface MemoryRetriever {

    /**
     * 检索记忆（使用默认配置）
     *
     * @param memory 记忆组件
     * @param query 查询条件
     * @return 检索结果
     */
    List<Msg> retrieve(Memory memory, String query);

    /**
     * 关键词检索
     *
     * @param memory 记忆组件
     * @param keyword 关键词
     * @return 包含关键词的消息列表
     */
    List<Msg> retrieveByKeyword(Memory memory, String keyword);

    /**
     * 关键词检索（多条消息）
     *
     * @param messages 消息列表
     * @param keyword 关键词
     * @return 包含关键词的消息列表
     */
    List<Msg> retrieveByKeyword(List<Msg> messages, String keyword);

    /**
     * 多关键词检索（OR逻辑）
     *
     * @param memory 记忆组件
     * @param keywords 关键词列表
     * @return 包含任一关键词的消息列表
     */
    List<Msg> retrieveByKeywords(Memory memory, List<String> keywords);

    /**
     * 多关键词检索（AND逻辑）
     *
     * @param memory 记忆组件
     * @param keywords 关键词列表
     * @return 包含所有关键词的消息列表
     */
    List<Msg> retrieveByAllKeywords(Memory memory, List<String> keywords);

    /**
     * 时间范围检索
     *
     * @param memory 记忆组件
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 指定时间范围内的消息列表
     */
    List<Msg> retrieveByTimeRange(Memory memory, Instant startTime, Instant endTime);

    /**
     * 最近N条消息检索
     *
     * @param memory 记忆组件
     * @param count 消息数量
     * @return 最近的消息列表
     */
    List<Msg> retrieveRecent(Memory memory, int count);

    /**
     * 正则表达式检索
     *
     * @param memory 记忆组件
     * @param regex 正则表达式
     * @return 匹配的消息列表
     */
    List<Msg> retrieveByRegex(Memory memory, String regex);

    /**
     * 自定义条件检索
     *
     * @param memory 记忆组件
     * @param condition 过滤条件
     * @return 符合条件的消息列表
     */
    List<Msg> retrieveByCondition(Memory memory, Predicate<Msg> condition);

    /**
     * 语义相似度检索（简化版）
     *
     * <p>基于简单的字符串相似度计算，实际生产环境可使用向量数据库。</p>
     *
     * @param memory 记忆组件
     * @param query 查询文本
     * @param topK 返回最相似的K条消息
     * @return 最相似的消息列表
     */
    List<Msg> retrieveBySimilarity(Memory memory, String query, int topK);

    /**
     * 上下文检索
     *
     * <p>检索与指定消息相关的上下文（前后N条消息）。</p>
     *
     * @param memory 记忆组件
     * @param messageIndex 消息索引
     * @param contextSize 上下文大小
     * @return 上下文消息列表
     */
    List<Msg> retrieveContext(Memory memory, int messageIndex, int contextSize);
}
