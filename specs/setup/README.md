# 环境配置文档中心

**目录**: specs/setup/
**最后更新**: 2026-03-27
**项目版本**: 3.0.0

---

## 📋 文档列表

### Java环境配置

1. **[Java-17-Setup.md](Java-17-Setup.md)** - Java 17环境配置指南
   - Java 17下载和安装
   - 环境变量配置
   - IDE设置建议
   - Maven配置

---

## 🔧 系统要求

### 必需组件

| 组件 | 版本要求 | 下载地址 |
|------|---------|---------|
| **JDK** | 17+ | https://adoptium.net/ |
| **Maven** | 3.6.0+ | https://maven.apache.org/download.cgi |
| **IDE** | IntelliJ IDEA / Eclipse / VS Code | - |

### 推荐配置

- **内存**: 最少4GB，推荐8GB
- **磁盘**: 最少2GB可用空间
- **网络**: 需要访问Maven中央仓库和DashScope API

---

## 🚀 快速设置

### 1. 安装JDK 17

**Windows**:
1. 下载Adoptium JDK 17
2. 运行安装程序
3. 配置环境变量：
   ```bash
   JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.x
   PATH=%JAVA_HOME%\bin;%PATH%
   ```

**Linux/Mac**:
```bash
# 使用SDKMAN（推荐）
curl -s "https://get.sdkman.io" | bash
sdk install java 17.0.x-tem

# 或手动安装
sudo apt install openjdk-17-jdk  # Ubuntu/Debian
brew install openjdk@17  # macOS
```

### 2. 验证安装

```bash
java -version
# 输出: openjdk version "17.x.x"
javac -version
# 输出: javac 17.x.x
```

### 3. 安装Maven

**下载并解压**:
```bash
# Linux/Mac
tar -xzf apache-maven-3.9.1-bin.tar.gz
export PATH=$PATH:/path/to/maven/bin

# Windows
# 添加到PATH: C:\apache-maven-3.9.1\bin
```

### 4. 配置Maven（可选）

编辑 `~/.m2/settings.xml`:
```xml
<settings>
    <mirrors>
        <mirror>
            <id>aliyun</id>
            <mirrorOf>central</mirrorOf>
            <name>Aliyun Maven</name>
            <url>https://maven.aliyun.com/repository/public</url>
        </mirror>
    </mirrors>
</settings>
```

### 5. 克隆项目

```bash
git clone <repository-url>
cd agentscope-demo
```

### 6. 配置API Key

```bash
# Linux/Mac
export DASHSCOPE_API_KEY=your-api-key-here

# Windows PowerShell
$env:DASHSCOPE_API_KEY="your-api-key-here"

# Windows CMD
set DASHSCOPE_API_KEY=your-api-key-here
```

### 7. 编译和测试

```bash
mvn clean install
mvn test
```

---

## 📝 IDE配置

### IntelliJ IDEA

1. **打开项目**: File → Open → 选择项目目录
2. **配置JDK**: File → Project Structure → Project SDK → 选择JDK 17
3. **启用注解处理**:
   - Settings → Build, Execution, Deployment → Compiler → Annotation Processors
   - 勾选 "Enable annotation processing"
4. **配置Maven**: Settings → Build Tools → Maven → Maven home directory

### Eclipse

1. **导入项目**: File → Import → Maven → Existing Maven Projects
2. **配置JDK**: Window → Preferences → Java → Installed JREs → Add JDK 17
3. **启用注解处理**: Project Properties → Java Compiler → Annotation Processing

### VS Code

1. **安装扩展**:
   - Extension Pack for Java
   - Spring Boot Extension Pack
2. **配置**: 按 `Ctrl+Shift+P` → "Java: Configure Java Runtime" → 选择JDK 17

---

## ⚙️ 项目配置

### application.yml配置

```yaml
agent:
  memory:
    max-messages: 100
    storage-path: ./data/memory

mcp:
  enabled: true
  customer-service:
    server-url: http://localhost:3000/mcp
    timeout: 5000
  study-partner:
    server-url: http://localhost:3001/mcp
    timeout: 5000

rag:
  enabled: true
  embedding:
    model: text-embedding-v2
    api-key: ${DASHSCOPE_API_KEY}
  knowledge-base:
    customer-service:
      products: data/kb/customer-service/products.json
      faq: data/kb/customer-service/faq.json
    study-partner:
      subjects: data/kb/study-partner/subjects.json

logging:
  level:
    com.paic.pafa.agentscope: DEBUG
```

---

## 🔍 故障排查

### 问题1: Java版本不匹配
**错误**: Unsupported class file major version 61
**解决**: 确认使用JDK 17：`java -version`

### 问题2: Maven依赖下载失败
**解决**: 检查网络连接，或配置Maven镜像（见上文）

### 问题3: 编译失败
**错误**: compilation failure
**解决**: 清理并重新编译：`mvn clean compile`

### 问题4: 测试失败
**错误**: DashScope API连接失败
**解决**: 检查API Key配置：`echo $DASHSCOPE_API_KEY`

---

## 📚 相关文档

- [项目主文档](../../README.md)
- [测试指南](../testing/Testing-Guide.md)
- [API使用指南](../001-react-framework/API-Usage-Guide.md)

---

**维护者**: AgentScope Demo Team
**最后更新**: 2026-03-27
