#!/bin/bash

# 删除所有Lombok相关导入
find src/main/java -name "*.java" -exec sed -i '/import lombok/d' {} \;

# 在所有使用@Slf4j的类中添加SLF4J导入和Logger字段
find src/main/java -name "*.java" -exec grep -l "log\.debug\|log\.info\|log\.error\|log\.warn" {} \; | while read file; do
  # 在package后添加SLF4J导入
  sed -i '/^package /a import org.slf4j.Logger;\nimport org.slf4j.LoggerFactory;' "$file"
  
  # 获取类名
  class_name=$(basename "$file" .java)
  
  # 在类声明后添加Logger字段（删除@Slf4j注解）
  sed -i "/^[[:space:]]*@Slf4j[[:space:]]*$/d; /^public class $class_name/a\
    private static final Logger log = LoggerFactory.getLogger($class_name.class);
" "$file"
done

echo "Converted @Slf4j to manual Logger creation"
