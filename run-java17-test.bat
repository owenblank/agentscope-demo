@echo off
echo ========================================
echo Java 17 Test Runner
echo ========================================
echo.

REM Set Java 17 environment
set "JAVA_HOME=D:\jdk-17.0.12+7"
set "PATH=D:\jdk-17.0.12+7\bin;C:\Users\Administrator\apache-maven-3.9.1\bin;%PATH%"

echo Java Version:
java -version
echo.

echo Maven Version:
call mvn -version
echo.

echo ========================================
echo Running Single Test: InMemoryMemoryTest
echo ========================================
echo.

cd /d "D:\agentscope-demo"
call mvn test -Dtest=InMemoryMemoryTest

echo.
echo ========================================
echo Test Execution Complete
echo ========================================

pause
