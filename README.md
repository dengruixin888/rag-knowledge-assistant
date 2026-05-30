# RAG Knowledge Assistant

`RAG Knowledge Assistant` 是一个基于 Spring Boot 与 Vue 构建的知识库问答系统，核心能力围绕文档上传、向量化、检索增强生成（RAG）和对话式问答展开。

项目目前支持：

- 知识库创建、查询、删除与列表管理
- 文档上传与异步向量化
- 基于来源引用的 RAG 问答
- 流式聊天响应
- 检索效果评测脚本
- Vue 前端管理界面

## 技术栈

- 后端：Java 21、Spring Boot 3.5、Spring AI 1.1
- 数据库：PostgreSQL、pgvector
- 前端：Vue 3、Vite、Element Plus、Pinia、Vue Router
- 文档解析：PDF、Markdown、Tika、HTML/Jsoup
- 模型接入：兼容 OpenAI 的聊天接口 + 独立 Embedding 提供方

## 项目结构

- `src/main/java`：Spring Boot 后端代码
- `src/main/resources`：应用配置与数据库初始化脚本
- `frontend`：Vue 前端项目
- `scripts`：本地启动与评测脚本
- `docker`：PostgreSQL / pgvector 初始化文件
- `docs`：项目说明、评测数据与学习文档

## 核心功能

### 1. 知识库管理

- 创建知识库
- 查询单个知识库
- 获取知识库列表
- 删除知识库

### 2. 文档管理

- 向知识库上传文档
- 查询知识库下的文档列表
- 查看文档向量化状态
- 重新向量化指定文档
- 删除文档

### 3. RAG 问答

- 普通问答接口
- 基于 SSE 的流式问答接口
- 检索上下文构建
- 引用来源提取
- 问答评测接口

### 4. 对话管理

- 创建会话
- 查看会话信息
- 发送消息
- 流式发送消息
- 查看历史消息

### 5. 前端页面

- 仪表盘视图
- 知识库列表与详情页
- 文档上传与状态管理
- 聊天会话页
- RAG 评测页

## 运行环境

需要提前准备：

- Java 21
- Node.js 20+ 与 npm
- Docker Desktop
- PostgreSQL + pgvector
- 可用的聊天模型与向量模型 API Key

## 环境变量

后端通过环境变量读取配置。

必需：

- `AIXORA_STORE_API_KEY`
- `MODELSCOPE_API_KEY` 或 `SILICONFLOW_API_KEY`

可选：

- `AIXORA_STORE_BASE_URL`，默认 `http://localhost:65293/v1`
- `EMBEDDING_BASE_URL`，默认 `https://api-inference.modelscope.cn`
- `EMBEDDING_MODEL`，默认 `Qwen/Qwen3-Embedding-8B`
- `POSTGRES_URL`，默认 `jdbc:postgresql://localhost:5432/postgres`
- `POSTGRES_USERNAME`，默认 `postgres`
- `POSTGRES_PASSWORD`，默认 `postgres`
- `PGVECTOR_DIMENSIONS`，默认 `4096`
- `PGVECTOR_INDEX_TYPE`，默认 `none`

## 快速启动

### 1. 启动 PostgreSQL 与 pgvector

```powershell
.\scripts\start-pgvector.ps1
```

该脚本会启动 [docker-compose.yml](/E:/AI Student Project/docker-compose.yml) 中定义的 `postgres` 服务。

### 2. 启动后端

先确保所需环境变量已经配置到当前用户环境中，然后执行：

```powershell
.\scripts\run-app-local.ps1
```

后端默认启动在：

```text
http://localhost:8080
```

### 3. 启动前端

```powershell
cd frontend
npm install
npm run dev
```

前端通常运行在：

```text
http://localhost:5173
```

## 构建与测试

后端测试：

```powershell
.\mvnw.cmd test
```

前端构建：

```powershell
cd frontend
npm run build
```

## 主要接口

知识库相关：

- `POST /knowledge-bases`
- `GET /knowledge-bases`
- `GET /knowledge-bases/{id}`
- `DELETE /knowledge-bases/{id}`

文档相关：

- `POST /knowledge-bases/{knowledgeBaseId}/documents`
- `GET /knowledge-bases/{knowledgeBaseId}/documents`
- `GET /documents/{documentId}/status`
- `DELETE /documents/{documentId}`
- `POST /documents/{documentId}/revectorize`

RAG 问答相关：

- `POST /api/chat`
- `POST /api/chat/stream`
- `POST /api/chat/evaluate`

会话相关：

- `POST /chat-sessions`
- `GET /chat-sessions/{sessionId}`
- `POST /chat-sessions/{sessionId}/messages`
- `POST /chat-sessions/{sessionId}/messages/stream`
- `GET /chat-sessions/{sessionId}/messages`

## 评测脚本

项目内置了本地评测脚本：

```powershell
.\scripts\run-rag-evaluation.ps1
```

默认流程如下：

- 创建一个临时知识库
- 上传 `docs/rag-evaluation-corpus.md`
- 等待文档向量化完成
- 调用 `/api/chat/evaluate`
- 将结果写入 `docs/rag-evaluation-result.json`

## 补充说明

- `storage/`、`.codex_tmp/`、PDF、DOCX 与本地私有材料已在 `.gitignore` 中排除，不会默认提交到 Git。
- 后端本地文档存储目录为 `storage/documents`。
- 数据库初始化脚本位于 [schema.sql](/E:/AI Student Project/src/main/resources/schema.sql)。
