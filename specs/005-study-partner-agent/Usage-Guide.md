# 学习伴侣Agent使用指南

## 1. 快速开始

### 1.1 启动服务

```bash
# 设置API密钥
export DASHSCOPE_API_KEY=your-api-key

# 启动服务
mvn spring-boot:run
```

### 1.2 基本使用

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "你好，我想学数学",
    "sessionId": "study-001"
  }'
```

## 2. 功能详解

### 2.1 知识讲解

#### 查询知识点

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "什么是机器学习？",
    "sessionId": "study-001"
  }'
```

**预期回复**：
```
很高兴你问这个问题！机器学习是人工智能的一个分支。

让我用一个简单的类比来解释：

想象你在教一个小孩子认识猫🐱：
- 传统编程：你需要明确告诉孩子"猫有尖耳朵、圆脸、胡须..."
- 机器学习：你给孩子看很多猫的照片，孩子自己总结出猫的特征

机器学习就是让计算机通过大量数据自动学习和改进，而不需要明确编程。

主要类型：
1. 监督学习：像有老师辅导，给数据和答案
2. 无监督学习：像自学，从数据中找规律
3. 强化学习：像训练宠物，做对了给奖励

你想要深入了解哪个方面呢？
```

#### 深入讲解

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "详细讲讲监督学习",
    "sessionId": "study-001"
  }'
```

### 2.2 学习建议

#### 获取学习建议

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "我想学Python编程，从哪里开始？",
    "sessionId": "study-002"
  }'
```

**预期回复**：
```
Python是一门很棒的编程语言！让我为你制定学习计划。

【Python学习建议 - 初级】

第一阶段（1-2周）- 基础语法
1. 掌握基本运算法则和运算顺序
2. 理解变量和数据类型
3. 熟练使用条件语句和循环
4. 学习函数定义

第二阶段（2-3周）- 进阶概念
1. 深入学习列表、字典等数据结构
2. 掌握文件操作和异常处理
3. 学习面向对象编程基础
4. 了解模块和包

第三阶段（持续）- 实战项目
1. 小项目爬虫
2. 数据分析
3. Web开发

我可以：
1. 为你生成具体的学习计划
2. 讲解你不理解的概念
3. 提供练习题检查学习效果
4. 记录你的学习进度

想要我先给你讲解某个Python概念吗？
```

### 2.3 练习和测试

#### 生成练习题

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "给我出5道数学题",
    "sessionId": "study-003"
  }'
```

**预期回复**：
```
好的！我来为你生成5道数学练习题。

【数学练习题 - 综合】

1. 解方程：x² - 5x + 6 = 0
   A. x=2, x=3
   B. x=1, x=6
   C. x=2, x=-3
   D. x=-2, x=-3

2. 计算：(2+3)×4
   A. 15
   B. 20
   C. 25
   D. 30

3. 求平方根：√16
   A. 2
   B. 4
   C. 8
   D. 16

4. 计算：2³ + 3²
   A. 12
   B. 15
   C. 17
   D. 20

5. 解不等式：2x - 3 > 7
   A. x > 3
   B. x > 5
   C. x > 7
   D. x > 10

请先尝试解答，然后让我帮您检查答案。
```

#### 检查答案

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "我选A，x=2和x=3",
    "sessionId": "study-003"
  }'
```

**预期回复**：
```
【答案检查】
✅ 你的答案正确！

解题思路：
1. 将方程因式分解：(x-2)(x-3)=0
2. 得到x-2=0或x-3=0
3. 解得x=2或x=3

你掌握得很好！我们继续下一题吧。
```

### 2.4 学习进度跟踪

#### 记录学习进度

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "这题我会了",
    "sessionId": "study-004"
  }'
```

**预期回复**：
```
太棒了！让我记录一下你的学习进度。

已记录学习进度：
学科: 数学
主题: 一元二次方程
掌握程度: 5/5

你完全掌握了这个知识点！继续保持！

接下来我们可以：
1. 学习更难的知识点
2. 练习更多题目
3. 复习之前学过的内容

你想做什么呢？
```

#### 查看学习报告

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "生成我的学习报告",
    "sessionId": "study-004"
  }'
```

## 3. 学习场景示例

### 3.1 数学学习

```bash
# 第1步：了解概念
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"什么是函数？","sessionId":"math-001"}'

# 第2步：学习应用
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"给我讲讲函数的应用","sessionId":"math-001"}'

# 第3步：练习巩固
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"出几道函数的题","sessionId":"math-001"}'

# 第4步：检查理解
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"我选A","sessionId":"math-001"}'
```

### 3.2 编程学习

```bash
# 第1步：选择语言
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"我想学Java","sessionId":"code-001"}'

# 第2步：学习基础
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"讲解Java的基本语法","sessionId":"code-001"}'

# 第3步：实践练习
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"给我一个练习题","sessionId":"code-001"}'

# 第4步：代码调试
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"我的代码有错误","sessionId":"code-001"}'
```

### 3.3 语言学习

```bash
# 第1步：开始学习
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"我想学英语","sessionId":"english-001"}'

# 第2步：词汇学习
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"教我一些常用词汇","sessionId":"english-001"}'

# 第3步：对话练习
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"用英语和我对话","sessionId":"english-001"}'

# 第4步：语法学习
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{"agentType":"study-partner","message":"讲解现在完成时","sessionId":"english-001"}'
```

## 4. 高级用法

### 4.1 自定义学习计划

```java
/**
 * 自定义学习计划工具
 */
public class LearningPlanTool {

    @AgentTool(name = "create_learning_plan")
    public String createLearningPlan(
        String subject,
        String currentLevel,
        String goal,
        int weeks
    ) {
        StringBuilder plan = new StringBuilder();
        plan.append(String.format("【%s学习计划】\n\n", subject));
        plan.append(String.format("当前水平: %s\n", currentLevel));
        plan.append(String.format("学习目标: %s\n", goal));
        plan.append(String.format("学习周期: %d周\n\n", weeks));

        // 生成周计划
        for (int week = 1; week <= weeks; week++) {
            plan.append(String.format("第%d周:\n", week));
            plan.append(generateWeeklyPlan(subject, week, weeks));
            plan.append("\n");
        }

        return plan.toString();
    }

    private String generateWeeklyPlan(String subject, int week, int totalWeeks) {
        // 根据学科和进度生成周计划
        return switch (subject) {
            case "数学" -> generateMathPlan(week, totalWeeks);
            case "编程" -> generateCodingPlan(week, totalWeeks);
            case "英语" -> generateEnglishPlan(week, totalWeeks);
            default -> "学习相关知识点，完成练习题";
        };
    }
}
```

### 4.2 学习风格适应

```java
/**
 * 学习风格分析工具
 */
public class LearningStyleTool {

    @AgentTool(name = "analyze_learning_style")
    public String analyzeLearningStyle(String sessionId) {
        // 分析用户的学习偏好
        List<Msg> history = getHistory(sessionId);

        boolean prefersVisual = checkVisualPreference(history);
        boolean prefersAuditory = checkAuditoryPreference(history);
        boolean prefersKinesthetic = checkKinestheticPreference(history);

        StringBuilder result = new StringBuilder();
        result.append("【学习风格分析】\n\n");

        if (prefersVisual) {
            result.append("你似乎偏好视觉学习。\n");
            result.append("建议：多看图表、视频、图示等视觉材料。\n\n");
        } else if (prefersAuditory) {
            result.append("你似乎偏好听觉学习。\n");
            result.append("建议：多听讲解、参加讨论、使用语音材料。\n\n");
        } else if (prefersKinesthetic) {
            result.append("你似乎偏好动手学习。\n");
            result.append("建议：多做练习、进行实验、参与项目。\n\n");
        } else {
            result.append("你的学习风格比较平衡。\n");
            result.append("建议：尝试多种学习方式，找到最适合的。\n\n");
        }

        return result.toString();
    }
}
```

### 4.3 智能推荐

```java
/**
 * 智能学习推荐工具
 */
public class SmartRecommendationTool {

    @AgentTool(name = "recommend_next_step")
    public String recommendNextStep(String sessionId, String subject) {
        // 获取学习进度
        LearningProgress progress = getProgress(sessionId, subject);

        // 分析薄弱环节
        List<String> weakTopics = analyzeWeakTopics(progress);

        // 推荐下一步
        if (weakTopics.isEmpty()) {
            return "你掌握得很好！建议学习更高级的内容。";
        } else {
            return String.format(
                "建议重点复习以下薄弱环节：%s",
                String.join("、", weakTopics)
            );
        }
    }

    @AgentTool(name = "recommend_resources")
    public String recommendResources(String subject, String topic) {
        StringBuilder resources = new StringBuilder();
        resources.append(String.format("【%s - %s 学习资源推荐】\n\n", subject, topic));

        resources.append("📚 推荐书籍：\n");
        resources.append(getBookRecommendations(subject, topic)).append("\n\n");

        resources.append("🎥 推荐视频：\n");
        resources.append(getVideoRecommendations(subject, topic)).append("\n\n");

        resources.append("📝 推荐练习：\n");
        resources.append(getExerciseRecommendations(subject, topic)).append("\n\n");

        resources.append("🌐 在线资源：\n");
        resources.append(getOnlineResources(subject, topic));

        return resources.toString();
    }
}
```

## 5. 学习效果评估

### 5.1 知识点掌握评估

```java
/**
 * 知识点评估工具
 */
public class KnowledgeAssessmentTool {

    @AgentTool(name = "assess_knowledge")
    public String assessKnowledge(String sessionId, String topic) {
        // 获取学习历史
        List<Msg> history = getHistory(sessionId);

        // 分析相关对话
        List<Msg> topicMessages = filterByTopic(history, topic);

        // 计算掌握程度
        int mastery = calculateMastery(topicMessages);

        // 生成评估报告
        StringBuilder report = new StringBuilder();
        report.append(String.format("【%s 掌握情况评估】\n\n", topic));
        report.append(String.format("掌握程度: %d/5\n", mastery));
        report.append(String.format("相关对话: %d次\n\n", topicMessages.size()));

        // 提供改进建议
        if (mastery < 3) {
            report.append("建议：需要加强练习，建议重新学习基础知识。\n");
        } else if (mastery < 5) {
            report.append("建议：掌握得不错，可以尝试更多练习题。\n");
        } else {
            report.append("建议：完全掌握，可以学习更高级的内容。\n");
        }

        return report.toString();
    }
}
```

### 5.2 学习进度报告

```java
/**
 * 学习进度报告工具
 */
public class ProgressReportTool {

    @AgentTool(name = "generate_progress_report")
    public String generateProgressReport(String sessionId) {
        // 获取所有学习记录
        Map<String, LearningProgress> allProgress = getAllProgress(sessionId);

        StringBuilder report = new StringBuilder();
        report.append("【学习进度报告】\n\n");
        report.append(String.format("报告生成时间: %s\n\n",
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));

        // 按学科统计
        Map<String, List<LearningProgress>> bySubject = groupBySubject(allProgress);

        for (Map.Entry<String, List<LearningProgress>> entry : bySubject.entrySet()) {
            String subject = entry.getKey();
            List<LearningProgress> progresses = entry.getValue();

            report.append(String.format("## %s\n", subject));
            report.append(generateSubjectReport(subject, progresses)).append("\n\n");
        }

        // 总体评价
        report.append("## 总体评价\n");
        report.append(generateOverallEvaluation(allProgress));

        return report.toString();
    }
}
```

## 6. 配置优化

### 6.1 启用长期记忆

```yaml
# application.yml
agent:
  memory:
    storage-path: ./data/memory  # 确保启用持久化
```

### 6.2 自定义知识库

```java
/**
 * 自定义知识库
 */
public class CustomKnowledgeBase {

    private final Map<String, String> knowledge = new HashMap<>();

    public CustomKnowledgeBase() {
        // 添加自定义知识
        knowledge.put("公司的产品", "公司主要生产...");
        knowledge.put("公司的历史", "公司成立于...");
    }

    @AgentTool(name = "query_custom_knowledge")
    public String queryCustomKnowledge(String topic) {
        return knowledge.getOrDefault(topic, "知识库中没有找到相关内容");
    }

    @AgentTool(name = "add_knowledge")
    public String addKnowledge(String topic, String content) {
        knowledge.put(topic, content);
        return "知识已添加";
    }
}
```

### 6.3 调整教学风格

创建自定义提示词 `custom-study-prompt.md`:

```markdown
# 个性化学习伴侣

## 教学风格
- 互动式：多提问，引导思考
- 鼓励式：多用鼓励，避免批评
- 实践式：理论结合实践
- 趣味式：使用有趣例子

## 教学原则
1. 循序渐进：从简单到复杂
2. 因材施教：根据学生水平调整
3. 启发思考：不只是灌输知识
4. 及时反馈：快速回应问题
```

## 7. 最佳实践

### 7.1 学习路径设计

```java
/**
 * 学习路径设计器
 */
public class LearningPathDesigner {

    @AgentTool(name = "design_learning_path")
    public String designLearningPath(
        String subject,
        String currentLevel,
        String goal
    ) {
        // 根据当前水平和目标设计路径
        List<LearningStage> stages = createStages(currentLevel, goal);

        StringBuilder path = new StringBuilder();
        path.append(String.format("【%s学习路径】\n\n", subject));

        int stageNum = 1;
        for (LearningStage stage : stages) {
            path.append(String.format("阶段%d: %s\n", stageNum++, stage.getName()));
            path.append(String.format("  - 目标: %s\n", stage.getObjective()));
            path.append(String.format("  - 内容: %s\n", stage.getContent()));
            path.append(String.format("  - 时长: %s\n", stage.getDuration()));
            path.append(String.format("  - 练习: %s\n\n", stage.getExercises()));
        }

        return path.toString();
    }
}
```

### 7.2 个性化推荐

```java
/**
 * 个性化推荐引擎
 */
public class PersonalizedRecommendationEngine {

    @AgentTool(name = "personalized_recommend")
    public String personalizedRecommendation(String sessionId) {
        // 分析学习历史
        LearningProfile profile = buildProfile(sessionId);

        // 生成推荐
        List<Recommendation> recommendations = generateRecommendations(profile);

        StringBuilder result = new StringBuilder();
        result.append("【个性化学习推荐】\n\n");

        for (Recommendation rec : recommendations) {
            result.append(String.format("1. %s\n", rec.getTitle()));
            result.append(String.format("   原因: %s\n", rec.getReason()));
            result.append(String.format("   难度: %s\n\n", rec.getDifficulty()));
        }

        return result.toString();
    }
}
```

### 7.3 学习激励

```java
/**
 * 学习激励工具
 */
public class MotivationTool {

    @AgentTool(name = "send_encouragement")
    public String sendEncouragement(String sessionId, String context) {
        // 获取学习进度
        LearningProgress progress = getProgress(sessionId);

        // 生成鼓励语
        String encouragement = generateEncouragement(progress, context);

        // 添加成就
        if (progress.getMastery() >= 5) {
            encouragement += "\n\n🎉 恭喜你完全掌握这个知识点！";
        }

        return encouragement;
    }

    private String generateEncouragement(LearningProgress progress, String context) {
        return switch (context) {
            case "correct_answer" -> "太棒了！你的答案完全正确！继续保持！";
            case "wrong_answer" -> "没关系，错误是学习的一部分。让我们再试一次！";
            case "completion" -> "恭喜你完成了这个阶段！准备迎接新的挑战吧！";
            default -> "你做得很好！继续努力！";
        };
    }
}
```

## 8. 扩展功能

### 8.1 学习小组

```java
/**
 * 学习小组功能
 */
public class StudyGroupTool {

    private final Map<String, StudyGroup> groups = new ConcurrentHashMap<>();

    @AgentTool(name = "create_study_group")
    public String createStudyGroup(
        String groupName,
        String subject,
        String creatorId
    ) {
        StudyGroup group = new StudyGroup(groupName, subject, creatorId);
        groups.put(groupName, group);

        return String.format(
            "学习小组「%s」已创建！\n" +
            "学科: %s\n" +
            "邀请码: %s",
            groupName, subject, group.getInviteCode()
        );
    }

    @AgentTool(name = "join_study_group")
    public String joinStudyGroup(String groupName, String inviteCode) {
        StudyGroup group = groups.get(groupName);
        if (group != null && group.getInviteCode().equals(inviteCode)) {
            return "成功加入学习小组！";
        }
        return "邀请码错误或小组不存在";
    }
}
```

### 8.2 学习游戏化

```java
/**
 * 学习游戏化工具
 */
public class GamificationTool {

    @AgentTool(name = "get_achievement")
    public String getAchievement(String sessionId) {
        LearningProgress progress = getProgress(sessionId);

        List<Achievement> achievements = new ArrayList<>();

        // 根据进度解锁成就
        if (progress.getTotalTopics() >= 10) {
            achievements.add(new Achievement("学习达人", "学习了10个知识点"));
        }

        if (progress.getPerfectScores() >= 5) {
            achievements.add(new Achievement("满分王者", "获得5次满分"));
        }

        if (progress.getConsecutiveDays() >= 7) {
            achievements.add(new Achievement("坚持不懈", "连续学习7天"));
        }

        StringBuilder result = new StringBuilder();
        result.append("【我的成就】\n\n");

        if (achievements.isEmpty()) {
            result.append("还没有获得成就，继续努力！");
        } else {
            for (Achievement achievement : achievements) {
                result.append(String.format("🏆 %s: %s\n",
                    achievement.getName(), achievement.getDescription()));
            }
        }

        return result.toString();
    }
}
```

## 9. 常见问题

### Q1: 如何开始学习？

**A**: 直接告诉Agent你想学什么，比如：
```
"我想学数学"
"我想学Python"
"我想学英语"
```

### Q2: 如何获得练习题？

**A**: 直接请求：
```
"给我出几道题"
"给我出5道数学题"
"出一些关于函数的练习题"
```

### Q3: 学习进度会保存吗？

**A**: 是的，学习伴侣Agent使用长期记忆，会自动保存你的学习进度。下次使用相同sessionId时可以继续学习。

### Q4: 如何调整学习难度？

**A**: 直接告诉Agent：
```
"太难了，简单一点"
"太简单了，难点"
"我的水平是初级"
```

### Q5: 可以同时学多个科目吗？

**A**: 可以，使用不同的sessionId：
```
 sessionId="math-001"   // 数学
 sessionId="english-001" // 英语
 sessionId="code-001"    // 编程
```

## 10. 总结

学习伴侣Agent提供：
1. ✅ 个性化学习体验
2. ✅ 知识讲解和练习
3. ✅ 进度跟踪和反馈
4. ✅ 智能推荐和评估
5. ✅ 长期记忆和会话恢复

通过本指南，您可以：
- 快速开始学习
- 理解各种功能
- 优化学习效果
- 扩展学习功能

开始您的智能学习之旅吧！🚀
