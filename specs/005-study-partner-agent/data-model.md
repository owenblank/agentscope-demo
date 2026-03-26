# 智能学习伴侣Agent数据模型

## 文档信息
- **文档编号**: SDD-005-DATA
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

本文档详细描述智能学习伴侣Agent中使用的数据模型，包括知识库、练习题、学习进度等业务实体的数据结构。

## 2. 核心数据模型

### 2.1 Knowledge（知识点）

#### 描述
表示学科知识点信息

#### 数据结构
```java
public class Knowledge {
    private String topic;              // 知识主题
    private String subject;            // 学科
    private String content;            // 知识内容
    private String difficulty;         // 难度级别
    private List<String> examples;     // 示例列表
    private List<String> relatedTopics; // 相关主题
    private LocalDateTime createTime;   // 创建时间

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| topic | String | 知识主题 | 二次函数 |
| subject | String | 学科 | 数学 |
| content | String | 知识内容 | 详细的知识讲解 |
| difficulty | String | 难度级别 | 初级/中级/高级 |
| examples | List<String> | 示例列表 | 具体示例 |
| relatedTopics | List<String> | 相关主题 | 函数、方程 |

#### JSON格式

```json
{
  "topic": "二次函数",
  "subject": "数学",
  "content": "二次函数是形如y=ax²+bx+c（a≠0）的函数...",
  "difficulty": "中级",
  "examples": [
    "y=x²-2x+1",
    "y=-x²+4x-3"
  ],
  "relatedTopics": ["函数", "方程", "不等式"],
  "createTime": "2026-01-01T00:00:00"
}
```

### 2.2 Exercise（练习题）

#### 描述
表示练习题信息

#### 数据结构
```java
public class Exercise {
    private String id;                 // 题目ID
    private String subject;           // 学科
    private String topic;             // 主题
    private String type;              // 题型
    private String question;         // 题目内容
    private String answer;           // 参考答案
    private String explanation;       // 答案解析
    private String difficulty;        // 难度级别
    private LocalDateTime createTime;  // 创建时间

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | String | 题目ID | EXE-MATH-001 |
| subject | String | 学科 | 数学 |
| topic | String | 主题 | 二次函数 |
| type | String | 题型 | 选择题/填空题/计算题 |
| question | String | 题目内容 | 计算题内容 |
| answer | String | 参考答案 | 4 |
| explanation | String | 答案解析 | 详细解析 |
| difficulty | String | 难度 | 简单/中等/困难 |

#### 题型枚举

```java
public enum ExerciseType {
    MULTIPLE_CHOICE("选择题"),
    FILL_BLANK("填空题"),
    CALCULATION("计算题"),
    PROOF("证明题"),
    APPLICATION("应用题");

    private final String description;
}
```

### 2.3 Progress（学习进度）

#### 描述
表示学生学习进度

#### 数据结构
```java
public class Progress {
    private String sessionId;         // 会话ID
    private String subject;           // 学科
    private String topic;             // 主题
    private int mastery;             // 掌握程度（0-100）
    private LocalDateTime startTime;  // 开始时间
    private LocalDateTime updateTime;  // 更新时间
    private int practiceCount;       // 练习次数
    private double accuracy;         // 准确率
    private List<String> weakPoints; // 薄弱环节

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| sessionId | String | 会话ID | study-001 |
| subject | String | 学科 | 数学 |
| topic | String | 主题 | 二次函数 |
| mastery | int | 掌握程度 | 80（百分比） |
| startTime | LocalDateTime | 开始时间 | 2026-03-19T10:00:00 |
| updateTime | LocalDateTime | 更新时间 | 2026-03-20T15:30:00 |
| practiceCount | int | 练习次数 | 15 |
| accuracy | double | 准确率 | 0.85 |
| weakPoints | List<String> | 薄弱环节 | ["概念理解", "计算准确性"] |

### 2.4 LearningResource（学习资源）

#### 描述
表示学习资源

#### 数据结构
```java
public class LearningResource {
    private String id;               // 资源ID
    private String subject;          // 学科
    private String title;            // 资源标题
    private String type;             // 资源类型
    private String description;      // 资源描述
    private String url;              // 资源链接
    private String provider;         // 提供商
    private String level;            // 适合级别
    private double rating;           // 评分
    private List<String> tags;       // 标签

    // Getter和Setter方法
}
```

#### 字段说明

| 字段 | 类型 | 说明 | 示例 |
|------|------|------|------|
| id | String | 资源ID | RES-001 |
| subject | String | 学科 | 数学 |
| title | String | 标题 | 高中数学教材 |
| type | String | 类型 | 视频/文档/练习 |
| description | String | 描述 | 详细描述 |
| url | String | 链接 | https://... |
| provider | String | 提供商 | XX教育 |
| level | String | 级别 | 高中 |
| rating | double | 评分 | 4.5 |
| tags | List<String> | 标签 | ["函数", "几何"] |

### 2.5 StudySession（学习会话）

#### 描述
表示一次学习会话

#### 数据结构
```java
public class StudySession {
    private String sessionId;        // 会话ID
    private String userId;           // 用户ID
    private String subject;          // 学科
    private LocalDateTime startTime; // 开始时间
    private LocalDateTime endTime;    // 结束时间
    private int duration;            // 持续时间（分钟）
    private int topicsCovered;      // 覆盖主题数
    private int exercisesCompleted; // 完成练习数
    private double overallAccuracy;  // 总体准确率
    private List<String> achievements; // 成就

    // Getter和Setter方法
}
```

## 3. 知识库数据模型

### 3.1 数学知识库结构

```java
Map<String, String> knowledgeBase = {
    "二次函数", "二次函数是形如y=ax²+bx+c（a≠0）的函数...",
    "函数", "函数是一种特殊的对应关系...",
    "方程", "方程是含有未知数的等式...",
    "不等式", "不等式是用不等号连接的式子..."
};
```

### 3.2 知识点关联

```java
public class KnowledgeGraph {
    private Map<String, List<String>> graph;

    public KnowledgeGraph() {
        graph = new HashMap<>();
        graph.put("二次函数", Arrays.asList("函数", "方程", "抛物线"));
        graph.put("古诗词", Arrays.asList("文学", "历史", "文化"));
    }

    public List<String> getRelatedTopics(String topic) {
        return graph.getOrDefault(topic, Collections.emptyList());
    }
}
```

## 4. 练习题生成模型

### 4.1 题目模板

```java
public class ExerciseTemplate {
    private String type;          // 题型
    private String template;      // 题目模板
    private List<String> variables; // 变量列表

    public String generate(Map<String, Object> params) {
        String result = template;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            result = result.replace("${" + entry.getKey() + "}",
                String.valueOf(entry.getValue()));
        }
        return result;
    }
}
```

### 4.2 题目生成器

```java
public class ExerciseGenerator {
    private List<ExerciseTemplate> templates;

    public Exercise generateExercise(String subject, String topic) {
        ExerciseTemplate template = selectTemplate(subject, topic);
        Map<String, Object> params = generateParams(topic);

        Exercise exercise = new Exercise();
        exercise.setSubject(subject);
        exercise.setTopic(topic);
        exercise.setQuestion(template.generate(params));
        exercise.setAnswer(calculateAnswer(params));
        exercise.setExplanation(generateExplanation(params));

        return exercise;
    }
}
```

## 5. 学习分析模型

### 5.1 学习行为分析

```java
public class LearningBehaviorAnalyzer {
    public BehaviorAnalysis analyze(List<Progress> progressList) {
        BehaviorAnalysis analysis = new BehaviorAnalysis();

        // 学习频率
        int frequency = progressList.size();
        analysis.setStudyFrequency(frequency);

        // 学习时长
        long totalDuration = progressList.stream()
            .mapToLong(p -> Duration.between(p.getStartTime(), p.getUpdateTime()).toMinutes())
            .sum();
        analysis.setTotalStudyTime(totalDuration);

        // 平均准确率
        double avgAccuracy = progressList.stream()
            .mapToDouble(Progress::getAccuracy)
            .average()
            .orElse(0.0);
        analysis.setAverageAccuracy(avgAccuracy);

        return analysis;
    }
}
```

### 5.2 学习建议生成

```java
public class StudyRecommendationEngine {
    public List<String> generateRecommendations(Progress progress) {
        List<String> recommendations = new ArrayList<>();

        // 基于掌握程度
        if (progress.getMastery() < 60) {
            recommendations.add("建议加强基础练习");
            recommendations.add("可以从简单题目开始");
        } else if (progress.getMastery() < 80) {
            recommendations.add("基础不错，可以尝试中等难度");
            recommendations.add("多做应用题巩固知识");
        } else {
            recommendations.add("掌握得很好，可以挑战高难度题目");
            recommendations.add("尝试教别人或总结知识点");
        }

        // 基于薄弱环节
        for (String weakPoint : progress.getWeakPoints()) {
            recommendations.add("重点练习：" + weakPoint);
        }

        return recommendations;
    }
}
```

## 6. 数据流转

### 6.1 学习流程数据流

```
用户提问
  ↓
Agent理解意图
  ↓
调用相应工具
  ├─ queryKnowledge: 查询知识点
  ├─ generateExercise: 生成练习
  ├─ checkAnswer: 检查答案
  └─ recordProgress: 记录进度
  ↓
更新知识库
  ↓
生成回复
  ↓
返回给用户
```

### 6.2 进度跟踪数据流

```
用户完成练习
  ↓
调用checkAnswer
  ↓
验证答案
  ├─ 正确: increase mastery
  ├─ 错误: identify weak points
  └─ 更新统计: accuracy, count
  ↓
调用recordProgress
  ↓
保存进度数据
  ↓
生成反馈
  ↓
返回给用户
```

## 7. API数据模型

### 7.1 学习会话请求

```java
public class StudySessionRequest {
    @NotNull
    private String agentType;      // "study-partner"

    @NotNull
    @Size(min = 1, max = 1000)
    private String message;        // 用户消息

    private String sessionId;      // 会话ID（可选）

    private Map<String, Object> context; // 学习上下文
}
```

### 7.2 学习会话响应

```java
public class StudySessionResponse {
    private boolean success;       // 成功标志
    private String response;       // Agent回复
    private String sessionId;      // 会话ID
    private String timestamp;      // 时间戳

    // 学习特有字段
    private StudyMetadata metadata; // 学习元数据
}

public class StudyMetadata {
    private String intent;         // 学习意图
    private String subject;         // 学科
    private String level;           // 难度级别
    private List<String> toolsUsed; // 使用的工具
    private ProgressInfo progress;  // 进度信息
}
```

### 7.3 进度查询响应

```java
public class ProgressInfo {
    private String subject;         // 学科
    private String topic;           // 主题
    private int mastery;           // 掌握程度
    private int totalPracticed;   // 总练习次数
    private double averageAccuracy; // 平均准确率
    private List<String> weakPoints; // 薄弱环节
    private List<String> suggestions; // 学习建议
}
```

## 8. 数据验证

### 8.1 练习题验证

```java
public class ExerciseValidator {
    public static void validate(Exercise exercise) {
        // 题目内容验证
        if (exercise.getQuestion() == null ||
            exercise.getQuestion().trim().isEmpty()) {
            throw new IllegalArgumentException("题目内容不能为空");
        }

        // 答案验证
        if (exercise.getAnswer() == null ||
            exercise.getAnswer().trim().isEmpty()) {
            throw new IllegalArgumentException("参考答案不能为空");
        }

        // 难度验证
        if (exercise.getDifficulty() != null) {
            List<String> validDifficulties = Arrays.asList(
                "简单", "中等", "困难"
            );
            if (!validDifficulties.contains(exercise.getDifficulty())) {
                throw new IllegalArgumentException("难度级别不正确");
            }
        }
    }
}
```

### 8.2 进度数据验证

```java
public class ProgressValidator {
    public static void validate(Progress progress) {
        // 掌握程度验证
        if (progress.getMastery() < 0 || progress.getMastery() > 100) {
            throw new IllegalArgumentException("掌握程度必须在0-100之间");
        }

        // 准确率验证
        if (progress.getAccuracy() < 0 || progress.getAccuracy() > 1) {
            throw new IllegalArgumentException("准确率必须在0-1之间");
        }

        // 练习次数验证
        if (progress.getPracticeCount() < 0) {
            throw new IllegalArgumentException("练习次数不能为负数");
        }
    }
}
```

## 9. 参考资料

- [spec.md](./spec.md) - 功能规格
- [plan.md](./plan.md) - 实施计划
- [tasks.md](./tasks.md) - 任务拆解
- [README.md](./README.md) - 总体设计

---

**本文档详细描述了智能学习伴侣Agent的所有数据模型，是开发和维护的重要参考资料。**
