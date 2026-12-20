# LangChain4j_DEMO：基于 Spring Boot 与 LangChain4j 的 DeepSeek 多会话对话系统

> 课程实践项目 · Java 21 · Spring Boot 3.4.3 · LangChain4j 1.17.1-beta27 · DeepSeek · Redis

## 摘要

针对大语言模型应用开发中会话记忆持久化与推理过程透明化的需求，基于 Spring Boot 与 LangChain4j 框架构建了一个对接 DeepSeek 大模型的多会话对话系统。系统采用声明式 AI 服务接口简化模型调用，以 Redis 实现会话记忆、完整历史与系统提示词三类数据的持久化存储，并通过聊天模型监听器捕获 DeepSeek 思考模式输出的推理内容，随回答一并返回前端。系统提供问答、历史查询、提示词配置与会话清理等 REST 接口，并附带基于 Web 的聊天界面。运行验证表明，多会话隔离、跨重启记忆恢复与推理过程展示均按预期工作。该项目可作为 LangChain4j 框架集成与推理型大模型应用开发的参考实现。

**关键词：** LangChain4j；Spring Boot；DeepSeek；会话记忆；Redis；推理过程捕获

## 1　引言

大语言模型（Large Language Model, LLM）应用的核心工程问题之一在于对话状态的管理：模型本身无状态，多轮对话依赖外部记忆机制；推理型模型（如 DeepSeek 思考模式）额外输出思维链内容，常规调用接口往往将其丢弃。LangChain4j 是面向 Java 生态的 LLM 应用开发框架，提供声明式 AI 服务、聊天记忆与模型监听器等抽象[1]。

该项目以 LangChain4j 与 Spring Boot 为基础，实现了一个具备多会话隔离、Redis 持久化记忆、会话级系统提示词与推理过程捕获能力的对话系统，用于验证框架关键机制的工程用法。系统以会话标识（`sessionId`）为线索，将隔离的记忆窗口、完整的对话历史与会话级提示词统一组织于 Redis 之中，并通过模型监听器在不侵入业务接口的前提下提取推理内容。

## 2　系统结构

### 2.1　技术栈

| 组件 | 版本 | 用途 |
|---|---|---|
| Java | 21 | 运行环境 |
| Spring Boot | 3.4.3 | 应用框架（Web、Data Redis） |
| LangChain4j | 1.17.1-beta27 | AI 服务、聊天记忆、模型监听器 |
| DeepSeek API | OpenAI 兼容接口 | 大模型推理（思考模式） |
| Redis | 本地 6379 | 会话数据持久化 |
| marked.js | CDN 引入 | 前端 Markdown 渲染 |

### 2.2　总体架构与数据流

![系统架构与数据流](readme-assets/architecture.svg)

*图 1　系统总体架构与单次问答请求的数据流*

```mermaid
flowchart LR
    UI["Web 聊天界面 (index.html)"] -->|"HTTP / JSON"| C["DeepSeekController"]
    C --> SP["SystemPromptService"]
    C --> HS["ChatHistoryService"]
    C -->|"chat(sessionId, question, systemPrompt)"| A["DeepSeekAssistant (@AiService)"]
    A --> M["ChatMemoryProvider (50 条窗口)"]
    M --> R[("Redis")]
    A -->|"OpenAI 兼容接口"| DS["DeepSeek API（思考模式）"]
    DS -.->|"ChatModelResponseContext"| L["ReasoningCaptureListener"]
    L --> H["ReasoningHolder (ThreadLocal)"]
    H --> C
    HS --> R
    SP --> R
```

请求经控制器进入后，系统提示词按会话读取，用户消息写入完整历史；AI 服务携带会话记忆调用 DeepSeek 接口；监听器在响应阶段捕获推理内容并存入 ThreadLocal；控制器取出推理内容，与回答分别写入历史后返回。会话记忆、完整历史与提示词分属三个 Redis 键空间（`chat:`、`history:`、`system_prompt:`），互不干扰。

### 2.3　模块组成

| 包/类 | 职责 |
|---|---|
| `LangChain4jDemo2Application` | Spring Boot 启动类 |
| `config/DeepSeekModelConfig` | 构建 `OpenAiChatModel` Bean：思考模式开关、推理强度、超时与监听器注册 |
| `config/DeepSeekModelProperties` | 绑定 `langchain4j.open-ai.chat-model` 配置项 |
| `config/ChatMemoryConfig` | 提供按会话 ID 创建的消息窗口记忆（上限 50 条） |
| `config/ReasoningCaptureListener` | 模型响应监听器，提取推理内容 |
| `config/ReasoningHolder` | ThreadLocal 容器，跨层传递推理内容 |
| `service/DeepSeekAssistant` | 声明式 AI 服务接口（`@AiService`） |
| `service/ChatHistoryService` | 完整历史记录（不受记忆窗口限制） |
| `service/SystemPromptService` | 会话级系统提示词管理 |
| `store/RedisChatMemoryStore` | LangChain4j `ChatMemoryStore` 的 Redis 实现 |
| `controller/DeepSeekController` | REST 接口层 |
| `dto/AskRequest`、`dto/AskResponse`、`dto/ChatMessageDTO` | 请求、响应与历史消息的数据载体 |
| `resources/application.yml` | 端口、模型与 Redis 配置 |
| `static/index.html` | Web 聊天界面 |
| `test/LangChain4jDemo2ApplicationTests` | Spring 上下文加载测试 |

### 2.4　主要功能

- **多会话隔离**：以 `sessionId` 区分会话，记忆、历史与提示词互不串扰。
- **记忆持久化**：会话记忆经 `RedisChatMemoryStore` 写入 Redis，应用重启后可恢复上下文。
- **完整历史留存**：独立于 50 条记忆窗口，记录 USER、REASONING、AI 三类消息，供前端回看全部对话。
- **推理过程捕获**：DeepSeek 思考模式输出的推理内容随回答一并返回，并在历史中保留。
- **会话级系统提示词**：可按会话配置、查询与删除，未配置时回退至默认提示词。
- **Web 聊天界面**：支持 Markdown 渲染、思考过程折叠展示、设置面板与新建会话。

### 2.5　目录结构

```text
LangChain4j_DEMO_2/
├── pom.xml
├── mvnw / mvnw.cmd                      # Maven Wrapper
├── src/main/java/com/gec/langchain4j_demo_2/
│   ├── LangChain4jDemo2Application.java # 启动类
│   ├── config/                          # 模型、记忆与推理捕获配置
│   ├── controller/                      # REST 接口
│   ├── dto/                             # 请求 / 响应对象
│   ├── service/                         # AI 服务、历史与提示词服务
│   └── store/                           # Redis 聊天记忆存储
├── src/main/resources/
│   ├── application.yml                  # 端口、模型、Redis 配置
│   └── static/index.html                # Web 聊天界面
└── src/test/java/com/gec/langchain4j_demo_2/
    └── LangChain4jDemo2ApplicationTests.java
```

## 3　关键实现

### 3.1　声明式 AI 服务与会话记忆

AI 服务以接口声明定义，`@AiService` 显式指定模型与记忆提供器 Bean；`@MemoryId` 标注会话标识，`@SystemMessage("{{systemPrompt}}")` 配合 `@V` 实现提示词模板注入。记忆提供器为每个会话构建 `MessageWindowChatMemory`（上限 50 条），底层存储由 Redis 实现承担，应用重启后记忆可恢复。

### 3.2　Redis 持久化存储

`RedisChatMemoryStore` 实现 `ChatMemoryStore` 三个方法：读取时以 LangChain4j 序列化工具将 JSON 还原为消息列表；更新时序列化写入，空列表则删除键；删除时直接清理。完整历史以 Redis List 存储，元素格式为 `类型|文本`（类型取 USER / REASONING / AI），与记忆窗口分离，保证前端可回看全部对话。

### 3.3　推理过程捕获

DeepSeek 思考模式经请求参数 `thinking.type=enabled` 开启，`returnThinking=true` 使响应携带推理内容，`reasoningEffort` 控制推理强度。`ReasoningCaptureListener` 实现 `ChatModelListener`，在 `onResponse` 阶段读取 `aiMessage().thinking()` 并存入 `ReasoningHolder`（ThreadLocal）；请求与错误阶段清空容器，避免跨请求串扰。控制器在调用返回后取出并清理，推理内容随响应返回并计入历史。

### 3.4　会话级系统提示词

提示词按会话存于 Redis，未配置时回退至默认提示词。配置、查询与删除均独立于会话记忆，清理会话时三者一并删除。

### 3.5　REST 接口

| 方法 | 路径 | 参数 | 功能 |
|---|---|---|---|
| POST | `/ask` | `{sessionId, question}` | 提问，返回 `{answer, reasoning}` |
| GET | `/history` | `sessionId` | 查询完整历史（含推理） |
| POST | `/system-prompt` | `{sessionId, prompt}` | 设置会话提示词 |
| GET | `/system-prompt` | `sessionId` | 查询会话提示词 |
| DELETE | `/session` | `sessionId` | 清理会话（记忆+历史+提示词） |

### 3.6　Web 聊天界面

前端 `index.html` 以原生 HTML / CSS / JavaScript 实现。首次访问时随机生成会话标识并保存于浏览器 `localStorage`，页面加载时通过 `/history` 拉取当前会话历史并以 marked.js 渲染 Markdown；回答中的思考过程以可折叠区块呈现。设置面板支持编辑并保存会话级系统提示词；“新建会话”依次清理后端三类数据并生成新的会话标识。

## 4　运行与验证

### 4.1　环境要求

| 依赖 | 说明 |
|---|---|
| JDK 21 | 编译与运行 |
| Maven 3.6+ | 构建（仓库含 mvnw 包装器） |
| Redis | 本地 6379，无密码或自行配置 |
| DeepSeek API Key | 以环境变量 `DEEPSEEK_API_KEY` 注入，不入库 |

### 4.2　构建与启动

```bash
# Windows（PowerShell）
$env:DEEPSEEK_API_KEY="sk-..."
.\mvnw.cmd spring-boot:run

# Linux / macOS
export DEEPSEEK_API_KEY="sk-..."
./mvnw spring-boot:run
```

服务端口为 17569，浏览器访问 `http://localhost:17569` 进入聊天界面。

### 4.3　接口调用示例

```bash
curl -X POST http://localhost:17569/ask \
  -H "Content-Type: application/json" \
  -d '{"sessionId":"s1","question":"用一句话解释什么是会话记忆"}'

curl "http://localhost:17569/history?sessionId=s1"

curl -X DELETE "http://localhost:17569/session?sessionId=s1"
```

### 4.4　验证要点

多会话以不同 `sessionId` 区分，记忆互不串扰；重启应用后同一会话可延续上下文；开启思考模式时响应含 `reasoning` 字段且历史中出现 REASONING 记录；删除会话后三类 Redis 键均被清理。

## 5　结论

该系统验证了 LangChain4j 声明式 AI 服务、可插拔记忆存储与模型监听器三项机制在 Spring Boot 工程中的集成方式：Redis 承担持久化后，会话记忆具备跨重启恢复能力；监听器配合 ThreadLocal 可在不侵入业务接口的前提下捕获推理内容；会话级提示词与三类键空间的划分使多会话管理保持清晰。局限在于记忆窗口为固定条数、未实现流式输出与鉴权，后续可在上述方向扩展。

## 参考文献

[1] LangChain4j 官方文档. https://docs.langchain4j.dev/
[2] DeepSeek API 文档. https://api-docs.deepseek.com/
[3] Spring Boot Reference Documentation. https://docs.spring.io/spring-boot/
[4] Spring Data Redis. https://spring.io/projects/spring-data-redis