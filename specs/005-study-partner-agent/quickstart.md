# 智能学习伴侣Agent快速开始指南

## 文档信息
- **文档编号**: SDD-005-QUICKSTART
- **版本**: 1.0.0
- **创建日期**: 2026-03-19
- **状态**: 已完成

## 1. 概述

本指南将帮助您快速上手智能学习伴侣Agent，在10分钟内完成从配置到使用的全过程。

## 2. 前置条件

### 2.1 环境要求
- Java 17+
- Maven 3.8+
- DashScope API密钥

### 2.2 获取API密钥
访问[阿里云DashScope控制台](https://dashscope.console.aliyun.com/)创建API密钥

## 3. 快速配置

### 3.1 设置环境变量

```bash
export DASHSCOPE_API_KEY=your-api-key-here
```

### 3.2 配置文件

确保`application.yml`包含以下配置：

```yaml
agentscope:
  dashscope:
    api-key: ${DASHSCOPE_API_KEY}
    model: qwen-max

  memory:
    type: long-term
    max-messages: 150  # 学习对话可能较长
    storage-path: ./data/memory/study-partner
```

## 4. 启动应用

```bash
mvn spring-boot:run
```

## 5. 测试学习伴侣Agent

### 5.1 使用curl

```bash
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "能帮我解释一下什么是函数吗？"
  }'
```

**预期响应**:
```json
{
  "success": true,
  "response": "当然可以！函数是一种特殊的对应关系...",
  "sessionId": "study-session-001",
  "timestamp": "2026-03-19T10:30:00"
}
```

### 5.2 使用Postman

1. **创建请求**
   - 方法: POST
   - URL: http://localhost:8080/api/agents/chat
   - Headers: Content-Type: application/json

2. **设置Body**
   ```json
   {
     "agentType": "study-partner",
     "message": "能帮我解释一下什么是函数吗？"
   }
   ```

## 6. 常用对话示例

### 6.1 知识点讲解

**用户**: "能帮我解释一下二次函数吗？"

**Agent回复**:
```
当然可以！二次函数是数学中非常重要的概念。

二次函数的形式是：y = ax² + bx + c （a≠0）

让我用一个例子来说明：
假设 a=1, b=0, c=0，那么 y = x²

当 x=1 时，y=1
当 x=2 时，y=4
当 x=3 时，y=9

你会发现，x越大，y增长得越快，这就是二次函数的特点。

图像是抛物线形状：
- a>0时，开口向上，有最小值
- a<0时，开口向下，有最大值

你理解了吗？有什么地方不清楚可以问我。
```

### 6.2 练习题生成

**用户**: "给我出几道数学题"

**Agent回复**:
```
好的！我来为你生成几道练习题。

练习题1：
已知二次函数 y = x² - 2x + 1，求当 x=3 时 y 的值。

练习题2：
二次函数 y = 2x² + 4x - 1 的对称轴是什么？

练习题3：
二次函数 y = -x² + 4x - 3 的最大值是多少？

你可以先做做看，做完后我可以帮你检查答案。
```

### 6.3 答案检查

**用户**: "第一题的答案是4"

**Agent回复**:
```
完全正确！✓

解题过程：
y = x² - 2x + 1
当 x = 3 时：
y = 3² - 2×3 + 1
y = 9 - 6 + 1
y = 4

你的计算完全正确！要不要继续下一题？
```

### 6.4 学习建议

**用户**: "怎么学好数学？"

**Agent回复**:
```
学好数学需要好的方法和习惯，以下是我的建议：

基础打牢：
1. 理解基本概念，不要死记硬背
2. 掌握基本公式和定理
3. 多做基础练习

循序渐进：
1. 从简单题目开始
2. 逐步提高难度
3. 遇到困难及时请教

练习巩固：
1. 每天坚持练习
2. 错题要认真分析
3. 定期复习总结

思维培养：
1. 培养逻辑思维
2. 学会多角度思考
3. 提高解题能力

你现在主要学习哪个方面的数学呢？我可以给你更具体的建议。
```

## 7. API接口说明

### 7.1 对话接口

```http
POST /api/agents/chat
Content-Type: application/json

{
  "agentType": "study-partner",
  "message": "用户消息",
  "sessionId": "可选的会话ID"
}
```

### 7.2 查询历史

```http
GET /api/agents/study-partner/history?sessionId=study-001
```

### 7.3 查询进度

```http
GET /api/agents/study-partner/progress?sessionId=study-001
```

## 8. 会话管理

### 8.1 多轮对话

```bash
# 第一轮
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "能帮我解释一下二次函数吗？",
    "sessionId": "my-study-session"
  }'

# 第二轮（继续之前的对话）
curl -X POST http://localhost:8080/api/agents/chat \
  -H "Content-Type: application/json" \
  -d '{
    "agentType": "study-partner",
    "message": "明白了，能出几道题吗？",
    "sessionId": "my-study-session"
  }'
```

### 8.2 查看学习进度

```bash
curl http://localhost:8080/api/agents/study-partner/progress?sessionId=my-study-session
```

**响应**:
```json
{
  "success": true,
  "progress": {
    "subject": "数学",
    "topics": [
      {
        "topic": "二次函数",
        "mastery": 85,
        "practiceCount": 15,
        "averageAccuracy": 0.87
      }
    ],
    "totalStudyTime": 120,
    "suggestions": [
      "可以尝试更有挑战性的题目",
      "建议复习方程相关知识"
    ]
  }
}
```

## 9. 学习场景

### 9.1 数学学习

**初级**:
- 基础运算
- 简单方程
- 几何基础

**中级**:
- 函数概念
- 方程组
- 几何证明

**高级**:
- 微积分基础
- 概率统计
- 复杂函数

### 9.2 语文学习

**基础**:
- 字词学习
- 阅读理解
- 基础写作

**提高**:
- 文学鉴赏
- 写作技巧
- 古文阅读

### 9.3 英语学习

**入门**:
- 字母发音
- 基础词汇
- 简单句型

**进阶**:
- 语法知识
- 阅读训练
- 写作练习

## 10. 常见问题

### Q1: Agent解释不清楚怎么办？

**A**:
- 尝试换种方式提问
- 要求提供具体示例
- 拆分成多个小问题

### Q2: 练习题太难或太简单？

**A**:
- 告诉Agent你的水平
- 指定具体的难度级别
- 要求调整题目数量

### Q3: 如何查看学习进度？

**A**:
使用进度查询API或询问Agent："我的学习进度怎么样？"

### Q4: 可以学习其他科目吗？

**A**:
当前支持数学、语文、英语，可以扩展更多科目。

## 11. 进阶使用

### 11.1 个性化学习

**制定学习计划**:
```
用户: "我想在一个月内提高数学成绩"

Agent回复：
"好的！我可以帮你制定学习计划。

根据你的情况，我建议：
第一周：复习基础知识
第二周：重点突破函数
第三周：加强练习
第四周：综合应用

每天学习1-2小时，从基础到逐步提高。

从今天开始，我们先学习哪个主题呢？"
```

### 11.2 错题本功能

**记录错题**:
```
用户: "这题我错了"

Agent回复：
"没关系，错题是学习的好机会！

让我帮你记录下来：
题目：y=x²-2x+1在x=3时的值
你的答案：2
正确答案：4
错误原因：计算错误

这类题目要多练习，我再出几道类似的题目给你练习，好吗？"
```

### 11.3 学习报告

**生成报告**:
```
用户: "我的学习情况怎么样？"

Agent回复：
"让我帮你分析一下这段时间的学习情况：

数学学习报告：
━━━━━━━━━━━━━━━━━━
学习时长：10小时
完成练习：50道
平均准确率：85%

各主题掌握情况：
- 二次函数：85% ✓
- 函数概念：90% ✓
- 方程求解：75% ↗

薄弱环节：
1. 方程求解需要加强
2. 计算准确性有待提高

建议：
1. 多练习方程题目
2. 提高计算速度和准确性
3. 定期复习已学内容

继续加油！你的进步很大！"
```

## 12. 下一步

### 12.1 深入学习
- 阅读[README.md](./README.md) - 学习伴侣设计
- 阅读[data-model.md](./data-model.md) - 数据模型
- 阅读[spec.md](./spec.md) - 功能规格

### 12.2 实践项目
1. 扩展知识库内容
2. 添加更多练习题型
3. 实现学习分析功能
4. 集成更多学习资源

### 12.3 优化建议
1. 优化启发式教学
2. 增强互动性
3. 个性化推荐
4. 学习效果评估

## 13. 参考资料

- [项目README](../../README.md) - 项目总体说明
- [CLAUDE.md](../../CLAUDE.md) - Claude Code使用指南
- [001-react-framework](../001-react-framework/) - ReAct框架文档

---

**恭喜！您已经掌握了智能学习伴侣Agent的基础使用，现在可以开始您的学习之旅了！**
