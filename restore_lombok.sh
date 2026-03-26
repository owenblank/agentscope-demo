#!/bin/bash
# 恢复Lombok注解，移除手动Logger代码

find src/main/java -name "*.java" -exec sed -i 's/private static final Logger log = LoggerFactory.getLogger(\([^)]*\).class);/\/\/ @Slf4j will generate log field/' {} \;
find src/main/java -name "*.java" -exec sed -i '/import org.slf4j.Logger;/d' {} \;
find src/main/java -name "*.java" -exec sed -i '/import org.slf4j.LoggerFactory;/d' {} \;
find src/main/java -name "*.java" -exec sed -i 's|// @Slf4j will generate log field|@Slf4j|' {} \;

echo "Lombok annotations restored"
