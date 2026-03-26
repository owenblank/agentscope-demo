#!/bin/bash
find src/main/java -name "*.java" -exec grep -l "import org.slf4j.Logger" {} \; | while read file; do
  # 检查是否已经有Logger字段
  if ! grep -q "private static final Logger log" "$file"; then
    # 获取类名
    class_name=$(basename "$file" .java)
    # 在类声明后添加Logger字段
    sed -i "/^public class $class_name/a\
    private static final Logger log = LoggerFactory.getLogger($class_name.class);
" "$file"
  fi
done
