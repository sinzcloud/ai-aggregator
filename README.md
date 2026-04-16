# AI Aggregator - 多平台AI API聚合服务

一个基于 Spring Boot 3 + Spring AI 的轻量级网关，统一接入 OpenAI、DeepSeek、Anthropic Claude 等多个大语言模型 API，提供 REST 和 SSE 流式接口。前端提供对话测试界面，支持同步/流式对话、平台切换。

---

## ✨ 功能特性

- 🌐 **多平台支持**：OpenAI（GPT-3.5/4）、DeepSeek、Anthropic Claude（可轻松扩展其他）
- 🔄 **统一 API**：通过 `provider` 参数切换模型，无需改变调用方式
- 📡 **流式响应**：支持 Server-Sent Events（SSE），实现“打字机”效果
- 🎨 **前端测试界面**：Vue 3 编写的聊天面板，支持 Markdown 渲染、代码高亮
- 🧩 **策略模式设计**：新增平台只需添加一个策略类，符合开闭原则
- 🔧 **配置灵活**：API Key 通过环境变量注入，支持条件化 Bean 创建
- 🚀 **高可扩展**：可轻松集成重试、降级、缓存、监控等功能

---

## 🛠️ 技术栈

| 领域 | 技术 |
|------|------|
| 后端框架 | Spring Boot 3.2.x |
| AI 集成 | Spring AI 1.0.0-M6 |
| 流式支持 | Spring WebFlux（Reactor） |
| 前端 | Vue 3 + Vite + marked + highlight.js |
| 构建工具 | Maven |
| JDK | 17+ |

---

## 📦 项目结构

```
ai-aggregator/
├── src/main/java/com/example/ai/
│   ├── config/               # 配置类（CORS、多模型 Bean）
│   ├── controller/           # REST 控制器（统一入口）
│   ├── strategy/             # 策略接口及实现（OpenAI/DeepSeek/Claude）
│   ├── dto/                  # 请求/响应 DTO
│   └── AiAggregatorApplication.java
├── src/main/resources/
│   ├── application.yml       # 应用配置
│   └── static/               # 可选：前端打包产物
├── frontend/                 # Vue 3 前端源码（独立目录）
│   ├── src/
│   ├── package.json
│   └── ...
└── pom.xml
```

---

## 🚀 快速开始

### 前置条件

- JDK 17+
- Maven 3.8+
- Node.js 18+（仅前端开发时需要）
- 至少一个有效的 API Key（OpenAI / DeepSeek / Anthropic）

### 1. 克隆项目

```bash
git clone https://github.com/yourname/ai-aggregator.git
cd ai-aggregator
```

### 2. 配置 API Key

通过环境变量设置（推荐），或在 `application.yml` 中临时填写（不推荐提交到仓库）。

**Windows (CMD)**：
```cmd
set OPENAI_API_KEY=sk-xxxx
set DEEPSEEK_API_KEY=sk-xxxx
set ANTHROPIC_API_KEY=sk-ant-xxxx
```

**Windows (PowerShell)**：
```powershell
$env:OPENAI_API_KEY="sk-xxxx"
$env:DEEPSEEK_API_KEY="sk-xxxx"
$env:ANTHROPIC_API_KEY="sk-ant-xxxx"
```

**Mac / Linux**：
```bash
export OPENAI_API_KEY=sk-xxxx
export DEEPSEEK_API_KEY=sk-xxxx
export ANTHROPIC_API_KEY=sk-ant-xxxx
```

或在 IntelliJ IDEA 运行配置中添加环境变量。

### 3. 启动后端

```bash
mvn clean spring-boot:run
```

后端服务默认运行在 `http://localhost:8080`

### 4. 启动前端（开发模式）

```bash
cd frontend
npm install
npm run dev
```

前端开发服务器运行在 `http://localhost:5173`

### 5. 测试 API

#### 同步请求（GET）

```bash
curl "http://localhost:8080/api/chat/sync?message=你好&provider=openai"
```

#### 同步请求（POST）

```bash
curl -X POST http://localhost:8080/api/chat/sync \
  -H "Content-Type: application/json" \
  -d '{"message":"你好","provider":"deepseek"}'
```

#### 流式请求（SSE）

```bash
curl "http://localhost:8080/api/chat/stream?message=讲个笑话&provider=anthropic"
```

---

## ⚙️ 配置说明

所有配置位于 `src/main/resources/application.yml`。核心配置项：

```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY:}
      base-url: https://api.openai.com
      chat:
        options:
          model: gpt-3.5-turbo
    anthropic:
      api-key: ${ANTHROPIC_API_KEY:}
      chat:
        options:
          model: claude-3-5-sonnet-20241022
# DeepSeek 使用自定义前缀（非官方）
deepseek:
  api-key: ${DEEPSEEK_API_KEY:}
  base-url: https://api.deepseek.com
  model: deepseek-chat

ai:
  default-provider: openai   # 默认模型，前端不传 provider 时使用
```

> **注意**：DeepSeek 使用自定义前缀，因为 Spring AI 官方未提供专用 starter，但接口完全兼容 OpenAI。

---

## 📖 API 文档

### 统一端点：`/api/chat`

| 方法 | 路径 | 描述 | 参数 |
|------|------|------|------|
| GET | `/sync` | 同步聊天 | `message`（必填），`provider`（可选，默认 openai） |
| POST | `/sync` | 同步聊天（JSON） | `{"message":"...", "provider":"..."}` |
| GET | `/stream` | 流式聊天（SSE） | `message`（必填），`provider`（可选） |

**支持的 provider 值**：`openai`、`deepseek`、`anthropic`

**响应示例（同步）**：纯文本字符串。

**流式响应**：`data: 内容\n\n` 格式的 SSE 流。

---

## 🧩 扩展新平台

1. 在 `application.yml` 中添加新平台的配置（或自定义前缀）。
2. 创建新策略类实现 `ChatStrategy` 接口，并标注 `@Component`。
3. 在 `MultiModelConfig` 中创建对应的 `ChatModel` Bean（如果需要）。
4. 无需修改其他代码，`ChatStrategyContext` 会自动注册。

---

## 🐳 Docker 部署（可选）

```dockerfile
FROM openjdk:17-jdk-slim
COPY target/ai-aggregator.jar app.jar
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

构建并运行：

```bash
mvn clean package
docker build -t ai-aggregator .
docker run -p 8080:8080 -e OPENAI_API_KEY=sk-xxx ai-aggregator
```

---

## 📝 注意事项

- **API Key 安全**：不要将 Key 硬编码在配置文件中，务必使用环境变量。
- **网络访问**：调用 OpenAI 和 Anthropic 官方 API 可能需要代理或合规的网络环境。国内用户推荐使用 DeepSeek 或合规中转。
- **配额管理**：确保 API 账户有足够余额，否则会收到 `402 Payment Required` 错误。
- **CORS 配置**：开发环境下前端端口为 5173，已在 CorsConfig 中允许。生产环境请修改 `allowedOrigins` 为实际域名。

---

## 🤝 贡献

欢迎提 Issue 和 Pull Request。新增平台或优化策略均可。

---

## 📄 许可证

MIT License

---

## 📧 联系

项目维护者：[你的名字]  
GitHub：[你的主页]

---

**Happy Coding! 🚀**