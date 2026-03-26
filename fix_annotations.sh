#!/bin/bash
# 修复@Slf4j注解位置，应该在public class之前

find src/main/java -name "*.java" -exec sed -i '{
/^[[:space:]]*@Slf4j[[:space:]]*$/{
  # 保存这一行
  h
  # 删除这一行
  d
}
/^public class/{
  # 在public class之前插入保存的@Slf4j
  x
  p
  x
}' {} \;

echo "Fixed @Slf4j annotation positions"
