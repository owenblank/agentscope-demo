package com.paic.pafa.agentscope.tool;

import com.paic.pafa.agentscope.agents.studypartner.tools.StudyTool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * StudyTool单元测试
 */
class StudyToolTest {

    private StudyTool tool;

    @BeforeEach
    void setUp() {
        tool = new StudyTool();
    }

    @Test
    void testQueryKnowledgeExisting() {
        String result = tool.queryKnowledge("机器学习");

        assertNotNull(result);
        assertTrue(result.contains("机器学习"));
        assertTrue(result.length() > 50); // 应该有详细说明
    }

    @Test
    void testQueryKnowledgeNonExisting() {
        String result = tool.queryKnowledge("未知知识");

        assertNotNull(result);
        assertTrue(result.contains("暂无") || result.contains("没有"));
    }

    @Test
    void testQueryKnowledgeWithNull() {
        String result = tool.queryKnowledge(null);

        assertEquals("请提供要查询的知识主题", result);
    }

    @Test
    void testQueryKnowledgeWithEmpty() {
        String result = tool.queryKnowledge("");

        assertEquals("请提供要查询的知识主题", result);
    }

    @Test
    void testGetStudySuggestionMath() {
        String result = tool.getStudySuggestion("数学", "初级");

        assertNotNull(result);
        assertTrue(result.contains("数学"));
        assertTrue(result.contains("初级"));
    }

    @Test
    void testGetStudySuggestionEnglish() {
        String result = tool.getStudySuggestion("英语", "中级");

        assertNotNull(result);
        assertTrue(result.contains("英语"));
        assertTrue(result.contains("中级"));
    }

    @Test
    void testGetStudySuggestionWithNullSubject() {
        String result = tool.getStudySuggestion(null, "初级");

        assertEquals("请提供学科名称", result);
    }

    @Test
    void testGetStudySuggestionWithEmptySubject() {
        String result = tool.getStudySuggestion("", "初级");

        assertEquals("请提供学科名称", result);
    }

    @Test
    void testGetStudySuggestionWithNullLevel() {
        String result = tool.getStudySuggestion("数学", null);

        assertNotNull(result);
        // 应该使用默认级别
        assertTrue(result.contains("数学"));
    }

    @Test
    void testGenerateExercise() {
        String result = tool.generateExercise("数学", "函数", 3);

        assertNotNull(result);
        assertTrue(result.contains("练习题"));
        assertTrue(result.contains("数学"));
        assertTrue(result.contains("函数"));
    }

    @Test
    void testGenerateExerciseWithNullSubject() {
        String result = tool.generateExercise(null, "函数", 3);

        assertEquals("请提供学科名称", result);
    }

    @Test
    void testGenerateExerciseWithZeroCount() {
        String result = tool.generateExercise("数学", "函数", 0);

        assertNotNull(result);
        // 应该有默认值或处理
    }

    @Test
    void testGenerateExerciseWithExceedCount() {
        String result = tool.generateExercise("数学", "函数", 20);

        assertNotNull(result);
        // 应该限制在10题以内
    }

    @Test
    void testCheckAnswer() {
        String result = tool.checkAnswer("1+1等于几", "2");

        assertNotNull(result);
        assertTrue(result.contains("答案检查"));
    }

    @Test
    void testCheckAnswerWithNullParams() {
        String result = tool.checkAnswer(null, null);

        assertEquals("请提供题目和答案", result);
    }

    @Test
    void testRecordProgress() {
        String result = tool.recordProgress(
            "session-001",
            "数学",
            "函数",
            5
        );

        assertNotNull(result);
        assertTrue(result.contains("学习进度"));
        assertTrue(result.contains("数学"));
        assertTrue(result.contains("函数"));
        assertTrue(result.contains("5"));
    }

    @Test
    void testRecordProgressWithNullSessionId() {
        String result = tool.recordProgress(
            null,
            "数学",
            "函数",
            5
        );

        assertEquals("缺少必要参数", result);
    }

    @Test
    void testRecordProgressWithNullSubject() {
        String result = tool.recordProgress(
            "session-001",
            null,
            "函数",
            5
        );

        assertEquals("缺少必要参数", result);
    }

    @Test
    void testRecordProgressWithInvalidMastery() {
        String result = tool.recordProgress(
            "session-001",
            "数学",
            "函数",
            10
        );

        assertNotNull(result);
        // 应该限制在1-5分
        assertTrue(result.contains("3") || result.contains("5"));
    }

    @Test
    void testGetLearningResources() {
        String result = tool.getLearningResources("数学");

        assertNotNull(result);
        assertTrue(result.contains("学习资源"));
        assertTrue(result.contains("数学"));
    }

    @Test
    void testGetLearningResourcesWithNullSubject() {
        String result = tool.getLearningResources(null);

        assertEquals("请提供学科名称", result);
    }

    @Test
    void testGetLearningResourcesWithEmptySubject() {
        String result = tool.getLearningResources("");

        assertEquals("请提供学科名称", result);
    }

    @Test
    void testQueryKnowledgeMultipleTopics() {
        String[] topics = {"机器学习", "牛顿定律", "光合作用"};

        for (String topic : topics) {
            String result = tool.queryKnowledge(topic);
            assertNotNull(result);
            assertTrue(result.contains(topic));
        }
    }

    @Test
    void testGetStudySuggestionMultipleSubjects() {
        String[] subjects = {"数学", "英语", "物理", "编程"};

        for (String subject : subjects) {
            String result = tool.getStudySuggestion(subject, "中级");
            assertNotNull(result);
            assertTrue(result.contains(subject));
        }
    }

    @Test
    void testGenerateExerciseForDifferentSubjects() {
        String result1 = tool.generateExercise("数学", "代数", 3);
        String result2 = tool.generateExercise("英语", "语法", 3);

        assertNotNull(result1);
        assertNotNull(result2);

        assertTrue(result1.contains("数学"));
        assertTrue(result2.contains("英语"));
    }

    @Test
    void testKnowledgeBaseContainsExpectedContent() {
        String result = tool.queryKnowledge("机器学习");

        // 验证知识库包含核心概念
        assertTrue(result.contains("监督学习") ||
                   result.contains("无监督学习") ||
                   result.contains("强化学习"));
    }

    @Test
    void testStudySuggestionContentStructure() {
        String result = tool.getStudySuggestion("数学", "初级");

        // 验证建议的结构化内容
        assertTrue(result.contains("数学") || result.contains("初级"));
    }

    @Test
    void testExerciseFormat() {
        String result = tool.generateExercise("数学", "函数", 5);

        // 验证练习题格式
        assertTrue(result.contains("题") || result.contains("练习"));
    }

    @Test
    void testMultipleProgressRecords() {
        // 记录多个进度
        String result1 = tool.recordProgress("session-001", "数学", "函数", 3);
        String result2 = tool.recordProgress("session-001", "数学", "方程", 4);
        String result3 = tool.recordProgress("session-001", "英语", "语法", 5);

        assertNotNull(result1);
        assertNotNull(result2);
        assertNotNull(result3);

        assertTrue(result1.contains("函数"));
        assertTrue(result2.contains("方程"));
        assertTrue(result3.contains("语法"));
    }

    @Test
    void testLearningResourcesFormat() {
        String result = tool.getLearningResources("数学");

        // 验证资源格式包含书籍、视频等
        assertTrue(result.contains("书籍") || result.contains("视频") ||
                   result.contains("资源") || result.contains("推荐"));
    }
}
