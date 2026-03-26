# 智能学习伴侣Agent技术实施计划

## 文档信息
- **文档编号**: SDD-005-PLAN
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 技术架构

### 1.1 整体架构

```
┌─────────────────────────────────────────────────────┐
│         StudyPartnerAgent                          │
│  ┌───────────────────────────────────────────────┐  │
│  │  继承自BaseAgent                               │  │
│  │  - name: "StudyPartnerAgent"                   │  │
│  │  - systemPrompt: 学习伴侣系统提示词            │  │
│  │  - llmModel: DashScope模型                     │  │
│  │  - memory: LongTermMemory                      │  │
│  └───────────────────────────────────────────────┘  │
│                      │                              │
│         registerTool()                            │
│                      │                              │
│         ┌─────────────┴──────────┐               │
│         │                       │               │
│    ┌────▼────┐  ┌──────────┐   ┌────▼──────┐    │
│    │TimeTool │  │Calculator│   │ StudyTool │    │
│    │         │  │Tool      │   │           │    │
│    └─────────┘  └──────────┘   └───────────┘    │
└─────────────────────────────────────────────────────┘
```

### 1.2 技术栈

**核心框架**:
- AgentScope 1.0.9
- Spring Boot 3.2.0
- Java 17

**LLM服务**:
- DashScope qwen-max
- 支持工具调用
- 适合教育场景

**知识存储**:
- 内置知识库
- JSON文件持久化
- 支持扩展

## 2. 实施步骤

### 2.1 Phase 1: Agent基础实现（已完成）

#### 任务1.1: 创建Agent类
```java
@Component
public class StudyPartnerAgent extends BaseAgent {

    public StudyPartnerAgent(
        LLMModel llmModel,
        Memory memory
    ) {
        super(
            "StudyPartnerAgent",
            loadSystemPrompt(),
            llmModel,
            memory
        );

        // 注册工具
        registerTool(new TimeTool());
        registerTool(new CalculatorTool());
        registerTool(new StudyTool());
    }
}
```

#### 任务1.2: 加载系统提示词
```java
private String loadSystemPrompt() {
    try {
        Resource resource = new ClassPathResource(
            "prompts/study-partner-prompt.md"
        );
        return new String(resource.getInputStream().readAllBytes());
    } catch (IOException e) {
        return getDefaultPrompt();
    }
}
```

**验收标准**:
- ✅ Agent类正确继承BaseAgent
- ✅ 系统提示词加载成功
- ✅ 工具注册完成

### 2.2 Phase 2: 学习工具实现（已完成）

#### 任务2.1: 创建知识库
```java
public class StudyTool {
    private final Map<String, String> knowledgeBase = new HashMap<>();

    public StudyTool() {
        initKnowledgeBase();
    }

    private void initKnowledgeBase() {
        // 数学知识
        knowledgeBase.put("二次函数",
            "二次函数是形如y=ax²+bx+c的函数...");

        // 语文知识
        knowledgeBase.put("古诗词",
            "唐诗宋词是中国文学的瑰宝...");

        // 英语知识
        knowledgeBase.put("时态",
            "英语动词有三种时态...");
    }
}
```

#### 任务2.2: 实现学习工具
```java
@AgentTool(name = "query_knowledge")
public String queryKnowledge(String topic) {
    String knowledge = knowledgeBase.get(topic);
    if (knowledge == null) {
        return "抱歉，暂时没有关于\"" + topic + "\"的知识点。";
    }
    return knowledge;
}

@AgentTool(name = "get_study_suggestion")
public String getStudySuggestion(String subject, String level) {
    return String.format(
        "%s%s的学习建议：\n" +
        "1. 掌握基础概念\n" +
        "2. 多做练习题\n" +
        "3. 及时复习总结",
        subject, level
    );
}
```

**验收标准**:
- ✅ 所有学习工具实现
- ✅ 知识库内容合理
- ✅ 工具注解正确

### 2.3 Phase 3: 系统提示词优化（已完成）

#### 任务3.1: 设计教学理念
```markdown
教学原则：
1. 因材施教：根据学生水平调整教学
2. 循序渐进：从简单到复杂
3. 启发思考：不直接给答案
4. 及时反馈：肯定进步，指出不足
```

#### 任务3.2: 定义互动策略
```markdown
鼓励策略：
- 肯定学生的努力
- 表扬正确的回答
- 鼓励继续思考
- 建立学习信心

引导策略：
- 提供思考线索
- 分步分解问题
- 连接已有知识
- 引导自主发现
```

**验收标准**:
- ✅ 教学理念清晰
- ✅ 互动策略明确
- ✅ 角色定义准确

### 2.4 Phase 4: 测试和文档（已完成）

#### 任务4.1: 单元测试
```java
@SpringBootTest
class StudyPartnerAgentTest {

    @Autowired
    private StudyPartnerAgent agent;

    @Test
    void testKnowledgeQuery() {
        String response = agent.chat("什么是二次函数？");
        assertNotNull(response);
        assertTrue(response.contains("二次函数"));
    }

    @Test
    void testExerciseGeneration() {
        String response = agent.chat("出几道数学题");
        assertNotNull(response);
        assertTrue(response.contains("练习题"));
    }
}
```

**验收标准**:
- ✅ 所有测试通过
- ✅ 测试覆盖率≥80%
- ✅ 文档完整

## 3. 教学策略

### 3.1 启发式教学

**提问引导**:
```markdown
当学生提问时，不要直接给出答案，而是：

1. 提出引导性问题
2. 提供思考线索
3. 分解复杂问题
4. 鼓励学生探索

示例：
学生："2+2等于几？"
不好回答："等于4"
好回答："让我们一起来数一数：你有2个苹果，又拿来了2个苹果，现在一共有几个苹果呢？"
```

### 3.2 分层教学

**难度分级**:
- **初级**: 基础概念，简单示例
- **中级**: 概念联系，综合应用
- **高级**: 深入理解，灵活运用

**实现**:
```java
@AgentTool(name = "get_study_suggestion")
public String getStudySuggestion(String subject, String level) {
    switch (level.toLowerCase()) {
        case "初级":
            return getBeginnerSuggestion(subject);
        case "中级":
            return getIntermediateSuggestion(subject);
        case "高级":
            return getAdvancedSuggestion(subject);
        default:
            return getGeneralSuggestion(subject);
    }
}
```

### 3.3 鼓励机制

**表扬策略**:
```markdown
当学生回答正确时：
1. 明确肯定："完全正确！"
2. 说明原因："你的思路很清晰"
3. 鼓励继续："要不要挑战下一题？"

当学生回答错误时：
1. 委婉指出："思路有点偏差"
2. 引导思考："让我们换个角度"
3. 鼓励尝试："再试一次，你可以的"
```

## 4. 知识库设计

### 4.1 数学知识库

**二次函数**:
```java
knowledgeBase.put("二次函数",
    "二次函数是形如y=ax²+bx+c（a≠0）的函数。\n\n" +
    "主要特点：\n" +
    "1. 图像是抛物线\n" +
    "2. a>0开口向上，a<0开口向下\n" +
    "3. 对称轴是直线x=-b/2a\n" +
    "4. 顶点坐标为(-b/2a, (4ac-b²)/4a)\n\n" +
    "示例：y=x²-2x+1 = (x-1)²，顶点在(1,0)"
);
```

**函数概念**:
```java
knowledgeBase.put("函数",
    "函数是一种特殊的对应关系。\n\n" +
    "定义：设A、B是两个非空数集，如果按照某种对应法则f，" +
    "对于A中的每一个元素x，在B中都有唯一确定的元素y与之对应，" +
    "则称f为A到B的函数。\n\n" +
    "记作：y=f(x)\n\n" +
    "三要素：定义域、值域、对应法则"
);
```

### 4.2 语文知识库

**古诗词**:
```java
knowledgeBase.put("古诗词",
    "唐诗宋词是中国文学的瑰宝。\n\n" +
    "唐诗特点：\n" +
    "1. 格律严谨\n" +
    "2. 对仗工整\n" +
    "3. 音韵和谐\n\n" +
    "代表诗人：\n" +
    "- 李白：诗仙，代表作《静夜思》\n" +
    "- 杜甫：诗圣，代表作《春望》\n" +
    "- 白居易：诗魔，代表作《琵琶行》"
);
```

### 4.3 英语知识库

**时态**:
```java
knowledgeBase.put("时态",
    "英语动词有三种基本时态：\n\n" +
    "1. 一般现在时：\n" +
    "   - 表示经常性动作\n" +
    "   - 客观真理\n" +
    "   - 结构：主语+动词原形/三单形式\n\n" +
    "2. 一般过去时：\n" +
    "   - 表示过去发生的动作\n" +
    "   - 结构：主语+动词过去式\n\n" +
    "3. 一般将来时：\n" +
    "   - 表示将来发生的动作\n" +
    "   - 结构：主语+will+动词原形"
);
```

## 5. 练习题设计

### 5.1 题目生成

**数学题生成**:
```java
@AgentTool(name = "generate_exercise")
public String generateExercise(String subject, String topic, Integer count) {
    StringBuilder exercises = new StringBuilder();
    exercises.append("为您生成").append(count).append("道").append(topic)
        .append("练习题：\n\n");

    for (int i = 1; i <= count; i++) {
        exercises.append("练习题").append(i).append("：\n");

        switch (topic) {
            case "二次函数":
                exercises.append(generateQuadraticExercise(i));
                break;
            case "函数":
                exercises.append(generateFunctionExercise(i));
                break;
            default:
                exercises.append(generateGenericExercise(i));
        }

        exercises.append("\n");
    }

    return exercises.toString();
}
```

**题目模板**:
```java
private String generateQuadraticExercise(int index) {
    switch (index) {
        case 1:
            return "已知二次函数y=x²-2x+1，求当x=3时y的值。";
        case 2:
            return "二次函数y=2x²+4x-1的对称轴是什么？";
        case 3:
            return "二次函数y=-x²+4x-3的最大值是多少？";
        default:
            return "自定义题目...";
    }
}
```

### 5.2 答案检查

**答案验证**:
```java
@AgentTool(name = "check_answer")
public String checkAnswer(String question, String answer) {
    // 简单答案验证
    if (question.contains("2+2") && answer.contains("4")) {
        return "完全正确！✓\n\n" +
               "解题过程：\n" +
               "2 + 2 = 4\n\n" +
               "你的计算完全正确！要不要继续下一题？";
    }

    if (question.contains("x²-2x+1") && answer.contains("3") &&
        question.contains("x=3")) {
        return "完全正确！✓\n\n" +
               "解题过程：\n" +
               "y = x² - 2x + 1\n" +
               "当 x = 3 时：\n" +
               "y = 3² - 2×3 + 1\n" +
               "y = 9 - 6 + 1\n" +
               "y = 4\n\n" +
               "你的计算完全正确！";
    }

    return "答案不太对，让我们再检查一下。";
}
```

## 6. 进度跟踪

### 6.1 进度记录

```java
private final Map<String, Progress> progressDatabase = new HashMap<>();

@AgentTool(name = "record_progress")
public String recordProgress(String sessionId, String subject,
                            String topic, Integer mastery) {
    Progress progress = new Progress();
    progress.setSessionId(sessionId);
    progress.setSubject(subject);
    progress.setTopic(topic);
    progress.setMastery(mastery);
    progress.setUpdateTime(LocalDateTime.now());

    progressDatabase.put(sessionId + ":" + topic, progress);

    return String.format(
        "学习进度已记录：\n" +
        "学科：%s\n" +
        "主题：%s\n" +
        "掌握程度：%d%%\n" +
        "记录时间：%s",
        subject, topic, mastery,
        progress.getUpdateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    );
}
```

### 6.2 学习报告

```java
public String generateStudyReport(String sessionId) {
    List<Progress> progressList = progressDatabase.values().stream()
        .filter(p -> p.getSessionId().equals(sessionId))
        .collect(Collectors.toList());

    StringBuilder report = new StringBuilder();
    report.append("学习进度报告\n");
    report.append("══════════════\n\n");

    Map<String, List<Progress>> bySubject = progressList.stream()
        .collect(Collectors.groupingBy(Progress::getSubject));

    for (Map.Entry<String, List<Progress>> entry : bySubject.entrySet()) {
        report.append(entry.getKey()).append("：\n");
        for (Progress p : entry.getValue()) {
            report.append("  - ").append(p.getTopic())
                .append("：").append(p.getMastery()).append("%\n");
        }
        report.append("\n");
    }

    return report.toString();
}
```

## 7. 时间计划

| 阶段 | 任务 | 计划时间 | 实际时间 | 状态 |
|------|------|----------|----------|------|
| Phase 1 | Agent基础实现 | 0.5天 | 0.5天 | ✅ |
| Phase 2 | 学习工具实现 | 1天 | 1天 | ✅ |
| Phase 3 | 系统提示词优化 | 0.5天 | 0.5天 | ✅ |
| Phase 4 | 测试和文档 | 1天 | 1天 | ✅ |

**总计**: 3天（实际完成）

## 8. 参考资料

- [spec.md](./spec.md) - 功能规格
- [README.md](./README.md) - 总体设计
- [study-partner-prompt.md](../../src/main/resources/prompts/study-partner-prompt.md) - 系统提示词

---

**本实施计划指导智能学习伴侣Agent的技术实现，确保所有开发活动有序进行。**
