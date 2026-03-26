@echo off
REM AgentScope Demo 测试执行脚本 (Windows)
REM 用于运行完整的测试套件并生成报告

setlocal enabledelayedexpansion

echo ======================================
echo AgentScope Demo 测试执行脚本
echo ======================================
echo.

REM 检查Maven是否安装
where mvn >nul 2>&1
if %ERRORLEVEL% neq 0 (
    echo [错误] Maven未安装，请先安装Maven
    exit /b 1
)

echo [√] Maven已安装
echo.

REM 清理之前的构建
echo 1. 清理之前的构建...
call mvn clean -q
if %ERRORLEVEL% neq 0 (
    echo [×] 清理失败
    exit /b 1
)
echo [√] 清理完成
echo.

REM 编译项目
echo 2. 编译项目...
call mvn compile -q
if %ERRORLEVEL% neq 0 (
    echo [×] 编译失败
    exit /b 1
)
echo [√] 编译成功
echo.

REM 运行单元测试
echo 3. 运行单元测试...
call mvn test
if %ERRORLEVEL% neq 0 (
    echo [×] 单元测试失败
    exit /b 1
)
echo [√] 单元测试通过
echo.

REM 生成Surefire报告
echo 4. 生成测试报告...
call mvn surefire-report:report -q
echo [√] 测试报告已生成: target\site\surefire-report.html
echo.

REM 生成JaCoCo覆盖率报告
echo 5. 生成覆盖率报告...
call mvn jacoco:report -q
echo [√] 覆盖率报告已生成: target\site\jacoco\index.html
echo.

echo ======================================
echo 测试执行完成！
echo ======================================
echo.
echo 报告位置:
echo   Surefire报告: target\site\surefire-report.html
echo   JaCoCo覆盖率: target\site\jacoco\index.html
echo.

REM 询问是否打开报告
set /p response="是否打开测试报告？(y/n): "
if /i "%response%"=="y" (
    if exist "target\site\surefire-report.html" (
        start target\site\surefire-report.html
    ) else if exist "target\site\jacoco\index.html" (
        start target\site\jacoco\index.html
    ) else (
        echo 无法自动打开报告，请手动打开
    )
)

endlocal
