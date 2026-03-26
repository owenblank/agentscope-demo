#!/bin/bash

# AgentScope Demo 测试执行脚本
# 用于运行完整的测试套件并生成报告

set -e

echo "======================================"
echo "AgentScope Demo 测试执行脚本"
echo "======================================"
echo ""

# 颜色定义
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# 检查Maven是否安装
if ! command -v mvn &> /dev/null; then
    echo -e "${RED}错误: Maven未安装，请先安装Maven${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Maven已安装${NC}"
echo ""

# 清理之前的构建
echo "1. 清理之前的构建..."
mvn clean -q
echo -e "${GREEN}✓ 清理完成${NC}"
echo ""

# 编译项目
echo "2. 编译项目..."
if mvn compile -q; then
    echo -e "${GREEN}✓ 编译成功${NC}"
else
    echo -e "${RED}✗ 编译失败${NC}"
    exit 1
fi
echo ""

# 运行单元测试
echo "3. 运行单元测试..."
if mvn test; then
    echo -e "${GREEN}✓ 单元测试通过${NC}"
else
    echo -e "${RED}✗ 单元测试失败${NC}"
    exit 1
fi
echo ""

# 生成Surefire报告
echo "4. 生成测试报告..."
mvn surefire-report:report -q
echo -e "${GREEN}✓ 测试报告已生成: target/site/surefire-report.html${NC}"
echo ""

# 生成JaCoCo覆盖率报告
echo "5. 生成覆盖率报告..."
mvn jacoco:report -q
echo -e "${GREEN}✓ 覆盖率报告已生成: target/site/jacoco/index.html${NC}"
echo ""

# 显示测试摘要
echo "======================================"
echo "测试摘要"
echo "======================================"

# 统计测试数量
if [ -f "target/surefire-reports/TEST-*.xml" ]; then
    TEST_COUNT=$(grep -h "tests=" target/surefire-reports/TEST-*.xml | sed 's/.*tests="\([0-9]*\)".*/\1/' | awk '{s+=$1} END {print s}')
    FAILURE_COUNT=$(grep -h "failures=" target/surefire-reports/TEST-*.xml | sed 's/.*failures="\([0-9]*\)".*/\1/' | awk '{s+=$1} END {print s}')
    ERROR_COUNT=$(grep -h "errors=" target/surefire-reports/TEST-*.xml | sed 's/.*errors="\([0-9]*\)".*/\1/' | awk '{s+=$1} END {print s}')

    echo "总测试数: $TEST_COUNT"
    echo "失败数: $FAILURE_COUNT"
    echo "错误数: $ERROR_COUNT"

    if [ "$FAILURE_COUNT" -eq 0 ] && [ "$ERROR_COUNT" -eq 0 ]; then
        echo -e "${GREEN}状态: 所有测试通过 ✓${NC}"
    else
        echo -e "${RED}状态: 有测试失败 ✗${NC}"
    fi
else
    echo "无法获取测试统计信息"
fi
echo ""

# 检查覆盖率
echo "6. 检查覆盖率..."
if [ -f "target/site/jacoco/index.html" ]; then
    echo -e "${GREEN}✓ 覆盖率报告已生成${NC}"
    echo "  查看覆盖率: open target/site/jacoco/index.html"
else
    echo -e "${YELLOW}⚠ 覆盖率报告未生成${NC}"
fi
echo ""

# 显示报告位置
echo "======================================"
echo "报告位置"
echo "======================================"
echo "Surefire报告: target/site/surefire-report.html"
echo "JaCoCo覆盖率: target/site/jacoco/index.html"
echo ""

# 询问是否打开报告
echo "是否打开测试报告？(y/n)"
read -r response
if [[ "$response" =~ ^([yY][eE][sS]|[yY])$ ]]; then
    if command -v open &> /dev/null; then
        open target/site/jurefire-report.html 2>/dev/null || open target/site/jacoco/index.html
    elif command -v xdg-open &> /dev/null; then
        xdg-open target/site/surefire-report.html 2>/dev/null || xdg-open target/site/jacoco/index.html
    else
        echo "无法自动打开报告，请手动打开："
        echo "  target/site/surefire-report.html"
        echo "  target/site/jacoco/index.html"
    fi
fi

echo ""
echo -e "${GREEN}======================================"
echo "测试执行完成！"
echo "======================================${NC}"
