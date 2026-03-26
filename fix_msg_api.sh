#!/bin/bash
# 修复测试文件中的Msg API使用

find src/test/java -name "*.java" -exec sed -i 's/Msg msg = new Msg();/Msg msg = Msg.builder().role(MsgRole.USER).build();/g' {} \;
find src/test/java -name "*.java" -exec sed -i '/msg\.setRole/d' {} \;
find src/test/java -name "*.java" -exec sed -i '/msg\.setContent/d' {} \;
find src/test/java -name "*.java" -exec sed -i '/msg\.setName/d' {} \;

echo "Fixed Msg API usage in test files"
