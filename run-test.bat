@echo off
setlocal

echo Setting up Java 17 environment...
set JAVA_HOME=D:\jdk-17.0.12+7
set PATH=D:\jdk-17.0.12+7\bin;C:\Users\Administrator\apache-maven-3.9.1\bin;%PATH%

echo Java version:
java -version

echo.
echo Running Maven test...
cd /d D:\agentscope-demo
call mvn test -Dtest=InMemoryMemoryTest

echo.
echo Test execution completed.
